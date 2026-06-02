package ma.erp.toolkit.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.dto.ApiResponse;
import ma.erp.toolkit.dto.request.GenerateTestDataRequest;
import ma.erp.toolkit.dto.response.TestDataResponse;
import ma.erp.toolkit.service.TestDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller pour la génération de données de test.
 * Permet de créer des jeux de données réalistes pour le développement.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/toolkit/test-data")
@RequiredArgsConstructor
@Tag(name = "Test Data Generator", description = "Génération de données de test réalistes")
public class TestDataGeneratorController {

    private final TestDataService testDataService;

    /**
     * Génère des données de test pour une entité.
     */
    @PostMapping("/generate")
    @Operation(
            summary = "Générer des données de test",
            description = "Génère des enregistrements de test avec des valeurs réalistes (noms marocains, villes, etc.)"
    )
    public ResponseEntity<ApiResponse<TestDataResponse>> generateTestData(
            @Valid @RequestBody GenerateTestDataRequest request) {
        
        log.info("Test data generation requested for entity: {} ({} records)",
                request.getEntityName(), request.getCount());

        try {
            TestDataResponse response = testDataService.generateTestData(request);
            return ResponseEntity.ok(
                    ApiResponse.success(
                            String.format("%d enregistrements générés pour %s", 
                                    response.getRecordCount(), request.getEntityName()),
                            response
                    )
            );
        } catch (Exception e) {
            log.error("Error generating test data: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Échec de la génération: " + e.getMessage()));
        }
    }
}
