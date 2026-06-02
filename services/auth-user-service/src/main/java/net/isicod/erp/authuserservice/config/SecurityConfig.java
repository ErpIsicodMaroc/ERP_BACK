package net.isicod.erp.authuserservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .logout(logout -> logout.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**", "/management/**").permitAll()
                        .requestMatchers(
                                "/swagger-ui.html", "/swagger-ui/**",
                                "/api-docs/**", "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers(
                                "/login", "/callback", "/logout", "/me"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakJwtConverter()))
                );
        return http.build();
    }

    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> keycloakJwtConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            // ── 1. Scopes OAuth2 standards ─────────────────────────────
            JwtGrantedAuthoritiesConverter defaultConverter =
                    new JwtGrantedAuthoritiesConverter();
            Collection<GrantedAuthority> defaultAuthorities =
                    defaultConverter.convert(jwt);

            // ── 2. Realm Roles ─────────────────────────────────────────
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            List<GrantedAuthority> realmRoles = new ArrayList<>();
            if (realmAccess != null && realmAccess.containsKey("roles")) {
                @SuppressWarnings("unchecked")
                List<String> roles = (List<String>) realmAccess.get("roles");
                roles.forEach(r ->
                        realmRoles.add(new SimpleGrantedAuthority(r))
                );
            }

            // ── 3. Client Roles depuis resource_access ─────────────────
            // Extrait tous les rôles de tous les clients
            // + préfixe "manageUser:{clientId}" pour traçabilité du périmètre
            Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
            List<GrantedAuthority> clientRoles = new ArrayList<>();
            if (resourceAccess != null) {
                resourceAccess.forEach((clientId, clientAccess) -> {
                    if (clientAccess instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> clientMap =
                                (Map<String, Object>) clientAccess;
                        if (clientMap.containsKey("roles")) {
                            @SuppressWarnings("unchecked")
                            List<String> roles =
                                    (List<String>) clientMap.get("roles");
                            roles.forEach(role -> {
                                // Rôle simple ex: "manageUser"
                                clientRoles.add(
                                        new SimpleGrantedAuthority(role)
                                );
                                // Rôle préfixé ex: "manageUser:erp-rh-paie-service"
                                // → utilisé dans le service pour vérifier le périmètre
                                if ("manageUser".equals(role)) {
                                    clientRoles.add(
                                            new SimpleGrantedAuthority(
                                                    "manageUser:" + clientId
                                            )
                                    );
                                }
                            });
                        }
                    }
                });
            }

            // ── 4. Groups ──────────────────────────────────────────────
            List<String> groups = jwt.getClaimAsStringList("groups");
            List<GrantedAuthority> groupAuthorities = new ArrayList<>();
            if (groups != null) {
                groups.forEach(g ->
                        groupAuthorities.add(new SimpleGrantedAuthority(g))
                );
            }

            return Stream.of(
                    defaultAuthorities != null
                            ? defaultAuthorities.stream()
                            : Stream.<GrantedAuthority>empty(),
                    realmRoles.stream(),
                    clientRoles.stream(),
                    groupAuthorities.stream()
            ).flatMap(s -> s).collect(Collectors.toList());
        });
        return converter;
    }
}