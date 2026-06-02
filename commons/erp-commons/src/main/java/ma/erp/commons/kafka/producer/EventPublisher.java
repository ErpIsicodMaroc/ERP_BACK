package ma.erp.commons.kafka.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.kafka.event.BaseEvent;
import ma.erp.commons.kafka.event.DomainEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Publisher générique pour les événements Kafka.
 * Facilite l'envoi d'événements avec gestion des erreurs et logs.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publie un événement sur un topic Kafka.
     *
     * @param topic Topic Kafka cible
     * @param event Événement à publier
     * @return CompletableFuture du résultat d'envoi
     */
    public <T extends BaseEvent> CompletableFuture<SendResult<String, Object>> publish(
            String topic, T event) {
        
        log.debug("Publication de l'événement {} sur le topic {}", 
            event.getEventType(), topic);

        CompletableFuture<SendResult<String, Object>> future = 
            kafkaTemplate.send(topic, event.getEventId().toString(), event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Échec de publication de l'événement {} sur le topic {}: {}", 
                    event.getEventType(), topic, ex.getMessage(), ex);
            } else {
                log.info("Événement {} publié avec succès sur le topic {} - partition: {}, offset: {}", 
                    event.getEventType(), 
                    topic,
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            }
        });

        return future;
    }

    /**
     * Publie un événement de domaine.
     */
    public <T> CompletableFuture<SendResult<String, Object>> publishDomainEvent(
            String topic, DomainEvent<T> event) {
        
        log.debug("Publication de l'événement de domaine {} pour {} avec ID {}", 
            event.getAction(), event.getEntityType(), event.getEntityId());

        return publish(topic, event);
    }

    /**
     * Publie un événement avec une clé personnalisée.
     */
    public <T extends BaseEvent> CompletableFuture<SendResult<String, Object>> publishWithKey(
            String topic, String key, T event) {
        
        log.debug("Publication de l'événement {} sur le topic {} avec la clé {}", 
            event.getEventType(), topic, key);

        CompletableFuture<SendResult<String, Object>> future = 
            kafkaTemplate.send(topic, key, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Échec de publication avec clé {} sur {}: {}", 
                    key, topic, ex.getMessage(), ex);
            } else {
                log.info("Événement publié avec clé {} sur {} - partition: {}, offset: {}", 
                    key, topic,
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            }
        });

        return future;
    }

    /**
     * Publie un événement de manière synchrone (bloquant).
     * À utiliser avec précaution car bloque le thread.
     */
    public <T extends BaseEvent> SendResult<String, Object> publishSync(
            String topic, T event) throws Exception {
        
        log.debug("Publication SYNCHRONE de l'événement {} sur {}", 
            event.getEventType(), topic);

        try {
            SendResult<String, Object> result = 
                kafkaTemplate.send(topic, event.getEventId().toString(), event).get();
            
            log.info("Événement {} publié de manière synchrone sur {} - partition: {}, offset: {}", 
                event.getEventType(), topic,
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset());
            
            return result;
        } catch (Exception ex) {
            log.error("Échec de publication synchrone de {} sur {}: {}", 
                event.getEventType(), topic, ex.getMessage(), ex);
            throw ex;
        }
    }
}
