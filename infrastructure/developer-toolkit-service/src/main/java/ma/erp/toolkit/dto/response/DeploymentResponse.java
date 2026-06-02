package ma.erp.toolkit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Réponse de déploiement des fichiers générés.
 * Contient le détail de chaque fichier déployé.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeploymentResponse {

    private Boolean success;

    private String message;

    private String serviceName;

    private String serviceRootPath;

    private LocalDateTime deployedAt;

    private String entityName;

    private Integer totalFiles;

    private Integer createdFiles;

    private Integer skippedFiles;

    private Integer failedFiles;

    private List<DeployedFile> files;

    /**
     * Détail d'un fichier déployé.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeployedFile {

        private String fileName;

        private String filePath;

        private String absolutePath;

        private String status; // CREATED, OVERWRITTEN, SKIPPED, FAILED

        private String reason; // Raison du skip ou de l'échec

        private String fileType;

        private Integer linesOfCode;

        private Long sizeInBytes;
    }
}
