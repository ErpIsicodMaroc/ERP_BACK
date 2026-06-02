package ma.erp.toolkit.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.dto.ApiResponse;
import ma.erp.toolkit.dto.request.ValidateCodeRequest;
import ma.erp.toolkit.dto.response.ValidationResponse;
import ma.erp.toolkit.service.CodeValidatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller pour la validation de code.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/toolkit/validate")
@RequiredArgsConstructor
@Tag(name = "Code Validator", description = "Validation de code selon les standards ERP")
public class CodeValidatorController {

    private final CodeValidatorService codeValidatorService;

    /**
     * Valide du code selon les conventions ERP.
     */
    @PostMapping
    @Operation(
            summary = "Valider du code",
            description = "Analyse le code pour détecter les problèmes de convention, style et bonnes pratiques"
    )
    public ResponseEntity<ApiResponse<ValidationResponse>> validateCode(
            @Valid @RequestBody ValidateCodeRequest request) {
        
        log.info("Validation request for language: {}", request.getLanguage());

        ValidationResponse response = codeValidatorService.validate(request.getCode(), request.getLanguage());
        
        String message = response.getValid() 
                ? "Le code est valide" 
                : response.getIssueCount() + " problème(s) détecté(s)";

        return ResponseEntity.ok(ApiResponse.success(message, response));
    }
}
