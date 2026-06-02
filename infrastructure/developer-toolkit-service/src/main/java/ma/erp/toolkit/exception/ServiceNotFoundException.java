package ma.erp.toolkit.exception;

/**
 * Exception levée lorsqu'un service demandé n'existe pas.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
public class ServiceNotFoundException extends RuntimeException {

    private String serviceName;

    public ServiceNotFoundException(String message) {
        super(message);
    }

    public ServiceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public ServiceNotFoundException(String message, String serviceName) {
        super(message);
        this.serviceName = serviceName;
    }

    public ServiceNotFoundException(String message, Throwable cause, String serviceName) {
        super(message, cause);
        this.serviceName = serviceName;
    }

    public String getServiceName() {
        return serviceName;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        if (serviceName != null) {
            sb.append(" [Service: ").append(serviceName).append("]");
        }
        return sb.toString();
    }
}
