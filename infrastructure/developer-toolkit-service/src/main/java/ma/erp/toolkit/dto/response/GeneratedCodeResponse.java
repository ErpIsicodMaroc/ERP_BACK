package ma.erp.toolkit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.erp.toolkit.model.GeneratedFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Réponse contenant le code généré.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeneratedCodeResponse {

    private String requestId; // UUID unique de la requête

    private LocalDateTime generatedAt;

    private String entityName;

    private String serviceName;

    private String packageName;

    private List<GeneratedFile> files; // Liste des fichiers générés

    private Map<String, String> instructions; // Instructions pas à pas

    private List<String> nextSteps; // Prochaines étapes pour le développeur

    private String zipDownloadUrl; // URL pour télécharger le ZIP (si zipFiles=true)

    private GenerationStatistics statistics; // Statistiques de génération

    /**
     * Statistiques de génération.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationStatistics {
        private Integer totalFiles;
        private Integer totalLinesOfCode;
        private Long generationTimeMs;
        private Map<String, Integer> filesByType; // ENTITY: 1, DTO: 3, etc.
        private Long estimatedSizeKb;
    }
}
