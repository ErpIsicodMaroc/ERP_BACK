package ma.erp.toolkit.service;

import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.dto.response.GeneratedCodeResponse;
import ma.erp.toolkit.model.FieldDefinition;
import ma.erp.toolkit.model.GeneratedFile;
import ma.erp.toolkit.model.GenerationOptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour le CodeGeneratorService.
 * Vérifie la génération complète d'une entité avec tous ses composants.
 */
@SpringBootTest
class CodeGeneratorServiceTest {

    @Autowired
    private CodeGeneratorService codeGeneratorService;

    @Test
    @DisplayName("Doit générer tous les fichiers pour une entité complète")
    void shouldGenerateAllFilesForEntity() {
        // Given
        GenerateEntityRequest request = GenerateEntityRequest.builder()
                .serviceName("comptabilite-service")
                .entityName("Facture")
                .description("Entité représentant une facture comptable")
                .fields(List.of(
                        FieldDefinition.builder()
                                .name("numero")
                                .type("String")
                                .description("Numéro de facture")
                                .required(true)
                                .unique(true)
                                .maxLength(20)
                                .build(),
                        FieldDefinition.builder()
                                .name("dateEmission")
                                .type("LocalDate")
                                .description("Date d'émission")
                                .required(true)
                                .build(),
                        FieldDefinition.builder()
                                .name("montantHT")
                                .type("BigDecimal")
                                .description("Montant hors taxes")
                                .required(true)
                                .build(),
                        FieldDefinition.builder()
                                .name("montantTTC")
                                .type("BigDecimal")
                                .description("Montant TTC")
                                .required(true)
                                .build(),
                        FieldDefinition.builder()
                                .name("clientId")
                                .type("UUID")
                                .description("ID du client")
                                .required(true)
                                .build(),
                        FieldDefinition.builder()
                                .name("status")
                                .type("String")
                                .description("Statut de la facture")
                                .maxLength(20)
                                .build()
                ))
                .options(GenerationOptions.builder()
                        .generateEntity(true)
                        .generateDTOs(true)
                        .generateRepository(true)
                        .generateService(true)
                        .generateController(true)
                        .generateMapper(true)
                        .generateTests(true)
                        .generateLiquibase(true)
                        .extendBaseClasses(true)
                        .build())
                .build();

        // When
        GeneratedCodeResponse response = codeGeneratorService.generateEntity(request);

        // Then
        assertNotNull(response);
        assertNotNull(response.getRequestId());
        assertEquals("Facture", response.getEntityName());
        assertEquals("comptabilite-service", response.getServiceName());
        assertFalse(response.getFiles().isEmpty());

        // Vérifier les statistiques
        assertNotNull(response.getStatistics());
        assertTrue(response.getStatistics().getTotalFiles() >= 8);
        assertTrue(response.getStatistics().getTotalLinesOfCode() > 0);
        assertTrue(response.getStatistics().getGenerationTimeMs() >= 0);

        // Vérifier les types de fichiers générés
        List<String> fileTypes = response.getFiles().stream()
                .map(GeneratedFile::getFileType)
                .toList();
        assertTrue(fileTypes.contains("ENTITY"), "Entity file should be generated");
        assertTrue(fileTypes.contains("REPOSITORY"), "Repository file should be generated");

        // Vérifier les instructions
        assertNotNull(response.getInstructions());
        assertFalse(response.getInstructions().isEmpty());

        // Vérifier les prochaines étapes
        assertNotNull(response.getNextSteps());
        assertFalse(response.getNextSteps().isEmpty());
    }

    @Test
    @DisplayName("Doit générer uniquement l'entité quand les options sont désactivées")
    void shouldGenerateOnlyEntityWhenOptionsDisabled() {
        // Given
        GenerateEntityRequest request = GenerateEntityRequest.builder()
                .serviceName("test-service")
                .entityName("Simple")
                .fields(List.of(
                        FieldDefinition.builder()
                                .name("nom")
                                .type("String")
                                .required(true)
                                .maxLength(100)
                                .build()
                ))
                .options(GenerationOptions.builder()
                        .generateEntity(true)
                        .generateDTOs(false)
                        .generateRepository(false)
                        .generateService(false)
                        .generateController(false)
                        .generateMapper(false)
                        .generateTests(false)
                        .generateLiquibase(false)
                        .build())
                .build();

        // When
        GeneratedCodeResponse response = codeGeneratorService.generateEntity(request);

        // Then
        assertEquals(1, response.getFiles().size());
        assertEquals("ENTITY", response.getFiles().get(0).getFileType());
        assertTrue(response.getFiles().get(0).getContent().contains("class Simple"));
    }

    @Test
    @DisplayName("Doit gérer correctement le package par défaut")
    void shouldHandleDefaultPackage() {
        // Given
        GenerateEntityRequest request = GenerateEntityRequest.builder()
                .serviceName("comptabilite-service")
                .entityName("Client")
                .fields(List.of(
                        FieldDefinition.builder()
                                .name("nom")
                                .type("String")
                                .required(true)
                                .build()
                ))
                .options(GenerationOptions.builder()
                        .generateEntity(true)
                        .generateDTOs(false)
                        .generateRepository(false)
                        .generateService(false)
                        .generateController(false)
                        .generateMapper(false)
                        .generateTests(false)
                        .generateLiquibase(false)
                        .build())
                .build();

        // When
        GeneratedCodeResponse response = codeGeneratorService.generateEntity(request);

        // Then
        assertNotNull(response.getPackageName());
        // Default package should use net.isicod.erp prefix
        assertTrue(response.getPackageName().startsWith("net.isicod.erp."));
        assertTrue(response.getPackageName().contains("comptabilite"));
    }

    @Test
    @DisplayName("Doit générer du code avec tous les types de champs supportés")
    void shouldSupportAllFieldTypes() {
        // Given
        GenerateEntityRequest request = GenerateEntityRequest.builder()
                .serviceName("test-service")
                .entityName("AllTypes")
                .fields(List.of(
                        FieldDefinition.builder().name("nomField").type("String").build(),
                        FieldDefinition.builder().name("ageField").type("Integer").build(),
                        FieldDefinition.builder().name("idField").type("Long").build(),
                        FieldDefinition.builder().name("prixField").type("BigDecimal").build(),
                        FieldDefinition.builder().name("dateField").type("LocalDate").build(),
                        FieldDefinition.builder().name("dateTimeField").type("LocalDateTime").build(),
                        FieldDefinition.builder().name("activeField").type("Boolean").build(),
                        FieldDefinition.builder().name("refField").type("UUID").build()
                ))
                .options(GenerationOptions.builder()
                        .generateEntity(true)
                        .generateDTOs(false)
                        .generateRepository(false)
                        .generateService(false)
                        .generateController(false)
                        .generateMapper(false)
                        .generateTests(false)
                        .generateLiquibase(false)
                        .extendBaseClasses(false)
                        .build())
                .build();

        // When
        GeneratedCodeResponse response = codeGeneratorService.generateEntity(request);

        // Then
        assertEquals(1, response.getFiles().size());
        String entityCode = response.getFiles().get(0).getContent();
        assertTrue(entityCode.contains("String nomField"));
        assertTrue(entityCode.contains("Integer ageField"));
        assertTrue(entityCode.contains("BigDecimal prixField"));
        assertTrue(entityCode.contains("LocalDate dateField"));
        assertTrue(entityCode.contains("Boolean activeField"));
        assertTrue(entityCode.contains("UUID refField"));
    }

    @Test
    @DisplayName("Doit inclure les annotations de validation")
    void shouldIncludeValidationAnnotations() {
        // Given
        GenerateEntityRequest request = GenerateEntityRequest.builder()
                .serviceName("test-service")
                .entityName("Validated")
                .fields(List.of(
                        FieldDefinition.builder()
                                .name("email")
                                .type("String")
                                .required(true)
                                .unique(true)
                                .build()
                ))
                .options(GenerationOptions.builder()
                        .generateEntity(true)
                        .generateDTOs(false)
                        .generateRepository(false)
                        .generateService(false)
                        .generateController(false)
                        .generateMapper(false)
                        .generateTests(false)
                        .generateLiquibase(false)
                        .extendBaseClasses(false)
                        .build())
                .build();

        // When
        GeneratedCodeResponse response = codeGeneratorService.generateEntity(request);

        // Then
        String code = response.getFiles().get(0).getContent();
        assertTrue(code.contains("@NotNull"));
        assertTrue(code.contains("@Column"));
    }

    @Test
    @DisplayName("Doit respecter un package personnalisé")
    void shouldRespectCustomPackage() {
        // Given
        GenerateEntityRequest request = GenerateEntityRequest.builder()
                .serviceName("custom-service")
                .entityName("Custom")
                .packageName("net.isicod.erp.custom")
                .fields(List.of(
                        FieldDefinition.builder()
                                .name("data")
                                .type("String")
                                .build()
                ))
                .options(GenerationOptions.builder()
                        .generateEntity(true)
                        .generateDTOs(false)
                        .generateRepository(false)
                        .generateService(false)
                        .generateController(false)
                        .generateMapper(false)
                        .generateTests(false)
                        .generateLiquibase(false)
                        .extendBaseClasses(false)
                        .build())
                .build();

        // When
        GeneratedCodeResponse response = codeGeneratorService.generateEntity(request);

        // Then
        String code = response.getFiles().get(0).getContent();
        assertTrue(code.contains("package net.isicod.erp.custom.entity"));
        assertEquals("net.isicod.erp.custom", response.getPackageName());
    }
}