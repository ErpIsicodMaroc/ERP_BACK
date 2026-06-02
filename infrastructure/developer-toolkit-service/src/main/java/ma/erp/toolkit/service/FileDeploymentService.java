package ma.erp.toolkit.service;

import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.response.DeploymentResponse;
import ma.erp.toolkit.dto.response.GeneratedCodeResponse;
import ma.erp.toolkit.model.GeneratedFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service de déploiement des fichiers générés.
 * Écrit les fichiers directement dans le répertoire du service cible.
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class FileDeploymentService {

    @Value("${toolkit.workspace.root-path:}")
    private String workspaceRootPath;

    @Value("${toolkit.workspace.services-dir:services}")
    private String servicesDir;

    /**
     * Déploie les fichiers générés dans le répertoire du service cible.
     *
     * @param response     La réponse de génération contenant les fichiers
     * @param overwrite    Si true, écrase les fichiers existants
     * @return Le résultat du déploiement
     */
    public DeploymentResponse deployFiles(GeneratedCodeResponse response, boolean overwrite) {
        String serviceName = response.getServiceName();
        log.info("📦 Début du déploiement de {} fichiers vers '{}'", 
                response.getFiles().size(), serviceName);

        Path serviceRoot = resolveServicePath(serviceName);
        
        List<DeploymentResponse.DeployedFile> deployedFiles = new ArrayList<>();
        List<DeploymentResponse.DeployedFile> skippedFiles = new ArrayList<>();
        List<DeploymentResponse.DeployedFile> failedFiles = new ArrayList<>();

        for (GeneratedFile file : response.getFiles()) {
            DeploymentResponse.DeployedFile result = deployFile(file, serviceRoot, overwrite);
            
            switch (result.getStatus()) {
                case "CREATED", "OVERWRITTEN" -> deployedFiles.add(result);
                case "SKIPPED" -> skippedFiles.add(result);
                case "FAILED" -> failedFiles.add(result);
            }
        }

        boolean success = failedFiles.isEmpty();
        String message = buildSummaryMessage(deployedFiles.size(), skippedFiles.size(), failedFiles.size());

        log.info("📦 Déploiement terminé: {} créés, {} ignorés, {} échoués",
                deployedFiles.size(), skippedFiles.size(), failedFiles.size());

        return DeploymentResponse.builder()
                .success(success)
                .message(message)
                .serviceName(serviceName)
                .serviceRootPath(serviceRoot.toString())
                .deployedAt(LocalDateTime.now())
                .entityName(response.getEntityName())
                .totalFiles(response.getFiles().size())
                .createdFiles(deployedFiles.size())
                .skippedFiles(skippedFiles.size())
                .failedFiles(failedFiles.size())
                .files(buildAllFileList(deployedFiles, skippedFiles, failedFiles))
                .build();
    }

    /**
     * Déploie un seul fichier dans le répertoire cible.
     */
    private DeploymentResponse.DeployedFile deployFile(GeneratedFile file, Path serviceRoot, boolean overwrite) {
        Path targetPath = serviceRoot.resolve(file.getFilePath());
        String absolutePath = targetPath.toAbsolutePath().toString();

        try {
            // Vérifier si le fichier existe déjà
            if (Files.exists(targetPath) && !overwrite) {
                log.warn("⏭️ Fichier déjà existant (overwrite=false): {}", file.getFilePath());
                return DeploymentResponse.DeployedFile.builder()
                        .fileName(file.getFileName())
                        .filePath(file.getFilePath())
                        .absolutePath(absolutePath)
                        .status("SKIPPED")
                        .reason("Le fichier existe déjà (utilisez overwrite=true pour écraser)")
                        .build();
            }

            // Créer les répertoires parents
            Files.createDirectories(targetPath.getParent());

            // Vérifier si le fichier existait avant l'écriture
            boolean existed = Files.exists(targetPath);

            // Écrire le fichier
            Files.writeString(targetPath, file.getContent(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            String status = existed ? "OVERWRITTEN" : "CREATED";

            log.info("✅ Fichier déployé: {}", file.getFilePath());

            return DeploymentResponse.DeployedFile.builder()
                    .fileName(file.getFileName())
                    .filePath(file.getFilePath())
                    .absolutePath(absolutePath)
                    .status(status)
                    .fileType(file.getFileType())
                    .linesOfCode(file.getLinesOfCode())
                    .sizeInBytes(file.getSizeInBytes())
                    .build();

        } catch (IOException e) {
            log.error("❌ Échec de l'écriture du fichier {}: {}", file.getFilePath(), e.getMessage());
            return DeploymentResponse.DeployedFile.builder()
                    .fileName(file.getFileName())
                    .filePath(file.getFilePath())
                    .absolutePath(absolutePath)
                    .status("FAILED")
                    .reason(e.getMessage())
                    .build();
        }
    }

    /**
     * Résout le chemin absolu du service cible.
     */
    private Path resolveServicePath(String serviceName) {
        if (workspaceRootPath == null || workspaceRootPath.isBlank()) {
            // Détection automatique : remonter depuis le JAR/working directory
            Path currentDir = Paths.get(System.getProperty("user.dir"));
            
            // Si on est dans infrastructure/developer-toolkit-service, remonter de 2 niveaux
            if (currentDir.endsWith("developer-toolkit-service")) {
                return currentDir.getParent().getParent().resolve(servicesDir).resolve(serviceName);
            }
            // Si on est dans infrastructure/, remonter de 1 niveau
            if (currentDir.endsWith("infrastructure")) {
                return currentDir.getParent().resolve(servicesDir).resolve(serviceName);
            }
            // Sinon, supposer qu'on est à la racine du workspace
            return currentDir.resolve(servicesDir).resolve(serviceName);
        }
        
        return Paths.get(workspaceRootPath).resolve(servicesDir).resolve(serviceName);
    }

    /**
     * Construit le message résumé du déploiement.
     */
    private String buildSummaryMessage(int created, int skipped, int failed) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Déploiement terminé: %d fichier(s) créé(s)", created));
        if (skipped > 0) {
            sb.append(String.format(", %d ignoré(s)", skipped));
        }
        if (failed > 0) {
            sb.append(String.format(", %d échoué(s)", failed));
        }
        return sb.toString();
    }

    /**
     * Fusionne toutes les listes de fichiers.
     */
    private List<DeploymentResponse.DeployedFile> buildAllFileList(
            List<DeploymentResponse.DeployedFile> deployed,
            List<DeploymentResponse.DeployedFile> skipped,
            List<DeploymentResponse.DeployedFile> failed) {
        
        List<DeploymentResponse.DeployedFile> all = new ArrayList<>();
        all.addAll(deployed);
        all.addAll(skipped);
        all.addAll(failed);
        return all;
    }
}
