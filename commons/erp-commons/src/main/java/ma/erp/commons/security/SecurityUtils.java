package ma.erp.commons.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

/**
 * Utilitaire pour accéder aux informations de sécurité.
 */
@Slf4j
public final class SecurityUtils {

    private SecurityUtils() {
        throw new UnsupportedOperationException("Classe utilitaire, ne peut pas être instanciée");
    }

    /**
     * Récupère l'utilisateur actuellement authentifié.
     */
    public static Optional<String> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                log.debug("Aucun utilisateur authentifié");
                return Optional.empty();
            }

            String username = authentication.getName();
            
            if ("anonymousUser".equals(username)) {
                log.debug("Utilisateur anonyme");
                return Optional.empty();
            }

            log.debug("Utilisateur courant: {}", username);
            return Optional.of(username);

        } catch (Exception ex) {
            log.error("Erreur lors de la récupération de l'utilisateur: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Récupère les détails de l'utilisateur authentifié.
     */
    public static Optional<UserDetails> getCurrentUserDetails() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.empty();
            }

            Object principal = authentication.getPrincipal();

            if (principal instanceof UserDetails) {
                return Optional.of((UserDetails) principal);
            }

            return Optional.empty();

        } catch (Exception ex) {
            log.error("Erreur lors de la récupération des détails utilisateur: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Vérifie si un utilisateur est authentifié.
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null 
            && authentication.isAuthenticated() 
            && !"anonymousUser".equals(authentication.getName());
    }

    /**
     * Vérifie si l'utilisateur a un rôle spécifique.
     */
    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null) {
            return false;
        }

        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        
        return authentication.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals(roleWithPrefix));
    }

    /**
     * Vérifie si l'utilisateur a au moins un des rôles spécifiés.
     */
    public static boolean hasAnyRole(String... roles) {
        for (String role : roles) {
            if (hasRole(role)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Vérifie si l'utilisateur a tous les rôles spécifiés.
     */
    public static boolean hasAllRoles(String... roles) {
        for (String role : roles) {
            if (!hasRole(role)) {
                return false;
            }
        }
        return true;
    }
}
