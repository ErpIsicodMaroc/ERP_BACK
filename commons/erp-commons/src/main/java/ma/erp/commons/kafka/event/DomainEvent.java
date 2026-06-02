package ma.erp.commons.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Événement de domaine générique.
 * Encapsule une action sur une entité avec les données avant/après.
 *
 * @param <T> Type de données de l'entité
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DomainEvent<T> extends BaseEvent {

    /**
     * Action effectuée (CREATE, UPDATE, DELETE, etc.).
     */
    private EventAction action;

    /**
     * Type d'entité concernée (ex: User, Order, Product).
     */
    private String entityType;

    /**
     * ID de l'entité concernée.
     */
    private String entityId;

    /**
     * Données de l'entité avant l'action (null pour CREATE).
     */
    private T before;

    /**
     * Données de l'entité après l'action (null pour DELETE).
     */
    private T after;

    /**
     * Métadonnées additionnelles spécifiques au domaine.
     */
    private java.util.Map<String, Object> metadata;

    /**
     * Énumération des actions possibles sur une entité.
     */
    public enum EventAction {
        CREATE,
        UPDATE,
        DELETE,
        RESTORE,
        ARCHIVE,
        ACTIVATE,
        DEACTIVATE
    }

    /**
     * Crée un événement de création.
     */
    public static <T> DomainEvent<T> created(String entityType, String entityId, T data) {
        DomainEvent<T> event = new DomainEvent<>();
        event.setAction(EventAction.CREATE);
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setAfter(data);
        return event;
    }

    /**
     * Crée un événement de mise à jour.
     */
    public static <T> DomainEvent<T> updated(String entityType, String entityId, T before, T after) {
        DomainEvent<T> event = new DomainEvent<>();
        event.setAction(EventAction.UPDATE);
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setBefore(before);
        event.setAfter(after);
        return event;
    }

    /**
     * Crée un événement de suppression.
     */
    public static <T> DomainEvent<T> deleted(String entityType, String entityId, T data) {
        DomainEvent<T> event = new DomainEvent<>();
        event.setAction(EventAction.DELETE);
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setBefore(data);
        return event;
    }
}
