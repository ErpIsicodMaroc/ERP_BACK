package ma.erp.toolkit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.model.GeneratedFile;
import ma.erp.toolkit.util.CodeFormatter;
import org.springframework.stereotype.Service;

/**
 * Service de génération d'annotations et documentation Swagger/OpenAPI.
 * Génère la documentation OpenAPI YAML pour les endpoints.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SwaggerGeneratorService {

    private final CodeFormatter codeFormatter;

    /**
     * Génère le fichier OpenAPI YAML pour une entité.
     *
     * @param request     la requête de génération
     * @param packageName le package de base
     * @return le fichier YAML OpenAPI
     */
    public GeneratedFile generate(GenerateEntityRequest request, String packageName) {
        String entityName = request.getEntityName();
        String entityPath = entityName.toLowerCase() + "s";
        String tag = entityName + " Management";

        log.info("Generating OpenAPI spec for entity: {}", entityName);

        StringBuilder yaml = new StringBuilder();
        yaml.append("openapi: 3.0.3\n");
        yaml.append("info:\n");
        yaml.append("  title: ").append(entityName).append(" API\n");
        yaml.append("  description: API CRUD pour l'entité ").append(entityName).append("\n");
        yaml.append("  version: 1.0.0\n");
        yaml.append("  contact:\n");
        yaml.append("    name: ERP ISICOD Team\n\n");

        yaml.append("tags:\n");
        yaml.append("  - name: ").append(tag).append("\n");
        yaml.append("    description: Opérations CRUD sur ").append(entityName).append("\n\n");

        yaml.append("paths:\n");

        // GET all + POST
        yaml.append("  /api/v1/").append(entityPath).append(":\n");
        yaml.append("    get:\n");
        yaml.append("      tags: [").append(tag).append("]\n");
        yaml.append("      summary: Obtenir la liste des ").append(entityName).append("s\n");
        yaml.append("      parameters:\n");
        yaml.append("        - name: page\n          in: query\n          schema: { type: integer, default: 0 }\n");
        yaml.append("        - name: size\n          in: query\n          schema: { type: integer, default: 20 }\n");
        yaml.append("      responses:\n");
        yaml.append("        '200':\n");
        yaml.append("          description: Liste paginée\n");
        yaml.append("          content:\n");
        yaml.append("            application/json:\n");
        yaml.append("              schema:\n");
        yaml.append("                $ref: '#/components/schemas/PageResponse'\n");
        yaml.append("    post:\n");
        yaml.append("      tags: [").append(tag).append("]\n");
        yaml.append("      summary: Créer un(e) ").append(entityName).append("\n");
        yaml.append("      requestBody:\n");
        yaml.append("        required: true\n");
        yaml.append("        content:\n");
        yaml.append("          application/json:\n");
        yaml.append("            schema:\n");
        yaml.append("              $ref: '#/components/schemas/").append(entityName).append("CreateDTO'\n");
        yaml.append("      responses:\n");
        yaml.append("        '201':\n");
        yaml.append("          description: Créé avec succès\n\n");

        // GET/PUT/DELETE by ID
        yaml.append("  /api/v1/").append(entityPath).append("/{id}:\n");
        yaml.append("    get:\n");
        yaml.append("      tags: [").append(tag).append("]\n");
        yaml.append("      summary: Obtenir un(e) ").append(entityName).append(" par ID\n");
        yaml.append("      parameters:\n");
        yaml.append("        - name: id\n          in: path\n          required: true\n          schema: { type: string, format: uuid }\n");
        yaml.append("      responses:\n");
        yaml.append("        '200':\n          description: Trouvé\n");
        yaml.append("        '404':\n          description: Non trouvé\n");
        yaml.append("    put:\n");
        yaml.append("      tags: [").append(tag).append("]\n");
        yaml.append("      summary: Mettre à jour un(e) ").append(entityName).append("\n");
        yaml.append("      parameters:\n");
        yaml.append("        - name: id\n          in: path\n          required: true\n          schema: { type: string, format: uuid }\n");
        yaml.append("      requestBody:\n");
        yaml.append("        required: true\n");
        yaml.append("        content:\n");
        yaml.append("          application/json:\n");
        yaml.append("            schema:\n");
        yaml.append("              $ref: '#/components/schemas/").append(entityName).append("UpdateDTO'\n");
        yaml.append("      responses:\n");
        yaml.append("        '200':\n          description: Mis à jour\n");
        yaml.append("    delete:\n");
        yaml.append("      tags: [").append(tag).append("]\n");
        yaml.append("      summary: Supprimer un(e) ").append(entityName).append("\n");
        yaml.append("      parameters:\n");
        yaml.append("        - name: id\n          in: path\n          required: true\n          schema: { type: string, format: uuid }\n");
        yaml.append("      responses:\n");
        yaml.append("        '204':\n          description: Supprimé\n\n");

        // Components/Schemas
        yaml.append("components:\n");
        yaml.append("  schemas:\n");
        yaml.append("    ").append(entityName).append("CreateDTO:\n");
        yaml.append("      type: object\n");
        yaml.append("      properties:\n");
        for (var field : request.getFields()) {
            yaml.append("        ").append(field.getName()).append(":\n");
            yaml.append("          type: ").append(toOpenApiType(field.getType())).append("\n");
            if (field.getDescription() != null) {
                yaml.append("          description: ").append(field.getDescription()).append("\n");
            }
        }

        yaml.append("    ").append(entityName).append("UpdateDTO:\n");
        yaml.append("      type: object\n");
        yaml.append("      properties:\n");
        for (var field : request.getFields()) {
            yaml.append("        ").append(field.getName()).append(":\n");
            yaml.append("          type: ").append(toOpenApiType(field.getType())).append("\n");
        }

        yaml.append("    PageResponse:\n");
        yaml.append("      type: object\n");
        yaml.append("      properties:\n");
        yaml.append("        content: { type: array }\n");
        yaml.append("        totalElements: { type: integer }\n");
        yaml.append("        totalPages: { type: integer }\n");
        yaml.append("        page: { type: integer }\n");
        yaml.append("        size: { type: integer }\n");

        String content = yaml.toString();

        return GeneratedFile.builder()
                .fileName(entityName + "-api.yml")
                .filePath("docs/openapi/" + entityName + "-api.yml")
                .content(content)
                .fileType("SWAGGER")
                .language("yaml")
                .linesOfCode(codeFormatter.countLines(content))
                .sizeInBytes(codeFormatter.calculateSize(content))
                .build();
    }

    private String toOpenApiType(String javaType) {
        return switch (javaType.toLowerCase()) {
            case "string", "uuid" -> "string";
            case "integer", "int" -> "integer";
            case "long" -> "integer";
            case "double", "bigdecimal" -> "number";
            case "boolean" -> "boolean";
            case "localdate", "localdatetime" -> "string";
            default -> "string";
        };
    }
}
