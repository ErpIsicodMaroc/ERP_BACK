package ma.erp.toolkit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.security.servlet.ManagementWebSecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Application principale du Developer Toolkit Service.
 * Service de génération automatique de code pour accélérer le développement.
 * 
 * Les auto-configurations de base de données, Redis, Elasticsearch, Kafka et Security
 * sont exclues car ce service est un générateur de code pur sans besoin de data store.
 */
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        DataSourceTransactionManagerAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class,
        ElasticsearchDataAutoConfiguration.class,
        ElasticsearchRepositoriesAutoConfiguration.class,
        RedisAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class,
        KafkaAutoConfiguration.class,
        SecurityAutoConfiguration.class,
        ManagementWebSecurityAutoConfiguration.class,
        UserDetailsServiceAutoConfiguration.class
})
@EnableDiscoveryClient
public class DeveloperToolkitApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeveloperToolkitApplication.class, args);
        System.out.println("""
                
                ╔═══════════════════════════════════════════════════════════╗
                ║                                                           ║
                ║   🚀 Developer Toolkit Service démarré avec succès !     ║
                ║                                                           ║
                ║   📋 Port: 8096                                          ║
                ║   📚 Swagger UI: http://localhost:8096/swagger-ui.html  ║
                ║   🔧 API Docs: http://localhost:8096/api-docs           ║
                ║                                                           ║
                ║   ✨ Fonctionnalités disponibles:                       ║
                ║      • Génération d'entités JPA                         ║
                ║      • Génération de DTOs                               ║
                ║      • Génération de repositories                       ║
                ║      • Génération de services                           ║
                ║      • Génération de controllers                        ║
                ║      • Génération de mappers                            ║
                ║      • Génération de scripts Liquibase                  ║
                ║                                                           ║
                ╚═══════════════════════════════════════════════════════════╝
                """);
    }
}
