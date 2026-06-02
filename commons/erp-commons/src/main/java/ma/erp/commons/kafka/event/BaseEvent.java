package ma.erp.commons.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Classe de base pour tous les événements Kafka.
 * Contient les métadonnées communes pour la traçabilité et le tracking.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseEvent implements Serializable {

    /**
     * ID unique de l'événement.
     */
    private UUID eventId;

    /**
     * Type de l'événement (ex: USER_CREATED, ORDER_PLACED).
     */
    private String eventType;

    /**
     * Timestamp de création de l'événement.
     */
    private LocalDateTime timestamp;

    /**
     * ID de l'utilisateur qui a déclenché l'événement.
     */
    private String userId;

    /**
     * Service source qui a émis l'événement.
     */
    private String source;

    /**
     * Version du schéma de l'événement pour la compatibilité.
     */
    private String version;

    /**
     * ID de corrélation pour tracer les événements liés.
     */
    private UUID correlationId;

    /**
     * Initialise les métadonnées de base si non définies.
     */
    public void initMetadata(String eventType, String source) {
        if (this.eventId == null) {
            this.eventId = UUID.randomUUID();
        }
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
        if (this.eventType == null) {
            this.eventType = eventType;
        }
        if (this.source == null) {
            this.source = source;
        }
        if (this.version == null) {
            this.version = "1.0";
        }
        if (this.correlationId == null) {
            this.correlationId = UUID.randomUUID();
        }
    }
}
