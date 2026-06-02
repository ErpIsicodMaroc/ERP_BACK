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

/**
 * Générateur de mappers MapStruct.
 * Génère des interfaces de mapping entre Entity et DTO.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MapperGeneratorService {

    private final CodeFormatter codeFormatter;

    /**
     * Génère l'interface Mapper MapStruct.
     */
    public GeneratedFile generate(GenerateEntityRequest request, String packageName) {
        try {
            String entityName = request.getEntityName();
            String className = entityName + "Mapper";
            
            TypeSpec.Builder mapperBuilder = TypeSpec.interfaceBuilder(className)
                    .addModifiers(Modifier.PUBLIC)
                    .addJavadoc("Mapper MapStruct pour $L.\n", entityName)
                    .addJavadoc("Convertit entre Entity et DTOs.\n\n")
                    .addJavadoc("@author $L\n", request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit")
                    .addJavadoc("@version 1.0.0\n");

            // Annotation MapStruct
            mapperBuilder.addAnnotation(AnnotationSpec.builder(
                    ClassName.get("org.mapstruct", "Mapper"))
                    .addMember("componentModel", "$S", "spring")
                    .build());

            // Types
            ClassName entityClass = ClassName.get(packageName + ".entity", entityName);
            ClassName responseDtoClass = ClassName.get(packageName + ".dto", entityName + "ResponseDTO");
            ClassName createDtoClass = ClassName.get(packageName + ".dto", entityName + "CreateDTO");
            ClassName updateDtoClass = ClassName.get(packageName + ".dto", entityName + "UpdateDTO");

            // Méthode: Entity -> ResponseDTO
            MethodSpec toResponseDto = MethodSpec.methodBuilder("toResponseDto")
                    .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                    .returns(responseDtoClass)
                    .addParameter(entityClass, "entity")
                    .addJavadoc("Convertit une entité en ResponseDTO.\n")
                    .addJavadoc("@param entity L'entité à convertir\n")
                    .addJavadoc("@return Le DTO de réponse\n")
                    .build();

            // Méthode: CreateDTO -> Entity
            MethodSpec toEntity = MethodSpec.methodBuilder("toEntity")
                    .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                    .returns(entityClass)
                    .addParameter(createDtoClass, "createDto")
                    .addJavadoc("Convertit un CreateDTO en entité.\n")
                    .addJavadoc("@param createDto Le DTO de création\n")
                    .addJavadoc("@return L'entité créée\n")
                    .build();

            // Méthode: UpdateDTO -> Entity (partial update)
            // Note: @MappingTarget ne doit être que sur le paramètre, pas sur la méthode
            MethodSpec updateEntity = MethodSpec.methodBuilder("updateEntity")
                    .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                    .returns(TypeName.VOID)
                    .addParameter(ParameterSpec.builder(updateDtoClass, "updateDto").build())
                    .addParameter(ParameterSpec.builder(entityClass, "entity")
                            .addAnnotation(ClassName.get("org.mapstruct", "MappingTarget"))
                            .build())
                    .addJavadoc("Met à jour une entité existante avec les données de UpdateDTO.\n")
                    .addJavadoc("@param updateDto Le DTO de mise à jour\n")
                    .addJavadoc("@param entity L'entité à mettre à jour\n")
                    .build();

            mapperBuilder.addMethod(toResponseDto);
            mapperBuilder.addMethod(toEntity);
            mapperBuilder.addMethod(updateEntity);

            TypeSpec mapperInterface = mapperBuilder.build();

            // Générer le fichier
            JavaFile javaFile = JavaFile.builder(packageName + ".mapper", mapperInterface)
                    .indent("    ")
                    .build();

            StringWriter writer = new StringWriter();
            javaFile.writeTo(writer);
            String content = codeFormatter.cleanCode(writer.toString());

            return GeneratedFile.builder()
                    .fileName(className + ".java")
                    .filePath("src/main/java/" + packageName.replace('.', '/') + "/mapper/" + className + ".java")
                    .content(content)
                    .fileType("MAPPER")
                    .language("java")
                    .packageName(packageName + ".mapper")
                    .className(className)
                    .linesOfCode(codeFormatter.countLines(content))
                    .sizeInBytes(codeFormatter.calculateSize(content))
                    .checksum(codeFormatter.calculateChecksum(content))
                    .build();

        } catch (Exception e) {
            log.error("Failed to generate mapper: {}", e.getMessage(), e);
            throw new CodeGenerationException(
                    "Failed to generate mapper: " + e.getMessage(),
                    e,
                    request.getEntityName(),
                    request.getServiceName(),
                    "MAPPER"
            );
        }
    }
}
