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

/**
 * Générateur de controllers REST.
 * Génère des controllers avec annotations Spring et Swagger.
 * 
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ControllerGeneratorService {

    private final CodeFormatter codeFormatter;
    private final NamingUtils namingUtils;

    /**
     * Génère un controller REST complet.
     */
    public GeneratedFile generate(GenerateEntityRequest request, String packageName) {
        try {
            String entityName = request.getEntityName();
            String className = entityName + "Controller";
            
            TypeSpec.Builder controllerBuilder = TypeSpec.classBuilder(className)
                    .addModifiers(Modifier.PUBLIC)
                    .addJavadoc("Controller REST pour la gestion de $L.\n", entityName)
                    .addJavadoc("Expose les endpoints CRUD.\n\n")
                    .addJavadoc("@author $L\n", request.getAuthor() != null ? request.getAuthor() : "ERP Toolkit")
                    .addJavadoc("@version 1.0.0\n");

            // Annotations Spring
            controllerBuilder.addAnnotation(ClassName.get("org.springframework.web.bind.annotation", "RestController"));
            
            String basePath = "/api/v1/" + namingUtils.camelToKebabCase(entityName);
            controllerBuilder.addAnnotation(AnnotationSpec.builder(
                    ClassName.get("org.springframework.web.bind.annotation", "RequestMapping"))
                    .addMember("value", "$S", basePath)
                    .build());

            // Annotation Lombok Slf4j
            controllerBuilder.addAnnotation(ClassName.get("lombok.extern.slf4j", "Slf4j"));

            // Annotation Swagger si activé
            if (Boolean.TRUE.equals(request.getOptions().getGenerateSwagger())) {
                controllerBuilder.addAnnotation(AnnotationSpec.builder(
                        ClassName.get("io.swagger.v3.oas.annotations.tags", "Tag"))
                        .addMember("name", "$S", entityName)
                        .addMember("description", "$S", "Gestion des " + namingUtils.pluralize(entityName))
                        .build());
            }

            ClassName serviceClass = ClassName.get(packageName + ".service", entityName + "Service");

            // Hériter de BaseController si demandé
            if (Boolean.TRUE.equals(request.getOptions().getExtendBaseClasses())) {
                ClassName dtoClass = ClassName.get(packageName + ".dto", entityName + "ResponseDTO");
                
                ParameterizedTypeName baseController = ParameterizedTypeName.get(
                        ClassName.get("ma.erp.commons.web", "BaseController"),
                        dtoClass,
                        serviceClass
                );
                
                controllerBuilder.superclass(baseController);
                
                // Constructeur explicite avec super(service) - pas de @RequiredArgsConstructor
                controllerBuilder.addMethod(MethodSpec.constructorBuilder()
                        .addModifiers(Modifier.PUBLIC)
                        .addParameter(serviceClass, "service")
                        .addStatement("super(service)")
                        .build());

                // Implémenter getEntityName()
                controllerBuilder.addMethod(MethodSpec.methodBuilder("getEntityName")
                        .addAnnotation(Override.class)
                        .addModifiers(Modifier.PROTECTED)
                        .returns(ClassName.get(String.class))
                        .addStatement("return $S", entityName)
                        .build());
            } else {
                // Sans héritage, utiliser @RequiredArgsConstructor
                controllerBuilder.addAnnotation(ClassName.get("lombok", "RequiredArgsConstructor"));
                controllerBuilder.addField(serviceClass, "service", Modifier.PRIVATE, Modifier.FINAL);
            }

            TypeSpec controllerClass = controllerBuilder.build();

            // Générer le fichier
            JavaFile javaFile = JavaFile.builder(packageName + ".controller", controllerClass)
                    .indent("    ")
                    .build();

            StringWriter writer = new StringWriter();
            javaFile.writeTo(writer);
            String content = codeFormatter.cleanCode(writer.toString());

            return GeneratedFile.builder()
                    .fileName(className + ".java")
                    .filePath("src/main/java/" + packageName.replace('.', '/') + "/controller/" + className + ".java")
                    .content(content)
                    .fileType("CONTROLLER")
                    .language("java")
                    .packageName(packageName + ".controller")
                    .className(className)
                    .linesOfCode(codeFormatter.countLines(content))
                    .sizeInBytes(codeFormatter.calculateSize(content))
                    .checksum(codeFormatter.calculateChecksum(content))
                    .build();

        } catch (Exception e) {
            log.error("Failed to generate controller: {}", e.getMessage(), e);
            throw new CodeGenerationException(
                    "Failed to generate controller: " + e.getMessage(),
                    e,
                    request.getEntityName(),
                    request.getServiceName(),
                    "CONTROLLER"
            );
        }
    }
}
