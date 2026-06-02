package ma.erp.toolkit.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.erp.toolkit.model.FieldDefinition;
import ma.erp.toolkit.model.GenerationOptions;

import java.util.List;

/**
 * Requête pour générer un CRUD complet en une seule fois.
 * Similaire à GenerateEntityRequest mais orienté CRUD.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateCrudRequest {

    @NotBlank(message = "Le nom du service est obligatoire (ex: comptabilite-service)")
    private String serviceName;

    @NotBlank(message = "Le nom de l'entité est obligatoire (ex: Facture)")
    private String entityName;

    private String tableName;

    private String description;

    private String packageName;

    @Valid
    @NotEmpty(message = "Au moins un champ est requis")
    private List<FieldDefinition> fields;

    @Valid
    private GenerationOptions options;

    private String author;

    private Boolean zipFiles;

    /**
     * Convertit ce CRUD request en GenerateEntityRequest.
     */
    public GenerateEntityRequest toEntityRequest() {
        return GenerateEntityRequest.builder()
                .serviceName(serviceName)
                .entityName(entityName)
                .tableName(tableName)
                .description(description)
                .packageName(packageName)
                .fields(fields)
                .options(options != null ? options : GenerationOptions.builder().build())
                .author(author)
                .zipFiles(zipFiles)
                .build();
    }
}
