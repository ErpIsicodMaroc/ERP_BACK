package ma.erp.toolkit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.dto.response.GeneratedCodeResponse;
import ma.erp.toolkit.model.GeneratedFile;
import ma.erp.toolkit.model.GenerationOptions;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Service principal de génération de code.
 * Orchestre tous les générateurs spécifiques.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CodeGeneratorService {

    private final EntityGeneratorService entityGenerator;
    private final DtoGeneratorService dtoGenerator;
    private final RepositoryGeneratorService repositoryGenerator;
    private final ServiceGeneratorService serviceGenerator;
    private final ControllerGeneratorService controllerGenerator;
    private final MapperGeneratorService mapperGenerator;
    private final TestGeneratorService testGenerator;
    private final LiquibaseGeneratorService liquibaseGenerator;

    /**
     * Génère tous les composants pour une entité.
     * 
     * @param request Requête de génération
     * @return Réponse avec tous les fichiers générés
     */
    public GeneratedCodeResponse generateEntity(GenerateEntityRequest request) {
        long startTime = System.currentTimeMillis();
        
        log.info("🚀 Starting code generation for entity: {} in service: {}", 
                request.getEntityName(), request.getServiceName());

        String packageName = request.getPackageName();
        GenerationOptions options = request.getOptions();
        List<GeneratedFile> files = new ArrayList<>();

        try {
            // 1. Générer l'entité JPA
            if (Boolean.TRUE.equals(options.getGenerateEntity())) {
                log.debug("Generating Entity...");
                GeneratedFile entityFile = entityGenerator.generate(request, packageName);
                files.add(entityFile);
            }

            // 2. Générer les DTOs (Response, Create, Update)
            if (Boolean.TRUE.equals(options.getGenerateDTOs())) {
                log.debug("Generating DTOs...");
                files.addAll(dtoGenerator.generateAll(request, packageName));
            }

            // 3. Générer le Repository
            if (Boolean.TRUE.equals(options.getGenerateRepository())) {
                log.debug("Generating Repository...");
                GeneratedFile repoFile = repositoryGenerator.generate(request, packageName);
                files.add(repoFile);
            }

            // 4. Générer le Service (Interface + Impl)
            if (Boolean.TRUE.equals(options.getGenerateService())) {
                log.debug("Generating Service...");
                files.addAll(serviceGenerator.generateAll(request, packageName));
            }

            // 5. Générer le Controller REST
            if (Boolean.TRUE.equals(options.getGenerateController())) {
                log.debug("Generating Controller...");
                GeneratedFile controllerFile = controllerGenerator.generate(request, packageName);
                files.add(controllerFile);
            }

            // 6. Générer le Mapper MapStruct
            if (Boolean.TRUE.equals(options.getGenerateMapper())) {
                log.debug("Generating Mapper...");
                GeneratedFile mapperFile = mapperGenerator.generate(request, packageName);
                files.add(mapperFile);
            }

            // 7. Générer les Tests
            if (Boolean.TRUE.equals(options.getGenerateTests())) {
                log.debug("Generating Tests...");
                files.addAll(testGenerator.generateAll(request, packageName));
            }

            // 8. Générer le script Liquibase
            if (Boolean.TRUE.equals(options.getGenerateLiquibase())) {
                log.debug("Generating Liquibase script...");
                GeneratedFile liquibaseFile = liquibaseGenerator.generate(request);
                files.add(liquibaseFile);
            }

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            log.info("✅ Code generation completed successfully in {}ms. Generated {} files.",
                    duration, files.size());

            return buildResponse(request, files, duration);

        } catch (Exception e) {
            log.error("❌ Error during code generation: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate code: " + e.getMessage(), e);
        }
    }

    /**
     * Construit la réponse finale avec statistiques et instructions.
     */
    private GeneratedCodeResponse buildResponse(
            GenerateEntityRequest request, 
            List<GeneratedFile> files, 
            long durationMs) {

        // Calculer les statistiques
        Map<String, Integer> filesByType = new HashMap<>();
        int totalLines = 0;
        long totalSize = 0;

        for (GeneratedFile file : files) {
            String type = file.getFileType();
            filesByType.put(type, filesByType.getOrDefault(type, 0) + 1);
            totalLines += file.getLinesOfCode();
            totalSize += file.getSizeInBytes();
        }

        GeneratedCodeResponse.GenerationStatistics stats = GeneratedCodeResponse.GenerationStatistics.builder()
                .totalFiles(files.size())
                .totalLinesOfCode(totalLines)
                .generationTimeMs(durationMs)
                .filesByType(filesByType)
                .estimatedSizeKb(totalSize / 1024)
                .build();

        // Générer les instructions
        Map<String, String> instructions = generateInstructions(request);

        // Générer les prochaines étapes
        List<String> nextSteps = generateNextSteps(request);

        return GeneratedCodeResponse.builder()
                .requestId(UUID.randomUUID().toString())
                .generatedAt(LocalDateTime.now())
                .entityName(request.getEntityName())
                .serviceName(request.getServiceName())
                .packageName(request.getPackageName())
                .files(files)
                .instructions(instructions)
                .nextSteps(nextSteps)
                .statistics(stats)
                .build();
    }

    /**
     * Génère les instructions étape par étape.
     */
    private Map<String, String> generateInstructions(GenerateEntityRequest request) {
        Map<String, String> instructions = new LinkedHashMap<>();
        
        instructions.put("step1", String.format(
            "📁 Copiez tous les fichiers générés dans le projet '%s'", 
            request.getServiceName()
        ));
        
        instructions.put("step2", 
            "📦 Vérifiez que les dépendances requises sont présentes dans le pom.xml (MapStruct, Lombok, Liquibase)"
        );
        
        instructions.put("step3", 
            "🔧 Exécutez 'mvn clean install' pour compiler le projet"
        );
        
        instructions.put("step4", 
            "🗃️ Appliquez le script Liquibase en démarrant le service (ou via mvn liquibase:update)"
        );
        
        instructions.put("step5", 
            "🚀 Lancez le service et testez les endpoints avec Swagger UI"
        );
        
        instructions.put("step6", 
            "🧪 Exécutez les tests avec 'mvn test'"
        );
        
        return instructions;
    }

    /**
     * Génère les prochaines étapes recommandées.
     */
    private List<String> generateNextSteps(GenerateEntityRequest request) {
        List<String> steps = new ArrayList<>();
        
        steps.add("✅ Fichiers générés avec succès pour " + request.getEntityName());
        steps.add("📋 Revoyez le code généré et adaptez selon vos besoins métier");
        steps.add("🔧 Ajoutez la logique métier spécifique dans le ServiceImpl");
        steps.add("🧪 Complétez les tests unitaires avec des cas supplémentaires");
        steps.add("📚 Documentez les endpoints avec des exemples dans @Operation");
        steps.add("🔐 Ajoutez les contrôles d'accès avec @PreAuthorize si nécessaire");
        steps.add("🚀 Committez le code et créez une Pull Request");
        
        return steps;
    }
}
