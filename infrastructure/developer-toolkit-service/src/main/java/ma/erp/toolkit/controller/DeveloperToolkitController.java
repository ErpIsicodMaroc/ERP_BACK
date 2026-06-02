package ma.erp.toolkit.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.dto.ApiResponse;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.dto.response.DeploymentResponse;
import ma.erp.toolkit.dto.response.GeneratedCodeResponse;
import ma.erp.toolkit.service.CodeGeneratorService;
import ma.erp.toolkit.service.FileDeploymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST pour le Developer Toolkit.
 * Expose les endpoints de génération automatique de code.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/toolkit")
@RequiredArgsConstructor
@Tag(name = "Developer Toolkit", description = "Outils de génération automatique de code pour développeurs")
public class DeveloperToolkitController {

    private final CodeGeneratorService codeGeneratorService;
    private final FileDeploymentService fileDeploymentService;

    /**
     * Génère tous les composants pour une entité.
     */
    @PostMapping("/generate/entity")
    @Operation(
            summary = "Générer une entité complète",
            description = "Génère automatiquement l'entité JPA, les DTOs, repository, service, controller, mapper et tests"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Code généré avec succès"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Requête invalide"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Erreur lors de la génération")
    })
    public ResponseEntity<ApiResponse<GeneratedCodeResponse>> generateEntity(
            @Valid @RequestBody GenerateEntityRequest request) {
        
        log.info("🎯 Requête de génération reçue pour l'entité: {} dans le service: {}", 
                request.getEntityName(), request.getServiceName());

        try {
            GeneratedCodeResponse response = codeGeneratorService.generateEntity(request);
            
            log.info("✅ Génération réussie: {} fichiers créés en {}ms", 
                    response.getStatistics().getTotalFiles(), 
                    response.getStatistics().getGenerationTimeMs());

            return ResponseEntity.ok(
                    ApiResponse.success("Code généré avec succès", response)
            );

        } catch (Exception e) {
            log.error("❌ Erreur lors de la génération: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Échec de la génération: " + e.getMessage(), "GENERATION_ERROR"));
        }
    }

    /**
     * Génère ET déploie les fichiers directement dans le répertoire du service cible.
     * Les fichiers sont écrits sur le disque dans l'arborescence du projet.
     */
    @PostMapping("/generate/entity/deploy")
    @Operation(
            summary = "Générer et déployer une entité",
            description = "Génère le code ET écrit les fichiers directement dans le répertoire du service cible (ex: services/vente-service/src/...)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Code généré et déployé avec succès"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Requête invalide"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Erreur lors de la génération ou du déploiement")
    })
    public ResponseEntity<ApiResponse<DeploymentResponse>> generateAndDeploy(
            @Valid @RequestBody GenerateEntityRequest request,
            @Parameter(description = "Écraser les fichiers existants") 
            @RequestParam(defaultValue = "false") boolean overwrite) {

        log.info("🚀 Requête de génération + déploiement pour l'entité: {} dans le service: {}",
                request.getEntityName(), request.getServiceName());

        try {
            // Étape 1 : Générer le code
            GeneratedCodeResponse generatedCode = codeGeneratorService.generateEntity(request);

            // Étape 2 : Déployer les fichiers sur le disque
            DeploymentResponse deploymentResult = fileDeploymentService.deployFiles(generatedCode, overwrite);

            log.info("✅ Déploiement terminé: {} fichiers créés dans {}",
                    deploymentResult.getCreatedFiles(), deploymentResult.getServiceRootPath());

            String message = deploymentResult.getSuccess()
                    ? "Code généré et déployé avec succès dans " + deploymentResult.getServiceRootPath()
                    : "Déploiement partiel - certains fichiers ont échoué";

            return ResponseEntity.ok(
                    ApiResponse.success(message, deploymentResult)
            );

        } catch (Exception e) {
            log.error("❌ Erreur lors de la génération/déploiement: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Échec: " + e.getMessage(), "DEPLOY_ERROR"));
        }
    }

    /**
     * Endpoint de health check.
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Vérifie que le service est opérationnel")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        log.debug("Health check du Developer Toolkit Service");
        return ResponseEntity.ok(
                ApiResponse.success("Developer Toolkit Service is running! 🚀")
        );
    }

    /**
     * Informations sur les capacités du toolkit.
     */
    @GetMapping("/capabilities")
    @Operation(
            summary = "Capacités du toolkit",
            description = "Liste toutes les fonctionnalités disponibles du Developer Toolkit"
    )
    public ResponseEntity<ApiResponse<ToolkitCapabilities>> getCapabilities() {
        ToolkitCapabilities capabilities = ToolkitCapabilities.builder()
                .version("1.0.0")
                .features(java.util.Arrays.asList(
                        "Génération d'entités JPA",
                        "Génération de DTOs (Create, Update, Response)",
                        "Génération de repositories Spring Data",
                        "Génération de services métier",
                        "Génération de controllers REST",
                        "Génération de mappers MapStruct",
                        "Génération de scripts Liquibase",
                        "Support des annotations de validation",
                        "Support Swagger/OpenAPI",
                        "Intégration ERP Commons Library"
                ))
                .supportedTypes(java.util.Arrays.asList(
                        "String", "Integer", "Long", "BigDecimal", 
                        "LocalDate", "LocalDateTime", "Boolean", "UUID"
                ))
                .examples(java.util.Map.of(
                        "simpleEntity", "Entité avec champs basiques",
                        "complexEntity", "Entité avec relations et validations",
                        "fullStack", "Génération complète avec tests"
                ))
                .build();

        return ResponseEntity.ok(ApiResponse.success(capabilities));
    }

    /**
     * Informations sur les capacités du toolkit.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ToolkitCapabilities {
        private String version;
        private java.util.List<String> features;
        private java.util.List<String> supportedTypes;
        private java.util.Map<String, String> examples;
    }
}
