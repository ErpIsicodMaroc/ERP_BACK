package ma.erp.toolkit.exception;

/**
 * Exception levée lors d'une erreur de génération de code.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
public class CodeGenerationException extends RuntimeException {

    private String entityName;
    private String serviceName;
    private String phase; // ENTITY, DTO, SERVICE, etc.

    public CodeGenerationException(String message) {
        super(message);
    }

    public CodeGenerationException(String message, Throwable cause) {
        super(message, cause);
    }

    public CodeGenerationException(String message, String entityName, String serviceName, String phase) {
        super(message);
        this.entityName = entityName;
        this.serviceName = serviceName;
        this.phase = phase;
    }

    public CodeGenerationException(String message, Throwable cause, String entityName, String serviceName, String phase) {
        super(message, cause);
        this.entityName = entityName;
        this.serviceName = serviceName;
        this.phase = phase;
    }

    public String getEntityName() {
        return entityName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getPhase() {
        return phase;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        if (entityName != null) {
            sb.append(" [Entity: ").append(entityName).append("]");
        }
        if (serviceName != null) {
            sb.append(" [Service: ").append(serviceName).append("]");
        }
        if (phase != null) {
            sb.append(" [Phase: ").append(phase).append("]");
        }
        return sb.toString();
    }
}
