package net.isicod.erp.authuserservice.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthBffService {

    private final WebClient webClient;

    @Value("${keycloak.auth-server-url}")
    private String keycloakUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    // URL de retour après login Keycloak
    @Value("${app.bff.redirect-uri:http://localhost:8081/api/auth/callback}")
    private String redirectUri;

    // URL vers laquelle Angular est redirigé après login réussi
    @Value("${app.bff.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    // ─── Clés de session Redis ────────────────────────────────────────────
    private static final String SESSION_ACCESS_TOKEN  = "access_token";
    private static final String SESSION_REFRESH_TOKEN = "refresh_token";
    private static final String SESSION_USER_INFO     = "user_info";
    private static final String SESSION_CODE_VERIFIER = "pkce_code_verifier";
    private static final String SESSION_STATE         = "oauth2_state";

    // ─── 1. Construire l'URL PKCE vers Keycloak ───────────────────────────

    public String buildPkceAuthorizationUrl(HttpServletRequest request) {
        String codeVerifier  = generateCodeVerifier();
        String codeChallenge = generateCodeChallenge(codeVerifier);
        String state         = generateState();

        // Stocker en session pour vérifier au callback
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_CODE_VERIFIER, codeVerifier);
        session.setAttribute(SESSION_STATE, state);

        String authEndpoint = keycloakUrl
                + "/realms/" + realm
                + "/protocol/openid-connect/auth";

        return authEndpoint
                + "?response_type=code"
                + "&client_id=" + clientId
                + "&redirect_uri=" + redirectUri
                + "&scope=openid+profile+email+roles"
                + "&state=" + state
                + "&code_challenge=" + codeChallenge
                + "&code_challenge_method=S256";
    }

    // ─── 2. Callback : échange code → tokens ─────────────────────────────

    public void handleCallback(
            String code,
            String state,
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        HttpSession session = request.getSession(false);

        // Vérification state (protection CSRF)
        if (session == null
                || !state.equals(session.getAttribute(SESSION_STATE))) {
            log.warn("State invalide dans le callback OAuth2");
            response.sendRedirect(frontendUrl + "/login?error=invalid_state");
            return;
        }

        String codeVerifier = (String) session.getAttribute(SESSION_CODE_VERIFIER);

        // Échange du code contre les tokens
        Map<String, Object> tokens = exchangeCodeForTokens(code, codeVerifier);
        if (tokens == null) {
            response.sendRedirect(frontendUrl + "/login?error=token_exchange_failed");
            return;
        }

        // Extraire les infos utilisateur du id_token
        Map<String, Object> userInfo = extractUserInfo(tokens);

        // Stocker en session Redis (les tokens ne quittent jamais le serveur)
        session.removeAttribute(SESSION_CODE_VERIFIER);
        session.removeAttribute(SESSION_STATE);
        session.setAttribute(SESSION_ACCESS_TOKEN,  tokens.get("access_token"));
        session.setAttribute(SESSION_REFRESH_TOKEN, tokens.get("refresh_token"));
        session.setAttribute(SESSION_USER_INFO,     userInfo);

        log.info("Utilisateur connecté: {}", userInfo.get("preferred_username"));

        // Rediriger Angular vers la page d'accueil
        response.sendRedirect(frontendUrl + "/dashboard");
    }

    // ─── 3. /me : infos utilisateur depuis la session ────────────────────

    public Map<String, Object> getUserInfo(HttpSession session) {
        if (session == null) return null;

        @SuppressWarnings("unchecked")
        Map<String, Object> userInfo =
                (Map<String, Object>) session.getAttribute(SESSION_USER_INFO);

        return userInfo;
    }

    // ─── 4. Logout ────────────────────────────────────────────────────────

    public void logout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            String refreshToken = (String) session.getAttribute(SESSION_REFRESH_TOKEN);
            if (refreshToken != null) {
                revokeToken(refreshToken); // révoque sans redirect Keycloak
            }
            session.invalidate();
        }
        log.info("Utilisateur déconnecté");
        // Pas de sendRedirect → Angular gère la navigation
    }

    // ─── Échange code → tokens (appel HTTP vers Keycloak) ────────────────

    @SuppressWarnings("unchecked")
    private Map<String, Object> exchangeCodeForTokens(
            String code,
            String codeVerifier
    ) {
        String tokenEndpoint = keycloakUrl
                + "/realms/" + realm
                + "/protocol/openid-connect/token";

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type",    "authorization_code");
        formData.add("client_id",     clientId);
        formData.add("client_secret", clientSecret);
        formData.add("code",          code);
        formData.add("redirect_uri",  redirectUri);
        formData.add("code_verifier", codeVerifier);

        try {
            return webClient.post()
                    .uri(tokenEndpoint)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Erreur échange code → tokens: {}", e.getMessage());
            return null;
        }
    }

    // ─── Révoquer le refresh token dans Keycloak ─────────────────────────

    private void revokeToken(String refreshToken) {
        String revokeEndpoint = keycloakUrl
                + "/realms/" + realm
                + "/protocol/openid-connect/revoke";

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("token",         refreshToken);
        formData.add("token_type_hint", "refresh_token");
        formData.add("client_id",     clientId);
        formData.add("client_secret", clientSecret);

        try {
            webClient.post()
                    .uri(revokeEndpoint)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            log.debug("Refresh token révoqué");
        } catch (Exception e) {
            log.warn("Impossible de révoquer le token: {}", e.getMessage());
        }
    }

    // ─── Extraire les infos utilisateur du id_token JWT ──────────────────

    @SuppressWarnings("unchecked")
    private Map<String, Object> extractUserInfo(Map<String, Object> tokens) {
        // Décoder le id_token (JWT) sans vérification de signature
        // (Keycloak vient de nous l'envoyer directement — c'est sûr)
        String idToken = (String) tokens.get("id_token");
        if (idToken == null) return Map.of();

        String[] parts   = idToken.split("\\.");
        if (parts.length < 2) return Map.of();

        String payload   = new String(
                Base64.getUrlDecoder().decode(parts[1]),
                StandardCharsets.UTF_8
        );

        // Parser manuellement les claims utiles
        // (Jackson est déjà dans le classpath via spring-boot-starter-web)
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper =
                    new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> claims = mapper.readValue(payload, Map.class);

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("sub",                claims.get("sub"));
            userInfo.put("preferred_username", claims.get("preferred_username"));
            userInfo.put("email",              claims.get("email"));
            userInfo.put("groups",             claims.getOrDefault("groups", List.of()));
            userInfo.put("tenant_id",          claims.get("tenant_id"));

            // Extraire les rôles depuis realm_access
            Map<String, Object> realmAccess =
                    (Map<String, Object>) claims.get("realm_access");
            if (realmAccess != null) {
                userInfo.put("roles", realmAccess.getOrDefault("roles", List.of()));
            } else {
                userInfo.put("roles", List.of());
            }

            return userInfo;

        } catch (Exception e) {
            log.error("Erreur parsing id_token: {}", e.getMessage());
            return Map.of();
        }
    }

    // ─── PKCE helpers ─────────────────────────────────────────────────────

    private String generateCodeVerifier() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String generateCodeChallenge(String codeVerifier) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    codeVerifier.getBytes(StandardCharsets.US_ASCII)
            );
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Erreur génération PKCE challenge", e);
        }
    }

    private String generateState() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}