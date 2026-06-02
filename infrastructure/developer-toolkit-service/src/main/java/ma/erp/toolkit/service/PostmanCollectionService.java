package ma.erp.toolkit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.model.FieldDefinition;
import ma.erp.toolkit.model.GeneratedFile;
import ma.erp.toolkit.util.CodeFormatter;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service de génération de collections Postman.
 * Génère une collection Postman JSON prête à importer pour tester les endpoints.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostmanCollectionService {

    private final CodeFormatter codeFormatter;

    /**
     * Génère une collection Postman pour l'entité.
     *
     * @param request     la requête de génération
     * @param packageName le package de base
     * @return le fichier JSON de la collection Postman
     */
    public GeneratedFile generate(GenerateEntityRequest request, String packageName) {
        String entityName = request.getEntityName();
        String entityPath = entityName.toLowerCase() + "s";
        String baseUrl = "{{baseUrl}}/" + request.getServiceName().replace("-service", "") + "/api/v1/" + entityPath;

        log.info("Generating Postman collection for entity: {}", entityName);

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"info\": {\n");
        json.append("    \"name\": \"").append(entityName).append(" - CRUD API\",\n");
        json.append("    \"description\": \"Collection Postman pour l'entité ").append(entityName).append(" - Générée par Developer Toolkit\",\n");
        json.append("    \"schema\": \"https://schema.getpostman.com/json/collection/v2.1.0/collection.json\"\n");
        json.append("  },\n");
        json.append("  \"variable\": [\n");
        json.append("    { \"key\": \"baseUrl\", \"value\": \"http://localhost:8080\", \"type\": \"string\" },\n");
        json.append("    { \"key\": \"id\", \"value\": \"\", \"type\": \"string\" },\n");
        json.append("    { \"key\": \"token\", \"value\": \"\", \"type\": \"string\" }\n");
        json.append("  ],\n");
        json.append("  \"item\": [\n");

        // GET all
        json.append("    {\n");
        json.append("      \"name\": \"Get All ").append(entityName).append("s\",\n");
        json.append("      \"request\": {\n");
        json.append("        \"method\": \"GET\",\n");
        json.append("        \"header\": [{ \"key\": \"Authorization\", \"value\": \"Bearer {{token}}\" }],\n");
        json.append("        \"url\": { \"raw\": \"").append(baseUrl).append("?page=0&size=20\", \"host\": [\"{{baseUrl}}\"], ");
        json.append("\"path\": [\"").append(request.getServiceName().replace("-service", "")).append("\", \"api\", \"v1\", \"").append(entityPath).append("\"], ");
        json.append("\"query\": [{ \"key\": \"page\", \"value\": \"0\" }, { \"key\": \"size\", \"value\": \"20\" }] }\n");
        json.append("      }\n");
        json.append("    },\n");

        // GET by ID
        json.append("    {\n");
        json.append("      \"name\": \"Get ").append(entityName).append(" by ID\",\n");
        json.append("      \"request\": {\n");
        json.append("        \"method\": \"GET\",\n");
        json.append("        \"header\": [{ \"key\": \"Authorization\", \"value\": \"Bearer {{token}}\" }],\n");
        json.append("        \"url\": { \"raw\": \"").append(baseUrl).append("/{{id}}\" }\n");
        json.append("      }\n");
        json.append("    },\n");

        // POST create
        json.append("    {\n");
        json.append("      \"name\": \"Create ").append(entityName).append("\",\n");
        json.append("      \"request\": {\n");
        json.append("        \"method\": \"POST\",\n");
        json.append("        \"header\": [\n");
        json.append("          { \"key\": \"Content-Type\", \"value\": \"application/json\" },\n");
        json.append("          { \"key\": \"Authorization\", \"value\": \"Bearer {{token}}\" }\n");
        json.append("        ],\n");
        json.append("        \"body\": { \"mode\": \"raw\", \"raw\": \"").append(generateSampleBody(request.getFields()).replace("\"", "\\\"")).append("\" },\n");
        json.append("        \"url\": { \"raw\": \"").append(baseUrl).append("\" }\n");
        json.append("      }\n");
        json.append("    },\n");

        // PUT update
        json.append("    {\n");
        json.append("      \"name\": \"Update ").append(entityName).append("\",\n");
        json.append("      \"request\": {\n");
        json.append("        \"method\": \"PUT\",\n");
        json.append("        \"header\": [\n");
        json.append("          { \"key\": \"Content-Type\", \"value\": \"application/json\" },\n");
        json.append("          { \"key\": \"Authorization\", \"value\": \"Bearer {{token}}\" }\n");
        json.append("        ],\n");
        json.append("        \"body\": { \"mode\": \"raw\", \"raw\": \"").append(generateSampleBody(request.getFields()).replace("\"", "\\\"")).append("\" },\n");
        json.append("        \"url\": { \"raw\": \"").append(baseUrl).append("/{{id}}\" }\n");
        json.append("      }\n");
        json.append("    },\n");

        // DELETE
        json.append("    {\n");
        json.append("      \"name\": \"Delete ").append(entityName).append("\",\n");
        json.append("      \"request\": {\n");
        json.append("        \"method\": \"DELETE\",\n");
        json.append("        \"header\": [{ \"key\": \"Authorization\", \"value\": \"Bearer {{token}}\" }],\n");
        json.append("        \"url\": { \"raw\": \"").append(baseUrl).append("/{{id}}\" }\n");
        json.append("      }\n");
        json.append("    }\n");

        json.append("  ]\n");
        json.append("}\n");

        String content = json.toString();

        return GeneratedFile.builder()
                .fileName(entityName + "_Postman_Collection.json")
                .filePath("postman/" + entityName + "_Postman_Collection.json")
                .content(content)
                .fileType("POSTMAN")
                .language("json")
                .linesOfCode(codeFormatter.countLines(content))
                .sizeInBytes(codeFormatter.calculateSize(content))
                .build();
    }

    /**
     * Génère un body JSON d'exemple à partir des champs.
     */
    private String generateSampleBody(List<FieldDefinition> fields) {
        StringBuilder body = new StringBuilder("{");
        boolean first = true;
        for (FieldDefinition field : fields) {
            if (!first) body.append(", ");
            body.append("\\\"").append(field.getName()).append("\\\": ");
            body.append(getSampleValue(field));
            first = false;
        }
        body.append("}");
        return body.toString();
    }

    private String getSampleValue(FieldDefinition field) {
        return switch (field.getType().toLowerCase()) {
            case "string" -> "\\\"example\\\"";
            case "integer", "int" -> "0";
            case "long" -> "0";
            case "double" -> "0.0";
            case "bigdecimal" -> "0.00";
            case "boolean" -> "true";
            case "localdate" -> "\\\"2026-01-01\\\"";
            case "localdatetime" -> "\\\"2026-01-01T00:00:00\\\"";
            case "uuid" -> "\\\"00000000-0000-0000-0000-000000000000\\\"";
            default -> "null";
        };
    }
}
