package net.isicod.erp.authuserservice.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.authuserservice.service.AuthBffService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthBffService authBffService;

    /**
     * ① Angular appelle /login → on redirige vers Keycloak avec PKCE
     */
    @GetMapping("/login")
    public void login(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String redirectUrl = authBffService.buildPkceAuthorizationUrl(request);
        response.sendRedirect(redirectUrl);
    }

    /**
     * ② Keycloak redirige ici avec le code → on échange contre les tokens
     *    On stocke en session Redis, on renvoie un cookie opaque
     */
    @GetMapping("/callback")
    public void callback(
            @RequestParam String code,
            @RequestParam String state,
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        authBffService.handleCallback(code, state, request, response);
    }

    /**
     * ③ Angular appelle /me → on retourne les infos de la session
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> userInfo = authBffService.getUserInfo(session);
        if (userInfo == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(userInfo);
    }

    /**
     * ④ Logout → invalide la session + logout Keycloak
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        authBffService.logout(request, response);
        return ResponseEntity.noContent().build(); // 204 — Angular gère la redirection
    }

    @GetMapping("/token")
    public ResponseEntity<Map<String, String>> getToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return ResponseEntity.status(401).build();

        String accessToken = (String) session.getAttribute("access_token");
        if (accessToken == null) return ResponseEntity.status(401).build();

        return ResponseEntity.ok(Map.of("access_token", accessToken));
    }
}