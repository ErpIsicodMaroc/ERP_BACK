package net.isicod.erp.projetservice.service.Impl;


import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.projetservice.dto.request.CreateMembreEquipeRequest;
import net.isicod.erp.projetservice.dto.response.MembreEquipeResponse;
import net.isicod.erp.projetservice.dto.response.UserResponse;
import net.isicod.erp.projetservice.entity.MembreEquipe;
import net.isicod.erp.projetservice.entity.Projet;
import net.isicod.erp.projetservice.entity.RoleProjet;
import net.isicod.erp.projetservice.entity.Ticket;
import net.isicod.erp.projetservice.mapper.MembreEquipeMapper;
import net.isicod.erp.projetservice.repository.MembreEquipeRepository;
import net.isicod.erp.projetservice.repository.ProjetRepository;
import net.isicod.erp.projetservice.repository.RoleProjetRepository;
import net.isicod.erp.projetservice.repository.TicketRepository;
import net.isicod.erp.projetservice.service.MembreEquipeService;
import net.isicod.erp.projetservice.client.UserFeignClient;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MembreEquipeServiceImpl implements MembreEquipeService {

    private final UserFeignClient userFeignClient;
    private final ProjetRepository projetRepository;
    private final RoleProjetRepository roleProjetRepository;
    private final MembreEquipeMapper membereEquipeMapper;
    private final MembreEquipeRepository membreEquipeRepository;
    private final TicketRepository ticketRepository;

    @Override
    public UserResponse getUserbyId(UUID userId) {
        return userFeignClient.getUserById(userId);
    }

    @Override
    public MembreEquipeResponse AssignMembreToProjet(CreateMembreEquipeRequest createMembreEquipeRequest) {

        UserResponse user;
        try {
            user = userFeignClient.getUserById(createMembreEquipeRequest.getUtilisateurId());
        } catch (FeignException.NotFound e) {
            throw new EntityNotFoundException("Utilisateur introuvable");
        }

        Projet projet = projetRepository.findByIdAndDeletedFalse(createMembreEquipeRequest.getProjetId())
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable"));

        RoleProjet roleProjet = roleProjetRepository.findById(createMembreEquipeRequest.getRoleProjetId())
                .orElseThrow(() -> new EntityNotFoundException("Role projet introuvable"));


        boolean dejaAffecte = membreEquipeRepository.existsByUtilisateurIdAndProjet_IdAndDeletedFalse(createMembreEquipeRequest.getUtilisateurId(),projet.getId());
        if(dejaAffecte){
            throw new IllegalStateException("Cet utilisateur est déjà membre de ce projet");
        }

        MembreEquipe membreEquipe = membereEquipeMapper.toEntity(createMembreEquipeRequest);
        membreEquipe.setProjet(projet);
        membreEquipe.setRoleProjet(roleProjet);

        membreEquipeRepository.save(membreEquipe);

        return membereEquipeMapper.toResponse(membreEquipe,user);
    }

    @Override
    public void removeMembreFromProjet(UUID membreId) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentication.getPrincipal();
        String currentUserKeycloakId = jwt.getSubject();

        MembreEquipe membreEquipe = membreEquipeRepository.findByIdAndDeletedFalse(membreId)
                .orElseThrow(() -> new EntityNotFoundException("Membre equipe introuvable"));

        List<Ticket> userTickets = ticketRepository.findAllByMembreEquipe_IdAndDeletedFalse(membreId);
        for(Ticket ticket : userTickets){
            String ticketStatut = ticket.getStatut().getCode();
            if(ticketStatut.equals("en_cours")){
                throw new IllegalStateException("Ce membre a des tickets en cours. Veuillez les réassigner avant de le retirer.");
            } else if(ticketStatut.equals("a_faire")){
                throw new IllegalStateException("Ce membre a des tickets à faire. Veuillez les réassigner avant de le retirer.");
            }
        }

        membreEquipe.softDelete(currentUserKeycloakId);

        membreEquipeRepository.save(membreEquipe);

    }



}
