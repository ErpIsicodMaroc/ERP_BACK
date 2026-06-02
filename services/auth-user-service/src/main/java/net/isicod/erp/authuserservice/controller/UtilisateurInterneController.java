package net.isicod.erp.authuserservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.authuserservice.dto.request.CreateUtilisateurInterneRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUtilisateurAdminRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUtilisateurSelfRequest;
import net.isicod.erp.authuserservice.dto.response.UtilisateurResponse;
import net.isicod.erp.authuserservice.service.UtilisateurInterneService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurInterneController {

    private final UtilisateurInterneService utilisateurInterneService;

    // ── Créer INTERNE ─────────────────────────────────────────────────────
    /**
     * Super Admin → peut créer dans n'importe quel département
     * Manager     → peut créer seulement dans son périmètre
     * Les deux ont manageUser → @PreAuthorize commun
     */
    @PostMapping("/interne")
    @PreAuthorize("hasAuthority('manageUser')")
    public ResponseEntity<UtilisateurResponse> creerInterne(
            @Valid @RequestBody CreateUtilisateurInterneRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(utilisateurInterneService.creerInterne(request));
    }

    // ── Modifier par admin/manager ────────────────────────────────────────
    /**
     * PUT /utilisateurs/{userId}
     * Admin/Manager modifie : nom, prenom, profilePictureUrl, statut, departement
     * Super Admin → pas de restriction
     * Manager     → vérifie périmètre dans le service
     */
    @PutMapping("/{userId}")
    @PreAuthorize("hasAuthority('manageUser')")
    public ResponseEntity<UtilisateurResponse> modifierParAdmin(
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUtilisateurAdminRequest request) {
        return ResponseEntity.ok(
                utilisateurInterneService.modifierParAdmin(userId, request));
    }

    // ── Modifier par user lui-même ────────────────────────────────────────
    /**
     * PUT /utilisateurs/me
     * User modifie ses propres infos : nom, prenom, profilePictureUrl, actif
     * Pas d'ID dans l'URL → keycloakId extrait du token dans le service
     * Accessible par tout utilisateur authentifié
     */
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UtilisateurResponse> modifierParSelf(
            @Valid @RequestBody UpdateUtilisateurSelfRequest request) {
        return ResponseEntity.ok(
                utilisateurInterneService.modifierParSelf(request));
    }

    // ── Consulter ─────────────────────────────────────────────────────────
    /**
     * Super Admin → voit n'importe quel user
     * Manager     → voit seulement les users de son périmètre
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('manageUser')")
    public ResponseEntity<UtilisateurResponse> consulter(
            @PathVariable UUID userId) {
        return ResponseEntity.ok(utilisateurInterneService.consulter(userId));
    }

    // ── Lister tous ───────────────────────────────────────────────────────
    /**
     * Réservé au Super Admin uniquement
     * Manager → utilise /departement/{id} à la place
     */
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<UtilisateurResponse>> listerTous() {
        return ResponseEntity.ok(utilisateurInterneService.listerTous());
    }

    // ── Lister par département ────────────────────────────────────────────
    /**
     * Super Admin → peut lister n'importe quel département
     * Manager     → peut lister seulement son périmètre
     */
    @GetMapping("/departement/{departementId}")
    @PreAuthorize("hasAuthority('manageUser')")
    public ResponseEntity<List<UtilisateurResponse>> listerParDepartement(
            @PathVariable UUID departementId) {
        return ResponseEntity.ok(
                utilisateurInterneService.listerParDepartement(departementId));
    }

    // ── Lister attente RH ─────────────────────────────────────────────────
    /**
     * Super Admin → voit tous les INTERNE en attente du tenant
     * Manager     → voit seulement ceux de son périmètre
     */
    @GetMapping("/attente-rh")
    @PreAuthorize("hasAuthority('manageUser')")
    public ResponseEntity<List<UtilisateurResponse>> listerAttenteRH() {
        return ResponseEntity.ok(utilisateurInterneService.listerAttenteRH());
    }

    // ── Supprimer ─────────────────────────────────────────────────────────
    /**
     * Super Admin → peut supprimer n'importe quel user
     * Manager     → peut supprimer seulement dans son périmètre
     */
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('manageUser')")
    public ResponseEntity<Void> supprimer(@PathVariable UUID userId) {
        utilisateurInterneService.supprimer(userId);
        return ResponseEntity.noContent().build();
    }

    // ── Restaurer ─────────────────────────────────────────────────────────
    /**
     * Super Admin → peut restaurer n'importe quel user
     * Manager     → peut restaurer seulement dans son périmètre
     */
    @PatchMapping("/{userId}/restaurer")
    @PreAuthorize("hasAuthority('manageUser')")
    public ResponseEntity<UtilisateurResponse> restaurer(
            @PathVariable UUID userId) {
        return ResponseEntity.ok(utilisateurInterneService.restaurer(userId));
    }

    // ── Renvoyer email activation ─────────────────────────────────────────
    /**
     * Super Admin → peut renvoyer pour n'importe quel user
     * Manager     → peut renvoyer seulement pour son périmètre
     */
    @PostMapping("/{userId}/activation-email")
    @PreAuthorize("hasAuthority('manageUser')")
    public ResponseEntity<Void> renvoyerEmailActivation(
            @PathVariable UUID userId) {
        utilisateurInterneService.renvoyerEmailActivation(userId);
        return ResponseEntity.ok().build();
    }
}