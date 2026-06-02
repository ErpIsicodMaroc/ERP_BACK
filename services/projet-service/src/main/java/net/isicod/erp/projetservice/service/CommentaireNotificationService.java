package net.isicod.erp.projetservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.kafka.config.KafkaTopics;
import net.isicod.erp.projetservice.dto.response.UserResponse;
import net.isicod.erp.projetservice.entity.Commentaire;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentaireNotificationService {

    private static final String EVENT_TYPE = "TICKET_COMMENT_MENTION";
    private static final String SOURCE = "projet-service";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void notifyMention(Commentaire commentaire, UserResponse author, UserResponse mentionedUser) {
        if (mentionedUser == null || mentionedUser.getId() == null) {
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("eventId", UUID.randomUUID());
        payload.put("eventType", EVENT_TYPE);
        payload.put("source", SOURCE);
        payload.put("timestamp", LocalDateTime.now());
        payload.put("ticketId", commentaire.getTicket().getId());
        payload.put("commentaireId", commentaire.getId());
        payload.put("mentionedUserId", mentionedUser.getId());
        payload.put("mentionedUserEmail", mentionedUser.getEmail());
        payload.put("authorUserId", author.getId());
        payload.put("authorNom", author.getNom());
        payload.put("authorPrenom", author.getPrenom());
        payload.put("message", buildMessage(author, commentaire));

        kafkaTemplate.send(KafkaTopics.NOTIFICATION_PUSH, commentaire.getId().toString(), payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Echec d'envoi de la notification mention pour le commentaire {}: {}",
                                commentaire.getId(), ex.getMessage());
                    } else {
                        log.info("Notification mention envoyee pour le commentaire {} vers l'utilisateur {}",
                                commentaire.getId(), mentionedUser.getId());
                    }
                });
    }

    private String buildMessage(UserResponse author, Commentaire commentaire) {
        String authorName = String.join(" ",
                author.getPrenom() == null ? "" : author.getPrenom(),
                author.getNom() == null ? "" : author.getNom()).trim();
        if (authorName.isBlank()) {
            authorName = "Un membre du projet";
        }
        return authorName + " vous a mentionne dans un commentaire du ticket "
                + commentaire.getTicket().getTitre();
    }
}
