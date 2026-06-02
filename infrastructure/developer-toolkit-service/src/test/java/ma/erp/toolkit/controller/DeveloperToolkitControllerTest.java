package ma.erp.toolkit.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.model.FieldDefinition;
import ma.erp.toolkit.model.GenerationOptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour les controllers REST du Developer Toolkit.
 */
@SpringBootTest
@AutoConfigureMockMvc
class DeveloperToolkitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /generate/entity - Doit générer une entité et retourner 200")
    void shouldGenerateEntitySuccessfully() throws Exception {
        GenerateEntityRequest request = GenerateEntityRequest.builder()
                .serviceName("comptabilite-service")
                .entityName("Produit")
                .description("Entité produit")
                .fields(List.of(
                        FieldDefinition.builder()
                                .name("nom")
                                .type("String")
                                .required(true)
                                .maxLength(100)
                                .build(),
                        FieldDefinition.builder()
                                .name("prix")
                                .type("BigDecimal")
                                .required(true)
                                .build()
                ))
                .options(GenerationOptions.builder()
                        .generateEntity(true)
                        .generateDTOs(true)
                        .generateRepository(true)
                        .generateService(true)
                        .generateController(true)
                        .generateMapper(true)
                        .generateTests(false)
                        .generateLiquibase(true)
                        .build())
                .build();

        mockMvc.perform(post("/api/v1/toolkit/generate/entity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.entityName").value("Produit"))
                .andExpect(jsonPath("$.data.serviceName").value("comptabilite-service"))
                .andExpect(jsonPath("$.data.files").isArray())
                .andExpect(jsonPath("$.data.statistics.totalFiles").isNumber());
    }

    @Test
    @DisplayName("POST /generate/entity - Doit retourner 400 si le nom est vide")
    void shouldReturn400WhenEntityNameMissing() throws Exception {
        GenerateEntityRequest request = GenerateEntityRequest.builder()
                .serviceName("test-service")
                // entityName manquant
                .fields(List.of(
                        FieldDefinition.builder()
                                .name("nom")
                                .type("String")
                                .build()
                ))
                .build();

        mockMvc.perform(post("/api/v1/toolkit/generate/entity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /health - Doit retourner le statut du service")
    void shouldReturnHealthStatus() throws Exception {
        mockMvc.perform(get("/api/v1/toolkit/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("GET /capabilities - Doit retourner les capacités du toolkit")
    void shouldReturnCapabilities() throws Exception {
        mockMvc.perform(get("/api/v1/toolkit/capabilities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.version").value("1.0.0"))
                .andExpect(jsonPath("$.data.features").isArray());
    }

    @Test
    @DisplayName("GET /diagnostic - Doit retourner le diagnostic système")
    void shouldReturnDiagnostic() throws Exception {
        mockMvc.perform(get("/api/v1/toolkit/diagnostic"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("HEALTHY"))
                .andExpect(jsonPath("$.data.systemInfo").isMap())
                .andExpect(jsonPath("$.data.availableServices").isArray());
    }
}
