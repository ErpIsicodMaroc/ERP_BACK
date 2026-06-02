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
 * Requête pour générer une entité complète.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateEntityRequest {

    @NotBlank(message = "Le nom du service est obligatoire (ex: comptabilite-service)")
    private String serviceName;

    @NotBlank(message = "Le nom de l'entité est obligatoire (ex: Facture)")
    private String entityName;

    private String tableName; // Optionnel : nom de la table en BDD (sinon pluriel snake_case)

    private String description; // Description de l'entité

    private String packageName; // Optionnel : package personnalisé (sinon dérivé du serviceName)

    @Valid
    @NotEmpty(message = "Au moins un champ est requis")
    private List<FieldDefinition> fields;

    @Valid
    private GenerationOptions options;

    private List<String> interfaces; // Interfaces supplémentaires à implémenter

    private List<String> annotations; // Annotations supplémentaires

    private String author; // Nom de l'auteur pour la Javadoc

    private Boolean zipFiles; // true = retourner un ZIP, false = JSON avec le code

    /**
     * Initialise les options par défaut si non fournies.
     */
    public GenerationOptions getOptions() {
        if (options == null) {
            options = GenerationOptions.builder().build();
        }
        return options;
    }

    /**
     * Calcule le nom du package si non fourni.
     */
    public String getPackageName() {
        if (packageName == null || packageName.isBlank()) {
            // Convertir le serviceName en suffixe de package
            // ex: "comptabilite-service" → "comptabiliteservice"
            String sanitized = serviceName
                    .toLowerCase()
                    .replace("-service", "service")
                    .replace("_", "")
                    .replace("-", "");
            packageName = "net.isicod.erp." + sanitized;
        }
        return packageName;
    }

    /**
     * Calcule le nom de la table si non fourni.
     */
    public String getTableName() {
        if (tableName == null || tableName.isBlank()) {
            // Convertir CamelCase en snake_case et ajouter 's'
            tableName = toSnakeCase(entityName) + "s";
        }
        return tableName;
    }

    private String toSnakeCase(String camelCase) {
        return camelCase.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
}
