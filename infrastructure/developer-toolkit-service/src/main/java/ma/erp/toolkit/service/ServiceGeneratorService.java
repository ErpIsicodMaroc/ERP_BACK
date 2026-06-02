package ma.erp.toolkit.service;

import com.squareup.javapoet.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.erp.toolkit.dto.request.GenerateEntityRequest;
import ma.erp.toolkit.exception.CodeGenerationException;
import ma.erp.toolkit.model.GeneratedFile;
import ma.erp.toolkit.util.CodeFormatter;
import ma.erp.toolkit.util.NamingUtils;
import org.springframework.stereotype.Service;

import javax.lang.model.element.Modifier;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Générateur de services (Interface + Implémentation).
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceGeneratorService {

    private final CodeFormatter codeFormatter;
    private final NamingUtils namingUtils;

    /**
     * Génère l'interface Service et son implémentation.
     */
    public List<GeneratedFile> generateAll(GenerateEntityRequest request, String packageName) {
        List<GeneratedFile> files = new ArrayList<>();
        
        try {
            files.add(generateServiceInterface(request, packageName));
            files.add(generateServiceImplementation(request, packageName));
            
            log.info("Generated service interface and implementation for: {}", request.getEntityName());
            return files;
            
        } catch (Exception e) {
            log.error("Failed to generate services: {}", e.getMessage(), e);
            throw new CodeGenerationException(
                    "Failed to generate services: " + e.getMessage(),
                    e,
                    request.getEntityName(),
                    request.getServiceName(),
                    "SERVICE"
            );
        }
    }

    /**
     * Génère l'interface du service.
     */
    private GeneratedFile generateServiceInterface(GenerateEntityRequest request, String packageName) {
        String entityName = request.getEntityName();
        String className = entityName + "Service";
        
        TypeSpec.Builder serviceBuilder = TypeSpec.interfaceBuilder(className)
                .addModifiers(Modifier.PUBLIC)
                .addJavadoc("Service pour la gestion de $L.\n", entityName)
                .addJavadoc("Définit les opérations métier disponibles.\n\n")
                .addJavadoc("@author $L\n", request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit")
                .addJavadoc("@version 1.0.0\n");

        // Hériter de BaseService si demandé
        if (Boolean.TRUE.equals(request.getOptions().getExtendBaseClasses())) {
            ClassName dtoClass = ClassName.get(packageName + ".dto", entityName + "ResponseDTO");
            ParameterizedTypeName baseService = ParameterizedTypeName.get(
                    ClassName.get("ma.erp.commons.service", "BaseService"),
                    dtoClass
            );
            serviceBuilder.addSuperinterface(baseService);
        }

        return buildFile(serviceBuilder.build(), className, packageName + ".service", "SERVICE", request);
    }

    /**
     * Génère l'implémentation du service.
     */
    private GeneratedFile generateServiceImplementation(GenerateEntityRequest request, String packageName) {
        String entityName = request.getEntityName();
        String className = entityName + "ServiceImpl";
        
        TypeSpec.Builder implBuilder = TypeSpec.classBuilder(className)
                .addModifiers(Modifier.PUBLIC)
                .addJavadoc("Implémentation du service $L.\n", entityName)
                .addJavadoc("Contient la logique métier.\n\n")
                .addJavadoc("@author $L\n", request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit")
                .addJavadoc("@version 1.0.0\n");

        // Annotations
        implBuilder.addAnnotation(ClassName.get("org.springframework.stereotype", "Service"));
        implBuilder.addAnnotation(ClassName.get("lombok.extern.slf4j", "Slf4j"));
        
        // Implémenter l'interface
        ClassName serviceInterface = ClassName.get(packageName + ".service", entityName + "Service");
        
        if (Boolean.TRUE.equals(request.getOptions().getExtendBaseClasses())) {
            // Hériter de AbstractBaseService
            ClassName entityClass = ClassName.get(packageName + ".entity", entityName);
            ClassName dtoClass = ClassName.get(packageName + ".dto", entityName + "ResponseDTO");
            ClassName repoClass = ClassName.get(packageName + ".repository", entityName + "Repository");
            ClassName mapperClass = ClassName.get(packageName + ".mapper", entityName + "Mapper");
            
            ParameterizedTypeName baseServiceImpl = ParameterizedTypeName.get(
                    ClassName.get("ma.erp.commons.service", "AbstractBaseService"),
                    entityClass,
                    dtoClass,
                    repoClass
            );
            
            implBuilder.superclass(baseServiceImpl);
            implBuilder.addSuperinterface(serviceInterface);
            
            // Champ mapper (repository est dans la classe parent)
            implBuilder.addField(mapperClass, "mapper", Modifier.PRIVATE, Modifier.FINAL);
            
            // Constructeur explicite avec super(repository) — pas de @RequiredArgsConstructor
            implBuilder.addMethod(MethodSpec.constructorBuilder()
                    .addModifiers(Modifier.PUBLIC)
                    .addParameter(repoClass, "repository")
                    .addParameter(mapperClass, "mapper")
                    .addStatement("super(repository)")
                    .addStatement("this.mapper = mapper")
                    .build());

            // Implémenter toEntity(D dto)
            implBuilder.addMethod(MethodSpec.methodBuilder("toEntity")
                    .addAnnotation(Override.class)
                    .addModifiers(Modifier.PROTECTED)
                    .returns(entityClass)
                    .addParameter(dtoClass, "dto")
                    .addStatement("return mapper.toEntity(dto)")
                    .build());

            // Implémenter toDto(E entity)
            implBuilder.addMethod(MethodSpec.methodBuilder("toDto")
                    .addAnnotation(Override.class)
                    .addModifiers(Modifier.PROTECTED)
                    .returns(dtoClass)
                    .addParameter(entityClass, "entity")
                    .addStatement("return mapper.toResponseDto(entity)")
                    .build());

            // Implémenter getEntityName()
            implBuilder.addMethod(MethodSpec.methodBuilder("getEntityName")
                    .addAnnotation(Override.class)
                    .addModifiers(Modifier.PROTECTED)
                    .returns(ClassName.get(String.class))
                    .addStatement("return $S", entityName)
                    .build());
            
        } else {
            // Sans héritage, utiliser @RequiredArgsConstructor
            implBuilder.addAnnotation(ClassName.get("lombok", "RequiredArgsConstructor"));
            implBuilder.addSuperinterface(serviceInterface);
            
            // Injecter les dépendances manuellement
            ClassName repoClass = ClassName.get(packageName + ".repository", entityName + "Repository");
            ClassName mapperClass = ClassName.get(packageName + ".mapper", entityName + "Mapper");
            
            implBuilder.addField(repoClass, "repository", Modifier.PRIVATE, Modifier.FINAL);
            implBuilder.addField(mapperClass, "mapper", Modifier.PRIVATE, Modifier.FINAL);
        }

        return buildFile(implBuilder.build(), className, packageName + ".service.impl", "SERVICE_IMPL", request);
    }

    /**
     * Construit le fichier généré.
     */
    private GeneratedFile buildFile(TypeSpec typeSpec, String className, String fullPackageName, 
                                    String fileType, GenerateEntityRequest request) {
        try {
            JavaFile javaFile = JavaFile.builder(fullPackageName, typeSpec)
                    .indent("    ")
                    .build();

            StringWriter writer = new StringWriter();
            javaFile.writeTo(writer);
            String content = codeFormatter.cleanCode(writer.toString());

            return GeneratedFile.builder()
                    .fileName(className + ".java")
                    .filePath("src/main/java/" + fullPackageName.replace('.', '/') + "/" + className + ".java")
                    .content(content)
                    .fileType(fileType)
                    .language("java")
                    .packageName(fullPackageName)
                    .className(className)
                    .linesOfCode(codeFormatter.countLines(content))
                    .sizeInBytes(codeFormatter.calculateSize(content))
                    .checksum(codeFormatter.calculateChecksum(content))
                    .build();
                    
        } catch (Exception e) {
            throw new CodeGenerationException("Failed to build service file: " + className, e);
        }
    }
}
