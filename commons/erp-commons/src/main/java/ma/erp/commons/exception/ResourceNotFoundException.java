package ma.erp.commons.exception;

import lombok.Getter;

import java.util.UUID;

/**
 * Exception levée lorsqu'une ressource n'est pas trouvée.
 */
@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final Object resourceId;

    public ResourceNotFoundException(String resourceName, UUID id) {
        super(String.format("%s non trouvé avec l'ID: %s", resourceName, id));
        this.resourceName = resourceName;
        this.resourceId = id;
    }

    public ResourceNotFoundException(String resourceName, String id) {
        super(String.format("%s non trouvé avec l'ID: %s", resourceName, id));
        this.resourceName = resourceName;
        this.resourceId = id;
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s non trouvé avec l'ID: %s", resourceName, id));
        this.resourceName = resourceName;
        this.resourceId = id;
    }

    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = "Resource";
        this.resourceId = null;
    }
}
