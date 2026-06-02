package ma.erp.toolkit.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Définition d'un champ d'entité.
 * Contient toutes les métadonnées nécessaires pour générer le code.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldDefinition {

    @NotBlank(message = "Le nom du champ est obligatoire")
    private String name;

    @NotBlank(message = "Le type du champ est obligatoire")
    private String type; // String, Integer, UUID, BigDecimal, LocalDate, LocalDateTime, Boolean, Long, Double

    private String description;
    
    private Boolean required; // NOT NULL en SQL
    
    private Boolean unique; // UNIQUE constraint
    
    private Integer maxLength; // Pour VARCHAR
    
    private Integer minLength;
    
    private String columnName; // Nom personnalisé en BDD (sinon snake_case auto)
    
    private String defaultValue;
    
    private List<String> validations; // @Email, @Min(0), @Max(100), @Pattern(regex="...")
    
    private Boolean indexed; // Créer un index sur ce champ
    
    private String referencedEntity; // Pour les relations (ex: "Client" pour clientId)
    
    private String relationType; // MANY_TO_ONE, ONE_TO_MANY, ONE_TO_ONE, MANY_TO_MANY
    
    private String joinColumn; // Nom de la colonne de jointure
    
    private Boolean nullable; // true si NULL autorisé
    
    private String enumValues; // Pour les enums : "PENDING,VALIDATED,REJECTED"
}
