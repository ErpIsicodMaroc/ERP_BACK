package ma.erp.toolkit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.exception.CodeGenerationException;
import ma.erp.toolkit.model.GeneratedFile;
import ma.erp.toolkit.util.CodeFormatter;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Générateur de tests unitaires JUnit 5.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TestGeneratorService {

    private final CodeFormatter codeFormatter;

    /**
     * Génère tous les tests (unitaires et intégration si demandé).
     */
    public List<GeneratedFile> generateAll(GenerateEntityRequest request, String packageName) {
        List<GeneratedFile> files = new ArrayList<>();
        
        try {
            files.add(generateServiceTest(request, packageName));
            
            if (Boolean.TRUE.equals(request.getOptions().getGenerateIntegrationTests())) {
                files.add(generateControllerIntegrationTest(request, packageName));
            }
            
            log.info("Generated {} test files for: {}", files.size(), request.getEntityName());
            return files;
            
        } catch (Exception e) {
            log.error("Failed to generate tests: {}", e.getMessage(), e);
            throw new CodeGenerationException(
                    "Failed to generate tests: " + e.getMessage(),
                    e,
                    request.getEntityName(),
                    request.getServiceName(),
                    "TEST"
            );
        }
    }

    /**
     * Génère un test unitaire pour le service.
     */
    private GeneratedFile generateServiceTest(GenerateEntityRequest request, String packageName) {
        String entityName = request.getEntityName();
        String className = entityName + "ServiceTest";
        
        StringBuilder content = new StringBuilder();
        content.append("package ").append(packageName).append(".service;\n\n");
        content.append("import org.junit.jupiter.api.Test;\n");
        content.append("import org.junit.jupiter.api.extension.ExtendWith;\n");
        content.append("import org.mockito.InjectMocks;\n");
        content.append("import org.mockito.Mock;\n");
        content.append("import org.mockito.junit.jupiter.MockitoExtension;\n");
        content.append("import ").append(packageName).append(".repository.").append(entityName).append("Repository;\n");
        content.append("import ").append(packageName).append(".mapper.").append(entityName).append("Mapper;\n\n");
        content.append("import static org.junit.jupiter.api.Assertions.*;\n");
        content.append("import static org.mockito.Mockito.*;\n\n");
        
        content.append("/**\n");
        content.append(" * Tests unitaires pour ").append(entityName).append("Service.\n");
        content.append(" * \n");
        content.append(" * @author ").append(request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit").append("\n");
        content.append(" * @version 1.0.0\n");
        content.append(" */\n");
        content.append("@ExtendWith(MockitoExtension.class)\n");
        content.append("class ").append(className).append(" {\n\n");
        
        content.append("    @Mock\n");
        content.append("    private ").append(entityName).append("Repository repository;\n\n");
        content.append("    @Mock\n");
        content.append("    private ").append(entityName).append("Mapper mapper;\n\n");
        content.append("    @InjectMocks\n");
        content.append("    private ").append(entityName).append("ServiceImpl service;\n\n");
        
        content.append("    @Test\n");
        content.append("    void testServiceCreation() {\n");
        content.append("        assertNotNull(service);\n");
        content.append("    }\n\n");
        
        content.append("    // TODO: Ajouter les tests pour CRUD et logique métier\n");
        content.append("}\n");
        
        String finalContent = codeFormatter.cleanCode(content.toString());
        
        return GeneratedFile.builder()
                .fileName(className + ".java")
                .filePath("src/test/java/" + packageName.replace('.', '/') + "/service/" + className + ".java")
                .content(finalContent)
                .fileType("TEST_UNIT")
                .language("java")
                .packageName(packageName + ".service")
                .className(className)
                .linesOfCode(codeFormatter.countLines(finalContent))
                .sizeInBytes(codeFormatter.calculateSize(finalContent))
                .checksum(codeFormatter.calculateChecksum(finalContent))
                .build();
    }

    /**
     * Génère un test d'intégration pour le controller.
     */
    private GeneratedFile generateControllerIntegrationTest(GenerateEntityRequest request, String packageName) {
        String entityName = request.getEntityName();
        String className = entityName + "ControllerIntegrationTest";
        
        StringBuilder content = new StringBuilder();
        content.append("package ").append(packageName).append(".controller;\n\n");
        content.append("import org.junit.jupiter.api.Test;\n");
        content.append("import org.springframework.beans.factory.annotation.Autowired;\n");
        content.append("import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;\n");
        content.append("import org.springframework.boot.test.context.SpringBootTest;\n");
        content.append("import org.springframework.test.web.servlet.MockMvc;\n\n");
        content.append("import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;\n");
        content.append("import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;\n\n");
        
        content.append("/**\n");
        content.append(" * Tests d'intégration pour ").append(entityName).append("Controller.\n");
        content.append(" * \n");
        content.append(" * @author ").append(request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit").append("\n");
        content.append(" * @version 1.0.0\n");
        content.append(" */\n");
        content.append("@SpringBootTest\n");
        content.append("@AutoConfigureMockMvc\n");
        content.append("class ").append(className).append(" {\n\n");
        
        content.append("    @Autowired\n");
        content.append("    private MockMvc mockMvc;\n\n");
        
        content.append("    @Test\n");
        content.append("    void testGetAll() throws Exception {\n");
        content.append("        mockMvc.perform(get(\"/api/v1/").append(entityName.toLowerCase()).append("\"))\n");
        content.append("                .andExpect(status().isOk());\n");
        content.append("    }\n\n");
        
        content.append("    // TODO: Ajouter les tests pour tous les endpoints\n");
        content.append("}\n");
        
        String finalContent = codeFormatter.cleanCode(content.toString());
        
        return GeneratedFile.builder()
                .fileName(className + ".java")
                .filePath("src/test/java/" + packageName.replace('.', '/') + "/controller/" + className + ".java")
                .content(finalContent)
                .fileType("TEST_INTEGRATION")
                .language("java")
                .packageName(packageName + ".controller")
                .className(className)
                .linesOfCode(codeFormatter.countLines(finalContent))
                .sizeInBytes(codeFormatter.calculateSize(finalContent))
                .checksum(codeFormatter.calculateChecksum(finalContent))
                .build();
    }
}
