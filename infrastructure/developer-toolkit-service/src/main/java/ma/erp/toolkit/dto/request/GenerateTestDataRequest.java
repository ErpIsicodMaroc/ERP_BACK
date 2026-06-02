package ma.erp.toolkit.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.erp.toolkit.model.FieldDefinition;

import java.util.List;

/**
 * Requête pour générer des données de test.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateTestDataRequest {

    @NotBlank(message = "Le nom de l'entité est obligatoire")
    private String entityName;

    @NotEmpty(message = "Au moins un champ est requis")
    private List<FieldDefinition> fields;

    @Min(value = 1, message = "Le nombre minimum est 1")
    @Max(value = 1000, message = "Le nombre maximum est 1000")
    @Builder.Default
    private Integer count = 10;

    @Builder.Default
    private String format = "JSON"; // JSON, SQL, CSV

    @Builder.Default
    private String locale = "fr_MA";
}
