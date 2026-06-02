package ma.erp.toolkit.service;

import com.squareup.javapoet.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.exception.CodeGenerationException;
import ma.erp.toolkit.model.GeneratedFile;
import ma.erp.toolkit.util.CodeFormatter;
import org.springframework.stereotype.Service;

import javax.lang.model.element.Modifier;
import java.io.StringWriter;
import java.util.UUID;

/**
 * Générateur de repositories Spring Data JPA.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RepositoryGeneratorService {

    private final CodeFormatter codeFormatter;

    /**
     * Génère l'interface Repository.
     */
    public GeneratedFile generate(GenerateEntityRequest request, String packageName) {
        try {
            String entityName = request.getEntityName();
            String className = entityName + "Repository";
            
            TypeSpec.Builder repoBuilder = TypeSpec.interfaceBuilder(className)
                    .addModifiers(Modifier.PUBLIC)
                    .addJavadoc("Repository pour $L.\n", entityName)
                    .addJavadoc("Gère les opérations CRUD sur l'entité $L.\n\n", entityName)
                    .addJavadoc("@author $L\n", request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit")
                    .addJavadoc("@version 1.0.0\n");

            // Annotation @Repository
            repoBuilder.addAnnotation(ClassName.get("org.springframework.stereotype", "Repository"));

            // Hériter de BaseRepository ou JpaRepository
            ClassName entityClass = ClassName.get(packageName + ".entity", entityName);
            
            if (Boolean.TRUE.equals(request.getOptions().getExtendBaseClasses())) {
                ParameterizedTypeName baseRepo = ParameterizedTypeName.get(
                        ClassName.get("ma.erp.commons.repository", "BaseRepository"),
                        entityClass
                );
                repoBuilder.addSuperinterface(baseRepo);
            } else {
                ParameterizedTypeName jpaRepo = ParameterizedTypeName.get(
                        ClassName.get("org.springframework.data.jpa.repository", "JpaRepository"),
                        entityClass,
                        ClassName.get(UUID.class)
                );
                repoBuilder.addSuperinterface(jpaRepo);
            }

            TypeSpec repoInterface = repoBuilder.build();

            // Générer le fichier
            JavaFile javaFile = JavaFile.builder(packageName + ".repository", repoInterface)
                    .indent("    ")
                    .build();

            StringWriter writer = new StringWriter();
            javaFile.writeTo(writer);
            String content = codeFormatter.cleanCode(writer.toString());

            return GeneratedFile.builder()
                    .fileName(className + ".java")
                    .filePath("src/main/java/" + packageName.replace('.', '/') + "/repository/" + className + ".java")
                    .content(content)
                    .fileType("REPOSITORY")
                    .language("java")
                    .packageName(packageName + ".repository")
                    .className(className)
                    .linesOfCode(codeFormatter.countLines(content))
                    .sizeInBytes(codeFormatter.calculateSize(content))
                    .checksum(codeFormatter.calculateChecksum(content))
                    .build();

        } catch (Exception e) {
            log.error("Failed to generate repository: {}", e.getMessage(), e);
            throw new CodeGenerationException(
                    "Failed to generate repository: " + e.getMessage(),
                    e,
                    request.getEntityName(),
                    request.getServiceName(),
                    "REPOSITORY"
            );
        }
    }
}
