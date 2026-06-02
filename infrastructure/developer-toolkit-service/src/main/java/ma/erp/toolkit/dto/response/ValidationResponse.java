package ma.erp.toolkit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.erp.toolkit.model.ValidationIssue;

import java.util.List;

/**
 * Réponse de validation de code.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResponse {

    private Boolean valid;

    private Integer issueCount;

    private List<ValidationIssue> issues;

    private String summary;

    private List<String> recommendations;
}
