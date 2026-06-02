package ma.erp.toolkit.service;

import com.squareup.javapoet.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.exception.CodeGenerationException;
import ma.erp.toolkit.model.FieldDefinition;
import ma.erp.toolkit.model.GeneratedFile;
import ma.erp.toolkit.util.CodeFormatter;
import ma.erp.toolkit.util.NamingUtils;
import ma.erp.toolkit.util.TypeConverter;
import org.springframework.stereotype.Service;

import javax.lang.model.element.Modifier;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Générateur de DTOs (Data Transfer Objects).
 * Génère ResponseDTO, CreateDTO, UpdateDTO.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DtoGeneratorService {

    private final TypeConverter typeConverter;
    private final NamingUtils namingUtils;
    private final CodeFormatter codeFormatter;

    /**
     * Génère tous les DTOs (Response, Create, Update).
     */
    public List<GeneratedFile> generateAll(GenerateEntityRequest request, String packageName) {
        List<GeneratedFile> files = new ArrayList<>();
        
        try {
            files.add(generateResponseDTO(request, packageName));
            files.add(generateCreateDTO(request, packageName));
            files.add(generateUpdateDTO(request, packageName));
            
            log.info("Generated {} DTOs for entity: {}", files.size(), request.getEntityName());
            return files;
            
        } catch (Exception e) {
            log.error("Failed to generate DTOs: {}", e.getMessage(), e);
            throw new CodeGenerationException(
                    "Failed to generate DTOs: " + e.getMessage(),
                    e,
                    request.getEntityName(),
                    request.getServiceName(),
                    "DTO"
            );
        }
    }

    /**
     * Génère le ResponseDTO (tous les champs en lecture seule).
     */
    private GeneratedFile generateResponseDTO(GenerateEntityRequest request, String packageName) {
        try {
            String className = request.getEntityName() + "ResponseDTO";
            
            TypeSpec.Builder dtoBuilder = TypeSpec.classBuilder(className)
                    .addModifiers(Modifier.PUBLIC)
                    .addJavadoc("DTO de réponse pour $L.\n", request.getEntityName())
                    .addJavadoc("Contient tous les champs pour l'affichage.\n\n")
                    .addJavadoc("@author $L\n", request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit")
                    .addJavadoc("@version 1.0.0\n");

            // Annotations Lombok
            if (Boolean.TRUE.equals(request.getOptions().getUseLombok())) {
                dtoBuilder.addAnnotation(ClassName.get("lombok", "Data"));
                dtoBuilder.addAnnotation(ClassName.get("lombok", "NoArgsConstructor"));
                dtoBuilder.addAnnotation(ClassName.get("lombok", "AllArgsConstructor"));
                
                if (Boolean.TRUE.equals(request.getOptions().getExtendBaseClasses())) {
                    // BaseDTO utilise lombok.experimental.SuperBuilder, on doit matcher
                    dtoBuilder.addAnnotation(ClassName.get("lombok.experimental", "SuperBuilder"));
                    dtoBuilder.superclass(ClassName.get("ma.erp.commons.dto", "BaseDTO"));
                } else {
                    dtoBuilder.addAnnotation(ClassName.get("lombok", "Builder"));
                }
            }

            // Ajouter tous les champs
            for (FieldDefinition field : request.getFields()) {
                FieldSpec fieldSpec = createDtoField(field, false, request);
                dtoBuilder.addField(fieldSpec);
            }

            return buildFile(dtoBuilder.build(), className, packageName, "DTO_RESPONSE", request);
            
        } catch (Exception e) {
            throw new CodeGenerationException("Failed to generate ResponseDTO", e);
        }
    }

    /**
     * Génère le CreateDTO (champs requis pour la création, sans ID).
     */
    private GeneratedFile generateCreateDTO(GenerateEntityRequest request, String packageName) {
        try {
            String className = request.getEntityName() + "CreateDTO";
            
            TypeSpec.Builder dtoBuilder = TypeSpec.classBuilder(className)
                    .addModifiers(Modifier.PUBLIC)
                    .addJavadoc("DTO de création pour $L.\n", request.getEntityName())
                    .addJavadoc("Contient les champs requis pour créer une nouvelle instance.\n\n")
                    .addJavadoc("@author $L\n", request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit")
                    .addJavadoc("@version 1.0.0\n");

            // Annotations Lombok
            if (Boolean.TRUE.equals(request.getOptions().getUseLombok())) {
                dtoBuilder.addAnnotation(ClassName.get("lombok", "Data"));
                dtoBuilder.addAnnotation(ClassName.get("lombok", "NoArgsConstructor"));
                dtoBuilder.addAnnotation(ClassName.get("lombok", "AllArgsConstructor"));
                dtoBuilder.addAnnotation(ClassName.get("lombok", "Builder"));
            }

            // Ajouter les champs (exclure les champs auto-générés)
            for (FieldDefinition field : request.getFields()) {
                // Exclure id, createdAt, updatedAt, etc.
                if (!isAutoGeneratedField(field.getName())) {
                    FieldSpec fieldSpec = createDtoField(field, true, request);
                    dtoBuilder.addField(fieldSpec);
                }
            }

            return buildFile(dtoBuilder.build(), className, packageName, "DTO_CREATE", request);
            
        } catch (Exception e) {
            throw new CodeGenerationException("Failed to generate CreateDTO", e);
        }
    }

    /**
     * Génère le UpdateDTO (tous les champs optionnels sauf ID).
     */
    private GeneratedFile generateUpdateDTO(GenerateEntityRequest request, String packageName) {
        try {
            String className = request.getEntityName() + "UpdateDTO";
            
            TypeSpec.Builder dtoBuilder = TypeSpec.classBuilder(className)
                    .addModifiers(Modifier.PUBLIC)
                    .addJavadoc("DTO de mise à jour pour $L.\n", request.getEntityName())
                    .addJavadoc("Tous les champs sont optionnels (seuls les champs fournis seront mis à jour).\n\n")
                    .addJavadoc("@author $L\n", request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit")
                    .addJavadoc("@version 1.0.0\n");

            // Annotations Lombok
            if (Boolean.TRUE.equals(request.getOptions().getUseLombok())) {
                dtoBuilder.addAnnotation(ClassName.get("lombok", "Data"));
                dtoBuilder.addAnnotation(ClassName.get("lombok", "NoArgsConstructor"));
                dtoBuilder.addAnnotation(ClassName.get("lombok", "AllArgsConstructor"));
                dtoBuilder.addAnnotation(ClassName.get("lombok", "Builder"));
            }

            // Ajouter les champs (exclure les champs auto-générés)
            for (FieldDefinition field : request.getFields()) {
                if (!isAutoGeneratedField(field.getName())) {
                    // Pour Update, on rend tous les champs optionnels
                    FieldDefinition optionalField = cloneFieldAsOptional(field);
                    FieldSpec fieldSpec = createDtoField(optionalField, false, request);
                    dtoBuilder.addField(fieldSpec);
                }
            }

            return buildFile(dtoBuilder.build(), className, packageName, "DTO_UPDATE", request);
            
        } catch (Exception e) {
            throw new CodeGenerationException("Failed to generate UpdateDTO", e);
        }
    }

    /**
     * Crée un champ DTO avec validations.
     */
    private FieldSpec createDtoField(FieldDefinition field, boolean isCreate, GenerateEntityRequest request) {
        TypeName fieldType = typeConverter.toJavaType(field.getType());
        FieldSpec.Builder fieldBuilder = FieldSpec.builder(fieldType, field.getName(), Modifier.PRIVATE);

        // Javadoc
        if (field.getDescription() != null && !field.getDescription().isBlank()) {
            fieldBuilder.addJavadoc("$L\n", field.getDescription());
        }

        // Annotations de validation
        if (Boolean.TRUE.equals(request.getOptions().getUseValidation())) {
            addDtoValidations(fieldBuilder, field, isCreate);
        }

        // Annotations Swagger si activé
        if (Boolean.TRUE.equals(request.getOptions().getGenerateSwagger())) {
            addSwaggerAnnotation(fieldBuilder, field);
        }

        return fieldBuilder.build();
    }

    /**
     * Ajoute les validations pour un DTO.
     */
    private void addDtoValidations(FieldSpec.Builder fieldBuilder, FieldDefinition field, boolean isCreate) {
        // Pour Create, appliquer les validations required
        if (isCreate && Boolean.TRUE.equals(field.getRequired())) {
            if ("String".equalsIgnoreCase(field.getType())) {
                fieldBuilder.addAnnotation(ClassName.get("jakarta.validation.constraints", "NotBlank"));
            } else {
                fieldBuilder.addAnnotation(ClassName.get("jakarta.validation.constraints", "NotNull"));
            }
        }

        // @Size pour String
        if ("String".equalsIgnoreCase(field.getType()) && (field.getMinLength() != null || field.getMaxLength() != null)) {
            AnnotationSpec.Builder sizeBuilder = AnnotationSpec.builder(
                    ClassName.get("jakarta.validation.constraints", "Size")
            );
            
            if (field.getMinLength() != null) {
                sizeBuilder.addMember("min", "$L", field.getMinLength());
            }
            if (field.getMaxLength() != null) {
                sizeBuilder.addMember("max", "$L", field.getMaxLength());
            }
            
            fieldBuilder.addAnnotation(sizeBuilder.build());
        }

        // Validations personnalisées
        if (field.getValidations() != null) {
            for (String validation : field.getValidations()) {
                addCustomDtoValidation(fieldBuilder, validation);
            }
        }
    }

    /**
     * Ajoute une validation personnalisée pour DTO.
     */
    private void addCustomDtoValidation(FieldSpec.Builder fieldBuilder, String validation) {
        if (validation.contains("@Email")) {
            fieldBuilder.addAnnotation(ClassName.get("jakarta.validation.constraints", "Email"));
        } else if (validation.contains("@Min")) {
            String value = validation.replaceAll(".*\\(([0-9]+)\\).*", "$1");
            fieldBuilder.addAnnotation(AnnotationSpec.builder(
                    ClassName.get("jakarta.validation.constraints", "Min"))
                    .addMember("value", value)
                    .build());
        } else if (validation.contains("@Max")) {
            String value = validation.replaceAll(".*\\(([0-9]+)\\).*", "$1");
            fieldBuilder.addAnnotation(AnnotationSpec.builder(
                    ClassName.get("jakarta.validation.constraints", "Max"))
                    .addMember("value", value)
                    .build());
        } else if (validation.contains("@Pattern")) {
            String regex = validation.replaceAll(".*regex=\"([^\"]+)\".*", "$1");
            fieldBuilder.addAnnotation(AnnotationSpec.builder(
                    ClassName.get("jakarta.validation.constraints", "Pattern"))
                    .addMember("regexp", "$S", regex)
                    .build());
        }
    }

    /**
     * Ajoute l'annotation Swagger @Schema.
     */
    private void addSwaggerAnnotation(FieldSpec.Builder fieldBuilder, FieldDefinition field) {
        AnnotationSpec.Builder schemaBuilder = AnnotationSpec.builder(
                ClassName.get("io.swagger.v3.oas.annotations.media", "Schema")
        );
        
        if (field.getDescription() != null && !field.getDescription().isBlank()) {
            schemaBuilder.addMember("description", "$S", field.getDescription());
        }
        
        if (Boolean.TRUE.equals(field.getRequired())) {
            schemaBuilder.addMember("required", "$L", true);
        }
        
        if (field.getDefaultValue() != null) {
            schemaBuilder.addMember("example", "$S", field.getDefaultValue());
        }
        
        fieldBuilder.addAnnotation(schemaBuilder.build());
    }

    /**
     * Vérifie si un champ est auto-généré.
     */
    private boolean isAutoGeneratedField(String fieldName) {
        return fieldName.equalsIgnoreCase("id") ||
               fieldName.equalsIgnoreCase("createdAt") ||
               fieldName.equalsIgnoreCase("updatedAt") ||
               fieldName.equalsIgnoreCase("createdBy") ||
               fieldName.equalsIgnoreCase("updatedBy") ||
               fieldName.equalsIgnoreCase("version");
    }

    /**
     * Clone un champ en le rendant optionnel (pour UpdateDTO).
     */
    private FieldDefinition cloneFieldAsOptional(FieldDefinition field) {
        return FieldDefinition.builder()
                .name(field.getName())
                .type(field.getType())
                .description(field.getDescription())
                .required(false) // Tous les champs sont optionnels dans UpdateDTO
                .unique(field.getUnique())
                .maxLength(field.getMaxLength())
                .minLength(field.getMinLength())
                .columnName(field.getColumnName())
                .defaultValue(field.getDefaultValue())
                .validations(field.getValidations())
                .indexed(field.getIndexed())
                .referencedEntity(field.getReferencedEntity())
                .relationType(field.getRelationType())
                .joinColumn(field.getJoinColumn())
                .nullable(true)
                .enumValues(field.getEnumValues())
                .build();
    }

    /**
     * Construit le fichier généré.
     */
    private GeneratedFile buildFile(TypeSpec typeSpec, String className, String packageName, 
                                    String fileType, GenerateEntityRequest request) {
        try {
            JavaFile javaFile = JavaFile.builder(packageName + ".dto", typeSpec)
                    .indent("    ")
                    .build();

            StringWriter writer = new StringWriter();
            javaFile.writeTo(writer);
            String content = codeFormatter.cleanCode(writer.toString());

            return GeneratedFile.builder()
                    .fileName(className + ".java")
                    .filePath("src/main/java/" + packageName.replace('.', '/') + "/dto/" + className + ".java")
                    .content(content)
                    .fileType(fileType)
                    .language("java")
                    .packageName(packageName + ".dto")
                    .className(className)
                    .linesOfCode(codeFormatter.countLines(content))
                    .sizeInBytes(codeFormatter.calculateSize(content))
                    .checksum(codeFormatter.calculateChecksum(content))
                    .build();
                    
        } catch (Exception e) {
            throw new CodeGenerationException("Failed to build DTO file: " + className, e);
        }
    }
}
