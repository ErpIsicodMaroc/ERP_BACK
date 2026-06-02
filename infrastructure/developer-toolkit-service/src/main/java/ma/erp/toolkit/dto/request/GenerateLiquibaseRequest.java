package ma.erp.toolkit.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.erp.toolkit.model.FieldDefinition;

import java.util.List;

/**
 * Requête pour générer un script Liquibase standalone.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateLiquibaseRequest {

    @NotBlank(message = "Le nom de l'entité est obligatoire")
    private String entityName;

    private String tableName;

    @NotEmpty(message = "Au moins un champ est requis")
    private List<FieldDefinition> fields;

    @Builder.Default
    private String databaseType = "POSTGRESQL";

    @Builder.Default
    private Boolean generateAuditFields = true;

    @Builder.Default
    private Boolean generateSoftDelete = true;

    @Builder.Default
    private Boolean multiTenancy = true;

    private String author;

    private String changesetId;

    /**
     * Calcule le nom de la table.
     */
    public String getTableName() {
        if (tableName == null || tableName.isBlank()) {
            tableName = entityName.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase() + "s";
        }
        return tableName;
    }
}
