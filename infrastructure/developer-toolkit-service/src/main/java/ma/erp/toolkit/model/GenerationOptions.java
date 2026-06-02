package ma.erp.toolkit.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Options de génération de code.
 * Permet de personnaliser ce qui doit être généré.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerationOptions {

    @Builder.Default
    private Boolean generateEntity = true;

    @Builder.Default
    private Boolean generateDTOs = true; // Response, Create, Update

    @Builder.Default
    private Boolean generateRepository = true;

    @Builder.Default
    private Boolean generateService = true; // Interface + Impl

    @Builder.Default
    private Boolean generateController = true;

    @Builder.Default
    private Boolean generateMapper = true; // MapStruct

    @Builder.Default
    private Boolean generateTests = true; // Unit tests

    @Builder.Default
    private Boolean generateIntegrationTests = false;

    @Builder.Default
    private Boolean generateLiquibase = true; // Script SQL

    @Builder.Default
    private Boolean generateFlyway = false;

    @Builder.Default
    private Boolean generateSwagger = true; // Annotations OpenAPI

    @Builder.Default
    private Boolean generatePostmanCollection = false;

    @Builder.Default
    private Boolean useLombok = true;

    @Builder.Default
    private Boolean useValidation = true; // Bean Validation

    @Builder.Default
    private Boolean extendBaseClasses = true; // Hériter de BaseEntity, BaseService, etc.

    @Builder.Default
    private Boolean generateAuditFields = true; // createdAt, updatedAt, etc.

    @Builder.Default
    private Boolean generateSoftDelete = true; // isDeleted, deletedAt

    @Builder.Default
    private Boolean multiTenancy = true; // Champ tenantId

    @Builder.Default
    private Boolean generateKafkaEvents = false; // Publish events sur Kafka

    @Builder.Default
    private Boolean generateCache = false; // Redis cache

    @Builder.Default
    private Boolean generateElasticsearch = false; // Index ES

    @Builder.Default
    private String codeStyle = "SPRING_BOOT"; // SPRING_BOOT, CLEAN_ARCHITECTURE

    @Builder.Default
    private String testFramework = "JUNIT5"; // JUNIT5, TESTNG

    @Builder.Default
    private String databaseType = "POSTGRESQL"; // POSTGRESQL, MYSQL, H2

    @Builder.Default
    private String packagePrefix = "net.isicod.erp"; // Base package
}
