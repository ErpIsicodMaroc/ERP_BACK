package ma.erp.commons.minio;

import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Service de stockage de fichiers avec MinIO.
 * Fournit des méthodes pour uploader, télécharger, lister et supprimer des fichiers.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final MinioClient minioClient;

    /**
     * Crée un bucket s'il n'existe pas.
     */
    public void createBucketIfNotExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder()
                    .bucket(bucketName)
                    .build()
            );

            if (!exists) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder()
                        .bucket(bucketName)
                        .build()
                );
                log.info("Bucket '{}' créé avec succès", bucketName);
            } else {
                log.debug("Bucket '{}' existe déjà", bucketName);
            }
        } catch (Exception ex) {
            log.error("Erreur lors de la création du bucket '{}': {}", 
                bucketName, ex.getMessage(), ex);
            throw new FileStorageException("Impossible de créer le bucket: " + bucketName, ex);
        }
    }

    /**
     * Upload un fichier depuis un MultipartFile.
     */
    public String uploadFile(String bucketName, String objectName, MultipartFile file) {
        try {
            createBucketIfNotExists(bucketName);

            InputStream inputStream = file.getInputStream();
            long size = file.getSize();
            String contentType = file.getContentType();

            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, size, -1)
                    .contentType(contentType)
                    .build()
            );

            log.info("Fichier '{}' uploadé dans le bucket '{}' (size: {} bytes)", 
                objectName, bucketName, size);
            
            return objectName;

        } catch (Exception ex) {
            log.error("Erreur lors de l'upload du fichier '{}' dans '{}': {}", 
                objectName, bucketName, ex.getMessage(), ex);
            throw new FileStorageException("Impossible d'uploader le fichier", ex);
        }
    }

    /**
     * Upload un fichier avec un nom généré automatiquement (UUID).
     */
    public String uploadFileWithGeneratedName(String bucketName, MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        String objectName = UUID.randomUUID().toString() + extension;
        return uploadFile(bucketName, objectName, file);
    }

    /**
     * Upload un fichier depuis un byte array.
     */
    public String uploadFile(String bucketName, String objectName, byte[] data, String contentType) {
        try {
            createBucketIfNotExists(bucketName);

            ByteArrayInputStream inputStream = new ByteArrayInputStream(data);

            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, data.length, -1)
                    .contentType(contentType)
                    .build()
            );

            log.info("Fichier '{}' uploadé dans le bucket '{}' (size: {} bytes)", 
                objectName, bucketName, data.length);
            
            return objectName;

        } catch (Exception ex) {
            log.error("Erreur lors de l'upload du fichier '{}' dans '{}': {}", 
                objectName, bucketName, ex.getMessage(), ex);
            throw new FileStorageException("Impossible d'uploader le fichier", ex);
        }
    }

    /**
     * Télécharge un fichier en tant que byte array.
     */
    public byte[] downloadFile(String bucketName, String objectName) {
        try {
            InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build()
            );

            byte[] data = stream.readAllBytes();
            stream.close();

            log.info("Fichier '{}' téléchargé depuis le bucket '{}' (size: {} bytes)", 
                objectName, bucketName, data.length);
            
            return data;

        } catch (Exception ex) {
            log.error("Erreur lors du téléchargement du fichier '{}' depuis '{}': {}", 
                objectName, bucketName, ex.getMessage(), ex);
            throw new FileStorageException("Impossible de télécharger le fichier", ex);
        }
    }

    /**
     * Obtient un InputStream pour un fichier.
     */
    public InputStream getFileStream(String bucketName, String objectName) {
        try {
            InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build()
            );

            log.debug("Stream ouvert pour le fichier '{}' du bucket '{}'", 
                objectName, bucketName);
            
            return stream;

        } catch (Exception ex) {
            log.error("Erreur lors de l'ouverture du stream pour '{}' depuis '{}': {}", 
                objectName, bucketName, ex.getMessage(), ex);
            throw new FileStorageException("Impossible d'obtenir le stream du fichier", ex);
        }
    }

    /**
     * Supprime un fichier.
     */
    public void deleteFile(String bucketName, String objectName) {
        try {
            minioClient.removeObject(
                RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build()
            );

            log.info("Fichier '{}' supprimé du bucket '{}'", objectName, bucketName);

        } catch (Exception ex) {
            log.error("Erreur lors de la suppression du fichier '{}' depuis '{}': {}", 
                objectName, bucketName, ex.getMessage(), ex);
            throw new FileStorageException("Impossible de supprimer le fichier", ex);
        }
    }

    /**
     * Vérifie si un fichier existe.
     */
    public boolean fileExists(String bucketName, String objectName) {
        try {
            minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build()
            );
            return true;
        } catch (ErrorResponseException ex) {
            if ("NoSuchKey".equals(ex.errorResponse().code())) {
                return false;
            }
            log.error("Erreur lors de la vérification de l'existence de '{}' dans '{}': {}", 
                objectName, bucketName, ex.getMessage());
            throw new FileStorageException("Impossible de vérifier l'existence du fichier", ex);
        } catch (Exception ex) {
            log.error("Erreur lors de la vérification de l'existence de '{}' dans '{}': {}", 
                objectName, bucketName, ex.getMessage(), ex);
            throw new FileStorageException("Impossible de vérifier l'existence du fichier", ex);
        }
    }

    /**
     * Liste tous les fichiers d'un bucket.
     */
    public List<String> listFiles(String bucketName) {
        return listFiles(bucketName, "");
    }

    /**
     * Liste les fichiers d'un bucket avec un préfixe.
     */
    public List<String> listFiles(String bucketName, String prefix) {
        List<String> files = new ArrayList<>();
        
        try {
            Iterable<Result<Item>> results = minioClient.listObjects(
                ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .prefix(prefix)
                    .recursive(true)
                    .build()
            );

            for (Result<Item> result : results) {
                Item item = result.get();
                files.add(item.objectName());
            }

            log.debug("Listage de {} fichiers dans le bucket '{}' avec le préfixe '{}'", 
                files.size(), bucketName, prefix);

        } catch (Exception ex) {
            log.error("Erreur lors du listage des fichiers dans '{}' avec le préfixe '{}': {}", 
                bucketName, prefix, ex.getMessage(), ex);
            throw new FileStorageException("Impossible de lister les fichiers", ex);
        }

        return files;
    }

    /**
     * Génère une URL pré-signée pour le téléchargement (valide pour une durée limitée).
     */
    public String getPresignedUrl(String bucketName, String objectName, int expiryMinutes) {
        try {
            String url = minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucketName)
                    .object(objectName)
                    .expiry(expiryMinutes, TimeUnit.MINUTES)
                    .build()
            );

            log.debug("URL pré-signée générée pour '{}' du bucket '{}' (expiration: {} minutes)", 
                objectName, bucketName, expiryMinutes);

            return url;

        } catch (Exception ex) {
            log.error("Erreur lors de la génération de l'URL pré-signée pour '{}' depuis '{}': {}", 
                objectName, bucketName, ex.getMessage(), ex);
            throw new FileStorageException("Impossible de générer l'URL pré-signée", ex);
        }
    }

    /**
     * Génère une URL pré-signée pour l'upload (valide pour une durée limitée).
     */
    public String getPresignedUploadUrl(String bucketName, String objectName, int expiryMinutes) {
        try {
            createBucketIfNotExists(bucketName);
            
            String url = minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.PUT)
                    .bucket(bucketName)
                    .object(objectName)
                    .expiry(expiryMinutes, TimeUnit.MINUTES)
                    .build()
            );

            log.debug("URL pré-signée d'upload générée pour '{}' du bucket '{}' (expiration: {} minutes)", 
                objectName, bucketName, expiryMinutes);

            return url;

        } catch (Exception ex) {
            log.error("Erreur lors de la génération de l'URL pré-signée d'upload pour '{}' dans '{}': {}", 
                objectName, bucketName, ex.getMessage(), ex);
            throw new FileStorageException("Impossible de générer l'URL pré-signée d'upload", ex);
        }
    }

    /**
     * Copie un fichier d'un bucket à un autre.
     */
    public void copyFile(String sourceBucket, String sourceObject, 
                        String destBucket, String destObject) {
        try {
            createBucketIfNotExists(destBucket);

            minioClient.copyObject(
                CopyObjectArgs.builder()
                    .bucket(destBucket)
                    .object(destObject)
                    .source(
                        CopySource.builder()
                            .bucket(sourceBucket)
                            .object(sourceObject)
                            .build()
                    )
                    .build()
            );

            log.info("Fichier copié de '{}:{}' vers '{}:{}'", 
                sourceBucket, sourceObject, destBucket, destObject);

        } catch (Exception ex) {
            log.error("Erreur lors de la copie du fichier de '{}:{}' vers '{}:{}': {}", 
                sourceBucket, sourceObject, destBucket, destObject, ex.getMessage(), ex);
            throw new FileStorageException("Impossible de copier le fichier", ex);
        }
    }

    /**
     * Exception personnalisée pour les erreurs de stockage.
     */
    public static class FileStorageException extends RuntimeException {
        public FileStorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
