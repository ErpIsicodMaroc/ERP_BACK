package ma.erp.toolkit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.exception.CodeGenerationException;
import ma.erp.toolkit.model.FieldDefinition;
import ma.erp.toolkit.model.GeneratedFile;
import ma.erp.toolkit.util.CodeFormatter;
import ma.erp.toolkit.util.NamingUtils;
import ma.erp.toolkit.util.TypeConverter;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Générateur de scripts Liquibase.
 * Génère les changesets XML pour créer les tables.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LiquibaseGeneratorService {

    private final TypeConverter typeConverter;
    private final NamingUtils namingUtils;
    private final CodeFormatter codeFormatter;

    /**
     * Génère un script Liquibase pour créer la table.
     */
    public GeneratedFile generate(GenerateEntityRequest request) {
        try {
            String tableName = request.getTableName();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String fileName = timestamp + "_create_" + tableName + "_table.xml";
            
            StringBuilder content = new StringBuilder();
            
            // En-tête XML
            content.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            content.append("<databaseChangeLog\n");
            content.append("        xmlns=\"http://www.liquibase.org/xml/ns/dbchangelog\"\n");
            content.append("        xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n");
            content.append("        xsi:schemaLocation=\"http://www.liquibase.org/xml/ns/dbchangelog\n");
            content.append("        http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-4.20.xsd\">\n\n");
            
            // ChangeSet
            content.append("    <changeSet id=\"").append(timestamp).append("-1\" author=\"")
                    .append(request.getAuthor() != null ? request.getAuthor() : "erp-toolkit").append("\">\n");
            content.append("        <comment>Création de la table ").append(tableName).append("</comment>\n\n");
            
            // CreateTable
            content.append("        <createTable tableName=\"").append(tableName).append("\">\n");
            
            // Colonne ID si pas BaseEntity
            if (!Boolean.TRUE.equals(request.getOptions().getExtendBaseClasses())) {
                content.append("            <column name=\"id\" type=\"UUID\">\n");
                content.append("                <constraints primaryKey=\"true\" nullable=\"false\"/>\n");
                content.append("            </column>\n\n");
            }
            
            // Champs de l'entité
            for (FieldDefinition field : request.getFields()) {
                addColumnDefinition(content, field);
            }
            
            // Champs d'audit si demandé
            if (Boolean.TRUE.equals(request.getOptions().getGenerateAuditFields()) && 
                !Boolean.TRUE.equals(request.getOptions().getExtendBaseClasses())) {
                content.append("            <!-- Champs d'audit -->\n");
                content.append("            <column name=\"created_at\" type=\"TIMESTAMP\" defaultValueComputed=\"CURRENT_TIMESTAMP\">\n");
                content.append("                <constraints nullable=\"false\"/>\n");
                content.append("            </column>\n");
                content.append("            <column name=\"updated_at\" type=\"TIMESTAMP\" defaultValueComputed=\"CURRENT_TIMESTAMP\">\n");
                content.append("                <constraints nullable=\"false\"/>\n");
                content.append("            </column>\n");
                content.append("            <column name=\"created_by\" type=\"VARCHAR(255)\"/>\n");
                content.append("            <column name=\"updated_by\" type=\"VARCHAR(255)\"/>\n\n");
            }
            
            // Soft delete si demandé
            if (Boolean.TRUE.equals(request.getOptions().getGenerateSoftDelete()) && 
                !Boolean.TRUE.equals(request.getOptions().getExtendBaseClasses())) {
                content.append("            <!-- Soft delete -->\n");
                content.append("            <column name=\"is_deleted\" type=\"BOOLEAN\" defaultValueBoolean=\"false\">\n");
                content.append("                <constraints nullable=\"false\"/>\n");
                content.append("            </column>\n");
                content.append("            <column name=\"deleted_at\" type=\"TIMESTAMP\"/>\n\n");
            }
            
            // Multi-tenancy si demandé
            if (Boolean.TRUE.equals(request.getOptions().getMultiTenancy()) && 
                !Boolean.TRUE.equals(request.getOptions().getExtendBaseClasses())) {
                content.append("            <!-- Multi-tenancy -->\n");
                content.append("            <column name=\"tenant_id\" type=\"UUID\">\n");
                content.append("                <constraints nullable=\"false\"/>\n");
                content.append("            </column>\n\n");
            }
            
            content.append("        </createTable>\n\n");
            
            // Créer les index
            for (FieldDefinition field : request.getFields()) {
                if (Boolean.TRUE.equals(field.getIndexed())) {
                    String indexName = "idx_" + tableName + "_" + namingUtils.camelToSnakeCase(field.getName());
                    String columnName = field.getColumnName() != null ? field.getColumnName() : namingUtils.camelToSnakeCase(field.getName());
                    
                    content.append("        <createIndex indexName=\"").append(indexName).append("\" tableName=\"").append(tableName).append("\">\n");
                    content.append("            <column name=\"").append(columnName).append("\"/>\n");
                    content.append("        </createIndex>\n\n");
                }
            }
            
            content.append("    </changeSet>\n\n");
            content.append("</databaseChangeLog>\n");
            
            String finalContent = content.toString();
            
            return GeneratedFile.builder()
                    .fileName(fileName)
                    .filePath("src/main/resources/db/changelog/" + fileName)
                    .content(finalContent)
                    .fileType("LIQUIBASE")
                    .language("xml")
                    .linesOfCode(codeFormatter.countAllLines(finalContent))
                    .sizeInBytes(codeFormatter.calculateSize(finalContent))
                    .checksum(codeFormatter.calculateChecksum(finalContent))
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to generate Liquibase script: {}", e.getMessage(), e);
            throw new CodeGenerationException(
                    "Failed to generate Liquibase script: " + e.getMessage(),
                    e,
                    request.getEntityName(),
                    request.getServiceName(),
                    "LIQUIBASE"
            );
        }
    }

    /**
     * Ajoute la définition d'une colonne.
     */
    private void addColumnDefinition(StringBuilder content, FieldDefinition field) {
        String columnName = field.getColumnName() != null ? 
                field.getColumnName() : namingUtils.camelToSnakeCase(field.getName());
        String sqlType = typeConverter.toSqlType(field.getType(), field.getMaxLength());
        
        content.append("            <column name=\"").append(columnName).append("\" type=\"").append(sqlType).append("\"");
        
        if (field.getDefaultValue() != null) {
            content.append(" defaultValue=\"").append(field.getDefaultValue()).append("\"");
        }
        
        content.append(">\n");
        
        // Constraints
        boolean hasConstraints = Boolean.TRUE.equals(field.getRequired()) || 
                                 Boolean.TRUE.equals(field.getUnique());
        
        if (hasConstraints) {
            content.append("                <constraints");
            
            if (Boolean.TRUE.equals(field.getRequired()) || Boolean.FALSE.equals(field.getNullable())) {
                content.append(" nullable=\"false\"");
            }
            
            if (Boolean.TRUE.equals(field.getUnique())) {
                content.append(" unique=\"true\"");
            }
            
            content.append("/>\n");
        }
        
        content.append("            </column>\n");
        
        // Commentaire si description existe
        if (field.getDescription() != null && !field.getDescription().isBlank()) {
            content.append("            <!-- ").append(field.getDescription()).append(" -->\n");
        }
        
        content.append("\n");
    }
}
