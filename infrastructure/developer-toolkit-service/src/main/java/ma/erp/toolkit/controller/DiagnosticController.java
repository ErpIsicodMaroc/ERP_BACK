package ma.erp.toolkit.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.dto.ApiResponse;
import ma.erp.toolkit.dto.response.DiagnosticResponse;
import ma.erp.toolkit.service.SystemDiagnosticService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller pour les diagnostics système.
 * Fournit des informations sur l'état du service.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/toolkit/diagnostic")
@RequiredArgsConstructor
@Tag(name = "Diagnostics", description = "Endpoints de diagnostic et monitoring du service")
public class DiagnosticController {

    private final SystemDiagnosticService diagnosticService;

    /**
     * Diagnostic complet du système.
     */
    @GetMapping
    @Operation(
            summary = "Diagnostic système complet",
            description = "Retourne les informations système, mémoire, services disponibles et état de santé"
    )
    public ResponseEntity<ApiResponse<DiagnosticResponse>> runDiagnostics() {
        log.info("Diagnostic request received");
        DiagnosticResponse response = diagnosticService.runDiagnostics();
        return ResponseEntity.ok(ApiResponse.success("Diagnostic completed", response));
    }

    /**
     * Health check simplifié.
     */
    @GetMapping("/health")
    @Operation(summary = "Health check simplifié")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Service is UP and running"));
    }
}
