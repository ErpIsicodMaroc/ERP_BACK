package net.isicod.erp.projetservice.service.Impl;

import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.projetservice.client.UserFeignClient;
import net.isicod.erp.projetservice.dto.request.CreateCommentaireRequest;
import net.isicod.erp.projetservice.dto.request.UpdateCommentaireRequest;
import net.isicod.erp.projetservice.dto.response.CommentaireResponse;
import net.isicod.erp.projetservice.dto.response.UserResponse;
import net.isicod.erp.projetservice.entity.Commentaire;
import net.isicod.erp.projetservice.entity.MembreEquipe;
import net.isicod.erp.projetservice.entity.RoleProjet;
import net.isicod.erp.projetservice.entity.Ticket;
import net.isicod.erp.projetservice.mapper.CommentaireMapper;
import net.isicod.erp.projetservice.repository.CommentaireRepository;
import net.isicod.erp.projetservice.repository.MembreEquipeRepository;
import net.isicod.erp.projetservice.repository.TicketRepository;
import net.isicod.erp.projetservice.service.CommentaireNotificationService;
import net.isicod.erp.projetservice.service.CommentaireService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentaireServiceImpl implements CommentaireService {

    private static final String STATUT_ITERATION_CLOTURE = "cloture";
    private static final String SPRINT_CLOTURE_LECTURE_SEULE_MESSAGE =
            "Un Sprint clôturé est en lecture seule.";
    private static final DateTimeFormatter MODIFIED_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Pattern MENTION_PATTERN = Pattern.compile("@([\\p{L}\\p{N}._-]+)");

    private final CommentaireRepository commentaireRepository;
    private final TicketRepository ticketRepository;
    private final MembreEquipeRepository membreEquipeRepository;
    private final CommentaireMapper commentaireMapper;
    private final UserFeignClient userFeignClient;
    private final CommentaireNotificationService commentaireNotificationService;

    @Override
    @Transactional
    public CommentaireResponse addCommentaire(UUID ticketId, CreateCommentaireRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La demande de commentaire est obligatoire");
        }
        validateContent(request.getContenu());
        UUID targetTicketId = resolveTicketId(ticketId, request.getTicketId());
        Ticket ticket = getTicket(targetTicketId);
        ensureTicketSprintIsNotClosed(ticket);

        CurrentMember currentMember = getCurrentMember(ticket);

        Commentaire commentaire = commentaireMapper.toEntity(request);
        commentaire.setTicket(ticket);
        commentaire.setMembreEquipe(currentMember.membreEquipe());

        Commentaire savedCommentaire = commentaireRepository.save(commentaire);
        Set<String> mentions = extractMentions(savedCommentaire.getContenu());
        notifyMentionedUsers(savedCommentaire, currentMember.user(), mentions);

        return toResponse(savedCommentaire, currentMember, mentions);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentaireResponse> getCommentaires(UUID ticketId) {
        Ticket ticket = getTicket(ticketId);
        CurrentMember currentMember = getCurrentMember(ticket);

        return commentaireRepository.findAllByTicket_IdAndDeletedFalseOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(commentaire -> toResponse(commentaire, currentMember, extractMentions(commentaire.getContenu())))
                .toList();
    }

    @Override
    @Transactional
    public CommentaireResponse updateCommentaire(UUID commentaireId, UpdateCommentaireRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La demande de commentaire est obligatoire");
        }
        validateContent(request.getContenu());
        Commentaire commentaire = getCommentaire(commentaireId);
        ensureTicketSprintIsNotClosed(commentaire.getTicket());

        CurrentMember currentMember = getCurrentMember(commentaire.getTicket());
        if (!isAuthor(commentaire, currentMember.membreEquipe())) {
            throw new IllegalStateException("Vous n'êtes pas autorisé à modifier ce commentaire");
        }

        commentaireMapper.updateEntity(request, commentaire);
        commentaire.setModifiedAt(LocalDateTime.now());
        Commentaire updatedCommentaire = commentaireRepository.save(commentaire);
        Set<String> mentions = extractMentions(updatedCommentaire.getContenu());
        notifyMentionedUsers(updatedCommentaire, currentMember.user(), mentions);

        return toResponse(updatedCommentaire, currentMember, mentions);
    }

    @Override
    @Transactional
    public void deleteCommentaire(UUID commentaireId) {
        Commentaire commentaire = getCommentaire(commentaireId);
        ensureTicketSprintIsNotClosed(commentaire.getTicket());

        CurrentMember currentMember = getCurrentMember(commentaire.getTicket());
        boolean canDelete = isAuthor(commentaire, currentMember.membreEquipe()) || isProjectManager(currentMember.membreEquipe());
        if (!canDelete) {
            throw new IllegalStateException("Vous n'êtes pas autorisé à supprimer ce commentaire");
        }

        commentaire.softDelete(currentMember.userKeycloakId());
        commentaireRepository.save(commentaire);
    }

    private UUID resolveTicketId(UUID pathTicketId, UUID bodyTicketId) {
        if (pathTicketId == null) {
            return bodyTicketId;
        }
        if (bodyTicketId != null && !pathTicketId.equals(bodyTicketId)) {
            throw new IllegalArgumentException("Le ticketId du chemin et celui du body ne correspondent pas");
        }
        return pathTicketId;
    }

    private void validateContent(String contenu) {
        if (contenu == null || contenu.isBlank()) {
            throw new IllegalArgumentException("Le contenu du commentaire est obligatoire");
        }
        if (contenu.length() > 255) {
            throw new IllegalArgumentException("Le contenu du commentaire ne doit pas dépasser 255 caractères");
        }
    }

    private Ticket getTicket(UUID ticketId) {
        if (ticketId == null) {
            throw new IllegalArgumentException("Le ticket est obligatoire");
        }
        return ticketRepository.findByIdAndDeletedFalse(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket introuvable"));
    }

    private Commentaire getCommentaire(UUID commentaireId) {
        return commentaireRepository.findByIdAndDeletedFalse(commentaireId)
                .orElseThrow(() -> new EntityNotFoundException("Commentaire introuvable"));
    }

    private CurrentMember getCurrentMember(Ticket ticket) {
        String userKeycloakId = getCurrentUserKeycloakId();
        UserResponse currentUser;
        try {
            currentUser = userFeignClient.getUserByKeycloakId(userKeycloakId);
        } catch (FeignException.NotFound e) {
            throw new EntityNotFoundException("Utilisateur introuvable", e);
        }

        MembreEquipe membreEquipe = membreEquipeRepository
                .findByUtilisateurIdAndProjet_IdAndDeletedFalse(currentUser.getId(), ticket.getProjet().getId())
                .orElseThrow(() -> new IllegalStateException("Vous n'êtes pas membre de ce projet"));

        return new CurrentMember(userKeycloakId, currentUser, membreEquipe);
    }

    private String getCurrentUserKeycloakId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("Utilisateur non authentifié");
        }
        return jwt.getSubject();
    }

    private void ensureTicketSprintIsNotClosed(Ticket ticket) {
        if (ticket.getIteration() != null
                && ticket.getIteration().getStatut() != null
                && STATUT_ITERATION_CLOTURE.equalsIgnoreCase(ticket.getIteration().getStatut().getCode())) {
            throw new IllegalStateException(SPRINT_CLOTURE_LECTURE_SEULE_MESSAGE);
        }
    }

    private CommentaireResponse toResponse(Commentaire commentaire, CurrentMember currentMember, Set<String> mentions) {
        CommentaireResponse response = commentaireMapper.toResponse(commentaire);
        boolean isAuthor = isAuthor(commentaire, currentMember.membreEquipe());
        boolean isProjectManager = isProjectManager(currentMember.membreEquipe());

        enrichAuthor(response, commentaire);
        response.setCanUpdate(isAuthor);
        response.setCanDelete(isAuthor || isProjectManager);
        response.setMentions(mentions);
        response.setModified(commentaire.getModifiedAt() != null);
        response.setModifiedLabel(formatModifiedLabel(commentaire.getModifiedAt()));

        return response;
    }

    private void enrichAuthor(CommentaireResponse response, Commentaire commentaire) {
        if (commentaire.getMembreEquipe() == null || commentaire.getMembreEquipe().getUtilisateurId() == null) {
            return;
        }
        try {
            UserResponse author = userFeignClient.getUserById(commentaire.getMembreEquipe().getUtilisateurId());
            response.setAuteurNom(author.getNom());
            response.setAuteurPrenom(author.getPrenom());
            response.setAuteurEmail(author.getEmail());
        } catch (FeignException.NotFound e) {
            log.warn("Auteur introuvable pour le commentaire {}", commentaire.getId());
        }
    }

    private String formatModifiedLabel(LocalDateTime modifiedAt) {
        if (modifiedAt == null) {
            return null;
        }
        return "(Modifié le " + modifiedAt.format(MODIFIED_DATE_FORMAT) + ")";
    }

    private boolean isAuthor(Commentaire commentaire, MembreEquipe currentMembreEquipe) {
        return commentaire.getMembreEquipe() != null
                && Objects.equals(commentaire.getMembreEquipe().getId(), currentMembreEquipe.getId());
    }

    private boolean isProjectManager(MembreEquipe membreEquipe) {
        RoleProjet roleProjet = membreEquipe.getRoleProjet();
        if (roleProjet == null) {
            return false;
        }

        String roleCode = normalize(roleProjet.getCode());
        String roleLabel = normalize(roleProjet.getLabel());
        return isManagerRole(roleCode) || isManagerRole(roleLabel);
    }

    private boolean isManagerRole(String role) {
        if (role == null) {
            return false;
        }
        return role.contains("chef") && role.contains("projet")
                || role.contains("manager")
                || role.contains("projectmanager")
                || role.contains("project_manager");
    }

    private Set<String> extractMentions(String contenu) {
        Set<String> mentions = new LinkedHashSet<>();
        if (contenu == null || contenu.isBlank()) {
            return mentions;
        }

        Matcher matcher = MENTION_PATTERN.matcher(contenu);
        while (matcher.find()) {
            mentions.add(matcher.group(1));
        }
        return mentions;
    }

    private void notifyMentionedUsers(Commentaire commentaire, UserResponse author, Set<String> mentions) {
        if (mentions.isEmpty()) {
            return;
        }

        List<MembreEquipe> projectMembers = membreEquipeRepository
                .findAllByProjet_IdAndDeletedFalse(commentaire.getTicket().getProjet().getId());

        for (MembreEquipe member : projectMembers) {
            if (Objects.equals(member.getUtilisateurId(), author.getId())) {
                continue;
            }

            try {
                UserResponse memberUser = userFeignClient.getUserById(member.getUtilisateurId());
                if (isMentioned(memberUser, mentions)) {
                    commentaireNotificationService.notifyMention(commentaire, author, memberUser);
                }
            } catch (FeignException.NotFound e) {
                log.warn("Utilisateur membre introuvable pour l'envoi de mention: {}", member.getUtilisateurId());
            }
        }
    }

    private boolean isMentioned(UserResponse user, Set<String> mentions) {
        Set<String> normalizedMentions = mentions.stream()
                .map(this::normalize)
                .collect(java.util.stream.Collectors.toSet());

        return normalizedMentions.contains(normalize(user.getNom()))
                || normalizedMentions.contains(normalize(user.getPrenom()))
                || normalizedMentions.contains(normalize(user.getEmail()))
                || normalizedMentions.contains(normalize(buildFullName(user)))
                || normalizedMentions.contains(normalize(buildReversedFullName(user)));
    }

    private String buildFullName(UserResponse user) {
        return (user.getPrenom() == null ? "" : user.getPrenom())
                + (user.getNom() == null ? "" : user.getNom());
    }

    private String buildReversedFullName(UserResponse user) {
        return (user.getNom() == null ? "" : user.getNom())
                + (user.getPrenom() == null ? "" : user.getPrenom());
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        return normalized.replaceAll("[^a-z0-9]", "");
    }

    private record CurrentMember(String userKeycloakId, UserResponse user, MembreEquipe membreEquipe) {
    }
}
