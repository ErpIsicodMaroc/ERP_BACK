package ma.erp.toolkit.exception;

/**
 * Exception levée lors d'une erreur de template (Freemarker).
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
public class InvalidTemplateException extends RuntimeException {

    private String templateName;
    private String templatePath;

    public InvalidTemplateException(String message) {
        super(message);
    }

    public InvalidTemplateException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidTemplateException(String message, String templateName, String templatePath) {
        super(message);
        this.templateName = templateName;
        this.templatePath = templatePath;
    }

    public InvalidTemplateException(String message, Throwable cause, String templateName, String templatePath) {
        super(message, cause);
        this.templateName = templateName;
        this.templatePath = templatePath;
    }

    public String getTemplateName() {
        return templateName;
    }

    public String getTemplatePath() {
        return templatePath;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        if (templateName != null) {
            sb.append(" [Template: ").append(templateName).append("]");
        }
        if (templatePath != null) {
            sb.append(" [Path: ").append(templatePath).append("]");
        }
        return sb.toString();
    }
}
