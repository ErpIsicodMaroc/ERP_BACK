package ma.erp.toolkit.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Représente un template de code (Freemarker).
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodeTemplate {

    private String templateName; // Ex: entity.ftl

    private String templatePath; // Ex: templates/entity.ftl

    private String description;

    private String category; // ENTITY, DTO, REPOSITORY, SERVICE, CONTROLLER

    private String language; // java, sql, yaml

    private Boolean active;
}
