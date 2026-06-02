package ma.erp.toolkit.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Représente un problème de validation dans le code généré.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationIssue {

    private String fileName;

    private String className;

    private Integer lineNumber;

    private String severity; // ERROR, WARNING, INFO

    private String message;

    private String code; // Ex: MISSING_ANNOTATION, INVALID_TYPE

    private String suggestion; // Suggestion de correction
}
