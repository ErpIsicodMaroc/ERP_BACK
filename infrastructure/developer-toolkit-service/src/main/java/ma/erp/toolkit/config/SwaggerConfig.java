package ma.erp.toolkit.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration Swagger/OpenAPI pour le Developer Toolkit Service.
 * Accessible sur http://localhost:8096/swagger-ui.html
 *
 * @author ERP Maroc Team
 * @version 1.0.0
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI toolkitOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Developer Toolkit Service API")
                        .description("Service de génération automatique de code pour l'écosystème ERP ISICOD.\n\n"
                                + "Fonctionnalités :\n"
                                + "- Génération d'entités JPA complètes\n"
                                + "- Génération de DTOs (Create, Update, Response)\n"
                                + "- Génération de repositories Spring Data\n"
                                + "- Génération de services métier (Interface + Impl)\n"
                                + "- Génération de controllers REST avec Swagger\n"
                                + "- Génération de mappers MapStruct\n"
                                + "- Génération de scripts Liquibase\n"
                                + "- Génération de tests unitaires JUnit 5")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("ERP ISICOD Team")
                                .email("dev@isicod.net"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://isicod.net")))
                .servers(List.of(
                        new Server().url("http://localhost:8096").description("Local Development"),
                        new Server().url("http://developer-toolkit-service:8096").description("Docker Internal")
                ));
    }
}
