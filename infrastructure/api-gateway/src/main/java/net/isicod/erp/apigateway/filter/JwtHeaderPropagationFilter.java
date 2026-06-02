package net.isicod.erp.apigateway.filter;


import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Filtre global qui lit le JWT validé et propage les informations utilisateur
 * vers les microservices en aval via des headers HTTP.
 * <p>
 * Headers propagés :
 * X-Auth-UserId     → Subject Keycloak (UUID)
 * X-Auth-Email      → Email de l'utilisateur
 * X-Auth-Roles      → Rôles Keycloak (séparés par virgule)
 * X-Auth-TenantId   → tenantId depuis les claims custom (si présent)
 */

@Component
public class JwtHeaderPropagationFilter implements GlobalFilter, Ordered {

    @Override
    public int getOrder() {
        return -100; // S'execute après la validation JWT mais avant le routing
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // Ne pas toucher aux routes BFF publiques
        if (path.startsWith("/api/auth/")) {
            return chain.filter(exchange);
        }
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated)
                .filter(auth -> auth.getPrincipal() instanceof Jwt)
                .map(auth -> (Jwt) auth.getPrincipal())
                .flatMap(jwt -> {
                    ServerHttpRequest mutatedRequest = buildMutatedRequest(exchange, jwt);
                    return chain.filter(exchange.mutate().request(mutatedRequest).build());
                })
                .switchIfEmpty(chain.filter(exchange)); // Pas de JWT → requête publique, continuer
    }

    private ServerHttpRequest buildMutatedRequest(ServerWebExchange exchange, Jwt jwt) {
        ServerHttpRequest.Builder requestBuilder = exchange.getRequest().mutate();

        // Subject (keycloakId)
        String subject = jwt.getSubject();
        if (subject != null) {
            requestBuilder.header("X-Auth-UserId", subject);
        }

        // Email
        String email = jwt.getClaimAsString("email");
        if (email != null) {
            requestBuilder.header("X-Auth-Email", email);
        }

        // Rôles Keycloak depuis realm_access.roles
        // ── Realm Roles (existant — inchangé) ──────────────────
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) realmAccess.get("roles");
            requestBuilder.header("X-Auth-Roles", String.join(",", roles));
        }

        // ── Client Roles (nouveau) ──────────────────────────────
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess != null) {
            // Propager manageUser clients — quels clients l'user peut manager
            List<String> manageUserClients = new ArrayList<>();
            resourceAccess.forEach((clientId, clientAccess) -> {
                if (clientAccess instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> clientMap = (Map<String, Object>) clientAccess;
                    if (clientMap.containsKey("roles")) {
                        @SuppressWarnings("unchecked")
                        List<String> roles = (List<String>) clientMap.get("roles");
                        if (roles.contains("manageUser")) {
                            manageUserClients.add(clientId);
                        }
                    }
                }
            });
            if (!manageUserClients.isEmpty()) {
                // ex: "erp-auth-user-service,erp-rh-paie-service"
                requestBuilder.header("X-Auth-ManageUser-Clients",
                        String.join(",", manageUserClients));
            }

            // Propager tous les client roles par client
            // ex header: "erp-auth-user-service:departement:creer (Global),..."
            List<String> allClientRoles = new ArrayList<>();
            resourceAccess.forEach((clientId, clientAccess) -> {
                if (clientAccess instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> clientMap = (Map<String, Object>) clientAccess;
                    if (clientMap.containsKey("roles")) {
                        @SuppressWarnings("unchecked")
                        List<String> roles = (List<String>) clientMap.get("roles");
                        roles.forEach(role ->
                                allClientRoles.add(clientId + ":" + role)
                        );
                    }
                }
            });
            if (!allClientRoles.isEmpty()) {
                requestBuilder.header("X-Auth-Client-Roles",
                        String.join(",", allClientRoles));
            }
        }
        // GROUPS Keycloak (profils métiers)
        List<String> groups = jwt.getClaimAsStringList("groups");
        if (groups != null && !groups.isEmpty()) {
            requestBuilder.header(
                    "X-Auth-Groups",
                    String.join(",", groups)
            );
        }

        // TenantId depuis claims custom Keycloak (si configuré dans le mapper Keycloak)
        String tenantId = jwt.getClaimAsString("tenant_id");
        if (tenantId != null) {
            requestBuilder.header("X-Auth-TenantId", tenantId);
        }

        return requestBuilder.build();
    }
}