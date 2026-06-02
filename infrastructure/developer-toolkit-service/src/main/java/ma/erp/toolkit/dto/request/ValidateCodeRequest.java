package ma.erp.toolkit.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour valider du code généré.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidateCodeRequest {

    @NotBlank(message = "Le code source est obligatoire")
    private String code;

    @NotBlank(message = "Le langage est obligatoire (java, sql, yaml)")
    @Builder.Default
    private String language = "java";

    private String fileName;

    private String className;

    @Builder.Default
    private Boolean strictMode = false;
}
