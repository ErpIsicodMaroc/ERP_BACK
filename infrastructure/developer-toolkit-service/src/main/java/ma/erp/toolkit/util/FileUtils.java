package ma.erp.toolkit.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Utilitaires pour manipuler les fichiers.
 * Lecture, écriture, création de ZIP.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Component
public class FileUtils {

    /**
     * Écrit du contenu dans un fichier.
     */
    public void writeFile(String filePath, String content) throws IOException {
        Path path = Paths.get(filePath);
        
        // Créer les répertoires parents si nécessaire
        Files.createDirectories(path.getParent());
        
        Files.writeString(path, content, StandardCharsets.UTF_8);
        log.debug("File written: {}", filePath);
    }

    /**
     * Lit le contenu d'un fichier.
     */
    public String readFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    /**
     * Vérifie si un fichier existe.
     */
    public boolean fileExists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }

    /**
     * Crée un répertoire et tous ses parents.
     */
    public void createDirectory(String directoryPath) throws IOException {
        Path path = Paths.get(directoryPath);
        Files.createDirectories(path);
        log.debug("Directory created: {}", directoryPath);
    }

    /**
     * Supprime un fichier.
     */
    public void deleteFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        Files.deleteIfExists(path);
        log.debug("File deleted: {}", filePath);
    }

    /**
     * Crée un fichier ZIP contenant plusieurs fichiers.
     * 
     * @param files Map<filePath, content>
     * @param zipPath Chemin du ZIP à créer
     */
    public void createZip(java.util.Map<String, String> files, String zipPath) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(zipPath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            
            for (java.util.Map.Entry<String, String> entry : files.entrySet()) {
                String filePath = entry.getKey();
                String content = entry.getValue();
                
                ZipEntry zipEntry = new ZipEntry(filePath);
                zos.putNextEntry(zipEntry);
                
                byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
                zos.write(bytes, 0, bytes.length);
                zos.closeEntry();
            }
            
            log.info("ZIP created: {} with {} files", zipPath, files.size());
        }
    }

    /**
     * Convertit un chemin de package en chemin de répertoire.
     * Ex: "ma.erp.compta" → "ma/erp/compta"
     */
    public String packageToPath(String packageName) {
        if (packageName == null || packageName.isEmpty()) {
            return "";
        }
        
        return packageName.replace('.', '/');
    }

    /**
     * Construit le chemin complet d'un fichier Java.
     * Ex: "src/main/java", "ma.erp.compta.entity", "Facture.java" 
     *     → "src/main/java/ma/erp/compta/entity/Facture.java"
     */
    public String buildFilePath(String baseDir, String packageName, String fileName) {
        String packagePath = packageToPath(packageName);
        return Paths.get(baseDir, packagePath, fileName).toString();
    }

    /**
     * Extrait l'extension d'un fichier.
     * Ex: "Facture.java" → "java"
     */
    public String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        
        int lastDot = fileName.lastIndexOf('.');
        return fileName.substring(lastDot + 1);
    }

    /**
     * Extrait le nom de fichier sans extension.
     * Ex: "Facture.java" → "Facture"
     */
    public String getFileNameWithoutExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return fileName;
        }
        
        int lastDot = fileName.lastIndexOf('.');
        return fileName.substring(0, lastDot);
    }

    /**
     * Lit un fichier depuis le classpath (resources).
     */
    public String readResourceFile(String resourcePath) throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new FileNotFoundException("Resource not found: " + resourcePath);
            }
            
            return IOUtils.toString(is, StandardCharsets.UTF_8);
        }
    }

    /**
     * Liste tous les fichiers d'un répertoire (récursif).
     */
    public java.util.List<Path> listFiles(String directoryPath) throws IOException {
        Path dir = Paths.get(directoryPath);
        
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            return java.util.Collections.emptyList();
        }
        
        return Files.walk(dir)
                .filter(Files::isRegularFile)
                .toList();
    }

    /**
     * Copie un fichier.
     */
    public void copyFile(String sourcePath, String destinationPath) throws IOException {
        Path source = Paths.get(sourcePath);
        Path destination = Paths.get(destinationPath);
        
        Files.createDirectories(destination.getParent());
        Files.copy(source, destination);
        
        log.debug("File copied: {} → {}", sourcePath, destinationPath);
    }
}
