package ma.erp.commons.audit;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

/**
 * Configuration pour l'audit automatique des entités JPA.
 * Capture l'utilisateur courant pour les champs @CreatedBy et @LastModifiedBy.
 */
@Slf4j
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditConfig {

    @PostConstruct
    public void init() {
        log.info("AuditConfig chargé !");
    }

    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }

    /**
     * Implémentation de AuditorAware pour récupérer l'utilisateur courant.
     */
    public static class AuditorAwareImpl implements AuditorAware<String> {

        @Override
        public Optional<String> getCurrentAuditor() {
            try {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication == null || !authentication.isAuthenticated()) {
                    log.debug("Aucun utilisateur authentifié trouvé pour l'audit");
                    return Optional.of("system");
                }

                Jwt jwt = (Jwt) authentication.getPrincipal();
                String userKeycloakId = jwt.getSubject();

                if ("anonymousUser".equals(userKeycloakId)) {
                    log.debug("Utilisateur anonyme pour l'audit");
                    return Optional.of("anonymous");
                }

                log.debug("Utilisateur pour l'audit: {}", userKeycloakId);
                return Optional.of(userKeycloakId);

            } catch (Exception ex) {
                log.error("Erreur lors de la récupération de l'auditeur: {}", ex.getMessage());
                return Optional.of("system");
            }
        }
    }
}
