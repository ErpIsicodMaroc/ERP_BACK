package ma.erp.commons.kafka.consumer;

import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.kafka.event.DomainEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.support.Acknowledgment;

/**
 * Consumer abstrait pour la consommation d'événements Kafka.
 * Fournit une structure et des méthodes communes pour tous les consumers.
 */
@Slf4j
public abstract class AbstractEventConsumer<T> {

    /**
     * Traite un événement de domaine.
     * Doit être implémenté par les classes filles.
     */
    protected abstract void handleDomainEvent(DomainEvent<T> event);

    /**
     * Retourne le nom du consumer pour les logs.
     */
    protected abstract String getConsumerName();

    /**
     * Traite un message Kafka avec gestion des erreurs et acknowledgment.
     */
    protected void processMessage(
            ConsumerRecord<String, DomainEvent<T>> record, 
            Acknowledgment acknowledgment) {
        
        DomainEvent<T> event = record.value();
        
        log.debug("{} - Réception événement {} pour {} (ID: {}) - partition: {}, offset: {}", 
            getConsumerName(),
            event.getAction(), 
            event.getEntityType(), 
            event.getEntityId(),
            record.partition(),
            record.offset());

        try {
            // Traite l'événement
            handleDomainEvent(event);
            
            // Acknowledge le message si tout s'est bien passé
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
            
            log.info("{} - Événement {} traité avec succès pour {} (ID: {})", 
                getConsumerName(),
                event.getAction(), 
                event.getEntityType(), 
                event.getEntityId());
            
        } catch (Exception ex) {
            log.error("{} - Erreur lors du traitement de l'événement {} pour {} (ID: {}): {}", 
                getConsumerName(),
                event.getAction(), 
                event.getEntityType(), 
                event.getEntityId(),
                ex.getMessage(), 
                ex);
            
            // On ne fait pas d'acknowledge en cas d'erreur
            // Le message sera retraité selon la config Kafka
            onError(event, ex);
        }
    }

    /**
     * Gère les erreurs de traitement.
     * Peut être surchargé pour implémenter une logique personnalisée.
     */
    protected void onError(DomainEvent<T> event, Exception ex) {
        // Par défaut, ne fait rien
        // Les classes filles peuvent implémenter une logique de retry, DLQ, etc.
    }

    /**
     * Hook appelé avant le traitement de l'événement.
     * Peut être surchargé pour validation, transformation, etc.
     */
    protected void beforeHandle(DomainEvent<T> event) {
        // Par défaut, ne fait rien
    }

    /**
     * Hook appelé après le traitement réussi de l'événement.
     * Peut être surchargé pour cleanup, notification, etc.
     */
    protected void afterHandle(DomainEvent<T> event) {
        // Par défaut, ne fait rien
    }
}
