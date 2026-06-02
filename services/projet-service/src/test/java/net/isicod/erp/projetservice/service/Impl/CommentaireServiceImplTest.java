package net.isicod.erp.projetservice.service.Impl;

import net.isicod.erp.projetservice.client.UserFeignClient;
import net.isicod.erp.projetservice.dto.request.CreateCommentaireRequest;
import net.isicod.erp.projetservice.dto.request.UpdateCommentaireRequest;
import net.isicod.erp.projetservice.dto.response.CommentaireResponse;
import net.isicod.erp.projetservice.dto.response.UserResponse;
import net.isicod.erp.projetservice.entity.Commentaire;
import net.isicod.erp.projetservice.entity.MembreEquipe;
import net.isicod.erp.projetservice.entity.Projet;
import net.isicod.erp.projetservice.entity.RoleProjet;
import net.isicod.erp.projetservice.entity.Ticket;
import net.isicod.erp.projetservice.mapper.CommentaireMapper;
import net.isicod.erp.projetservice.repository.CommentaireRepository;
import net.isicod.erp.projetservice.repository.MembreEquipeRepository;
import net.isicod.erp.projetservice.repository.TicketRepository;
import net.isicod.erp.projetservice.service.CommentaireNotificationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentaireServiceImplTest {

    private static final String CURRENT_KEYCLOAK_ID = "keycloak-current-user";

    @Mock
    private CommentaireRepository commentaireRepository;
    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private MembreEquipeRepository membreEquipeRepository;
    @Mock
    private CommentaireMapper commentaireMapper;
    @Mock
    private UserFeignClient userFeignClient;
    @Mock
    private CommentaireNotificationService commentaireNotificationService;

    @InjectMocks
    private CommentaireServiceImpl commentaireService;

    @BeforeEach
    void setUp() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(CURRENT_KEYCLOAK_ID)
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void addCommentaireSendsNotificationWhenMentionMatchesProjectMember() {
        UUID ticketId = UUID.randomUUID();
        Ticket ticket = ticket(ticketId);
        UserResponse currentUser = user(UUID.randomUUID(), "Souvrati", "Mouslim", "mouslim@example.com");
        UserResponse mentionedUser = user(UUID.randomUUID(), "Ali", "Karim", "ali@example.com");
        MembreEquipe currentMember = member(UUID.randomUUID(), currentUser.getId(), ticket.getProjet(), role("dev", "Developpeur"));
        MembreEquipe mentionedMember = member(UUID.randomUUID(), mentionedUser.getId(), ticket.getProjet(), role("dev", "Developpeur"));

        CreateCommentaireRequest request = new CreateCommentaireRequest();
        request.setTicketId(ticketId);
        request.setContenu("Bonjour @Ali, peux-tu vérifier ce ticket ?");

        Commentaire commentaire = new Commentaire();
        commentaire.setContenu(request.getContenu());

        when(ticketRepository.findByIdAndDeletedFalse(ticketId)).thenReturn(Optional.of(ticket));
        when(userFeignClient.getUserByKeycloakId(CURRENT_KEYCLOAK_ID)).thenReturn(currentUser);
        when(membreEquipeRepository.findByUtilisateurIdAndProjet_IdAndDeletedFalse(currentUser.getId(), ticket.getProjet().getId()))
                .thenReturn(Optional.of(currentMember));
        when(commentaireMapper.toEntity(request)).thenReturn(commentaire);
        when(commentaireRepository.save(any(Commentaire.class))).thenAnswer(invocation -> {
            Commentaire saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });
        when(membreEquipeRepository.findAllByProjet_IdAndDeletedFalse(ticket.getProjet().getId()))
                .thenReturn(List.of(currentMember, mentionedMember));
        when(userFeignClient.getUserById(mentionedUser.getId())).thenReturn(mentionedUser);
        when(commentaireMapper.toResponse(any(Commentaire.class))).thenReturn(CommentaireResponse.builder().build());
        when(userFeignClient.getUserById(currentUser.getId())).thenReturn(currentUser);

        CommentaireResponse response = commentaireService.addCommentaire(ticketId, request);

        assertThat(response.getCanUpdate()).isTrue();
        assertThat(response.getCanDelete()).isTrue();
        assertThat(response.getMentions()).containsExactly("Ali");
        verify(commentaireNotificationService).notifyMention(any(Commentaire.class), any(UserResponse.class), any(UserResponse.class));
    }

    @Test
    void updateCommentaireBlocksThirdPartyModification() {
        Ticket ticket = ticket(UUID.randomUUID());
        UserResponse currentUser = user(UUID.randomUUID(), "Souvrati", "Mouslim", "mouslim@example.com");
        MembreEquipe currentMember = member(UUID.randomUUID(), currentUser.getId(), ticket.getProjet(), role("dev", "Developpeur"));
        MembreEquipe authorMember = member(UUID.randomUUID(), UUID.randomUUID(), ticket.getProjet(), role("dev", "Developpeur"));
        Commentaire commentaire = commentaire(UUID.randomUUID(), "Ancien commentaire", ticket, authorMember);

        UpdateCommentaireRequest request = new UpdateCommentaireRequest();
        request.setContenu("Nouveau commentaire");

        when(commentaireRepository.findByIdAndDeletedFalse(commentaire.getId())).thenReturn(Optional.of(commentaire));
        when(userFeignClient.getUserByKeycloakId(CURRENT_KEYCLOAK_ID)).thenReturn(currentUser);
        when(membreEquipeRepository.findByUtilisateurIdAndProjet_IdAndDeletedFalse(currentUser.getId(), ticket.getProjet().getId()))
                .thenReturn(Optional.of(currentMember));

        assertThatThrownBy(() -> commentaireService.updateCommentaire(commentaire.getId(), request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Vous n'êtes pas autorisé à modifier ce commentaire");

        verify(commentaireRepository, never()).save(any(Commentaire.class));
    }

    @Test
    void deleteCommentaireAllowsProjectManagerToDeleteThirdPartyComment() {
        Ticket ticket = ticket(UUID.randomUUID());
        UserResponse currentUser = user(UUID.randomUUID(), "Chef", "Projet", "chef@example.com");
        MembreEquipe manager = member(UUID.randomUUID(), currentUser.getId(), ticket.getProjet(), role("chef_projet", "Chef de Projet"));
        MembreEquipe authorMember = member(UUID.randomUUID(), UUID.randomUUID(), ticket.getProjet(), role("dev", "Developpeur"));
        Commentaire commentaire = commentaire(UUID.randomUUID(), "Commentaire tiers", ticket, authorMember);

        when(commentaireRepository.findByIdAndDeletedFalse(commentaire.getId())).thenReturn(Optional.of(commentaire));
        when(userFeignClient.getUserByKeycloakId(CURRENT_KEYCLOAK_ID)).thenReturn(currentUser);
        when(membreEquipeRepository.findByUtilisateurIdAndProjet_IdAndDeletedFalse(currentUser.getId(), ticket.getProjet().getId()))
                .thenReturn(Optional.of(manager));

        commentaireService.deleteCommentaire(commentaire.getId());

        assertThat(commentaire.isDeleted()).isTrue();
        assertThat(commentaire.getDeletedBy()).isEqualTo(CURRENT_KEYCLOAK_ID);
        verify(commentaireRepository).save(commentaire);
    }

    private Ticket ticket(UUID ticketId) {
        Projet projet = new Projet();
        projet.setId(UUID.randomUUID());

        Ticket ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setTitre("Ticket test");
        ticket.setProjet(projet);
        return ticket;
    }

    private Commentaire commentaire(UUID id, String contenu, Ticket ticket, MembreEquipe membreEquipe) {
        Commentaire commentaire = new Commentaire();
        commentaire.setId(id);
        commentaire.setContenu(contenu);
        commentaire.setTicket(ticket);
        commentaire.setMembreEquipe(membreEquipe);
        return commentaire;
    }

    private MembreEquipe member(UUID id, UUID userId, Projet projet, RoleProjet roleProjet) {
        MembreEquipe membreEquipe = new MembreEquipe();
        membreEquipe.setId(id);
        membreEquipe.setUtilisateurId(userId);
        membreEquipe.setProjet(projet);
        membreEquipe.setRoleProjet(roleProjet);
        return membreEquipe;
    }

    private RoleProjet role(String code, String label) {
        RoleProjet roleProjet = new RoleProjet();
        roleProjet.setId(UUID.randomUUID());
        roleProjet.setCode(code);
        roleProjet.setLabel(label);
        return roleProjet;
    }

    private UserResponse user(UUID id, String nom, String prenom, String email) {
        return UserResponse.builder()
                .id(id)
                .nom(nom)
                .prenom(prenom)
                .email(email)
                .build();
    }
}
