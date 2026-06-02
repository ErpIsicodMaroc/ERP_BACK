package net.isicod.erp.authuserservice.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.authuserservice.dto.request.CreateUtilisateurInterneRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUtilisateurAdminRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUtilisateurSelfRequest;
import net.isicod.erp.authuserservice.dto.response.UtilisateurResponse;
import net.isicod.erp.authuserservice.entity.*;
import net.isicod.erp.authuserservice.entity.enums.StatutAffectation;
import net.isicod.erp.authuserservice.entity.enums.TypeUtilisateur;
import net.isicod.erp.authuserservice.mapper.UtilisateurMapper;
import net.isicod.erp.authuserservice.repository.DepartementRepository;
import net.isicod.erp.authuserservice.repository.TenantRepository;
import net.isicod.erp.authuserservice.repository.UtilisateurRepository;
import net.isicod.erp.authuserservice.service.KeycloakAdminService;
import net.isicod.erp.authuserservice.service.UtilisateurInterneService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UtilisateurInterneServiceImpl implements UtilisateurInterneService {

    private final UtilisateurRepository utilisateurRepository;
    private final DepartementRepository departementRepository;
    private final TenantRepository tenantRepository;
    private final UtilisateurMapper utilisateurMapper;
    private final KeycloakAdminService keycloakAdminService;

    @Override
    @Transactional
    public UtilisateurResponse creerInterne(
            CreateUtilisateurInterneRequest request) {

        Jwt jwt = getJwt();
        UUID tenantId = UUID.fromString(jwt.getClaimAsString("tenant_id"));
        String acteurKeycloakId = jwt.getSubject();

        if (utilisateurRepository.existsByEmailAndTenant_IdAndDeletedFalse(
                request.getEmail().toLowerCase().trim(), tenantId)) {
            throw new IllegalArgumentException(
                    "Un utilisateur avec cet email existe déjà");
        }

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new EntityNotFoundException("Tenant introuvable"));

        Departement departement = departementRepository
                .findByIdAndDeletedFalse(request.getDepartementId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Département introuvable"));

        if (!isSuperAdmin()) {
            verifierPerimetre(acteurKeycloakId, departement.getId(), tenantId);
        }

        Utilisateur utilisateur = utilisateurMapper.toEntity(request);
        utilisateur.setType(TypeUtilisateur.INTERNE);
        utilisateur.setTenant(tenant);
        utilisateur.setDepartement(departement);
        utilisateur.setEstEmploye(false);
        utilisateur.setDateDebutAttenteRH(LocalDateTime.now());

        String keycloakId = keycloakAdminService.createUser(request);
        utilisateur.setKeycloakId(keycloakId);

        try {
            utilisateurRepository.save(utilisateur);
        } catch (Exception e) {
            keycloakAdminService.deleteUser(keycloakId);
            throw new IllegalStateException(
                    "Erreur lors de la création de l'utilisateur");
        }

        try {
            keycloakAdminService.sendActivationEmail(keycloakId);
        } catch (Exception e) {
            log.warn("Email activation non envoyé pour: {}", keycloakId);
        }

        log.info("INTERNE créé: {} dans: {} par: {}",
                utilisateur.getEmail(), departement.getLibelle(), acteurKeycloakId);

        return utilisateurMapper.toResponse(utilisateur);
    }

    // ── Modifier par admin/manager ────────────────────────────────────────
    /**
     * Admin/Manager modifie : nom, prenom, profilePictureUrl, statut, departement
     * Super Admin → peut modifier n'importe quel user
     * Manager     → peut modifier seulement dans son périmètre
     */
    @Override
    @Transactional
    public UtilisateurResponse modifierParAdmin(
            UUID userId,
            UpdateUtilisateurAdminRequest request) {

        UUID tenantId = getTenantId();
        String acteurKeycloakId = getJwt().getSubject();

        // 1. Récupérer le user
        Utilisateur utilisateur = getUtilisateurOuErreur(userId, tenantId);

        // 2. Vérifier périmètre si manager
        if (!isSuperAdmin()) {
            verifierPerimetre(
                    acteurKeycloakId,
                    utilisateur.getDepartement().getId(),
                    tenantId
            );
        }

        // 3. Mettre à jour département si fourni
        if (request.getDepartementId() != null) {
            Departement nouveauDept = departementRepository
                    .findByIdAndDeletedFalse(request.getDepartementId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Département introuvable"));

            // Vérifier périmètre du nouveau département si manager
            if (!isSuperAdmin()) {
                verifierPerimetre(
                        acteurKeycloakId,
                        nouveauDept.getId(),
                        tenantId
                );
            }

            utilisateur.setDepartement(nouveauDept);
        }

        // 4. Mettre à jour via mapper
        utilisateurMapper.updateEntityByAdmin(request, utilisateur);

        // 5. Sync Keycloak si nom/prenom changé
        if (request.getNom() != null || request.getPrenom() != null) {
            keycloakAdminService.updateUser(
                    utilisateur.getNom(),
                    utilisateur.getPrenom(),
                    utilisateur.getKeycloakId()
            );
        }

        // 6. Sync Keycloak si statut changé
        if (request.getStatut() != null) {
            switch (request.getStatut()) {
                case SUSPENDU, BLOQUE ->
                        keycloakAdminService.disableUser(utilisateur.getKeycloakId());
                case ACTIF ->
                        keycloakAdminService.enableUser(utilisateur.getKeycloakId());
                default -> {}
            }
        }

        // 7. Sauvegarder
        utilisateurRepository.save(utilisateur);

        log.info("User {} modifié par admin: {}", userId, acteurKeycloakId);
        return utilisateurMapper.toResponse(utilisateur);
    }

    // ── Modifier par user lui-même ────────────────────────────────────────
    /**
     * User modifie ses propres infos : nom, prenom, profilePictureUrl, actif
     * Récupère son keycloakId depuis le token → pas besoin d'ID dans l'URL
     */
    @Override
    @Transactional
    public UtilisateurResponse modifierParSelf(
            UpdateUtilisateurSelfRequest request) {

        Jwt jwt = getJwt();
        String keycloakId = jwt.getSubject();
        UUID tenantId = getTenantId();

        // 1. Récupérer le user depuis son keycloakId
        Utilisateur utilisateur = utilisateurRepository
                .findByKeycloakIdAndDeletedFalse(keycloakId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Utilisateur introuvable"));

        // 2. Mettre à jour via mapper
        utilisateurMapper.updateEntityBySelf(request, utilisateur);

        // 3. Sync Keycloak si nom/prenom changé
        if (request.getNom() != null || request.getPrenom() != null) {
            keycloakAdminService.updateUser(
                    utilisateur.getNom(),
                    utilisateur.getPrenom(),
                    utilisateur.getKeycloakId()
            );
        }

        // 4. Sauvegarder
        utilisateurRepository.save(utilisateur);

        log.info("User {} a modifié son profil", keycloakId);
        return utilisateurMapper.toResponse(utilisateur);
    }

    @Override
    public UtilisateurResponse consulter(UUID userId) {
        UUID tenantId = getTenantId();
        Utilisateur utilisateur = getUtilisateurOuErreur(userId, tenantId);

        if (!isSuperAdmin()) {
            verifierPerimetre(
                    getJwt().getSubject(),
                    utilisateur.getDepartement().getId(),
                    tenantId);
        }

        return utilisateurMapper.toResponse(utilisateur);
    }

    @Override
    public List<UtilisateurResponse> listerTous() {
        UUID tenantId = getTenantId();
        return utilisateurRepository
                .findAllByTenant_IdAndDeletedFalse(tenantId)
                .stream()
                .map(utilisateurMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<UtilisateurResponse> listerParDepartement(UUID departementId) {
        UUID tenantId = getTenantId();

        Departement departement = departementRepository
                .findByIdAndDeletedFalse(departementId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Département introuvable"));

        if (!isSuperAdmin()) {
            verifierPerimetre(
                    getJwt().getSubject(),
                    departement.getId(),
                    tenantId);
        }

        return utilisateurRepository
                .findAllByDepartement_IdAndTenant_IdAndDeletedFalse(
                        departementId, tenantId)
                .stream()
                .map(utilisateurMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<UtilisateurResponse> listerAttenteRH() {
        UUID tenantId = getTenantId();

        List<Utilisateur> users = utilisateurRepository
                .findAllByTypeAndEstEmployeFalseAndTenant_IdAndDeletedFalse(
                        TypeUtilisateur.INTERNE, tenantId);

        if (!isSuperAdmin()) {
            Set<UUID> departementsManager = getDepartementsAdministres(
                    getJwt().getSubject(), tenantId);

            users = users.stream()
                    .filter(u -> u.getDepartement() != null &&
                            departementsManager.contains(u.getDepartement().getId()))
                    .collect(Collectors.toList());
        }

        return users.stream()
                .map(utilisateurMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void supprimer(UUID userId) {
        UUID tenantId = getTenantId();
        String acteurKeycloakId = getJwt().getSubject();
        Utilisateur utilisateur = getUtilisateurOuErreur(userId, tenantId);

        if (!isSuperAdmin()) {
            verifierPerimetre(
                    acteurKeycloakId,
                    utilisateur.getDepartement().getId(),
                    tenantId);
        }

        keycloakAdminService.disableUser(utilisateur.getKeycloakId());
        utilisateur.softDelete(acteurKeycloakId);
        utilisateurRepository.save(utilisateur);

        log.info("User supprimé: {} par: {}", userId, acteurKeycloakId);
    }

    @Override
    @Transactional
    public UtilisateurResponse restaurer(UUID userId) {
        UUID tenantId = getTenantId();

        Utilisateur utilisateur = utilisateurRepository.findById(userId)
                .filter(u -> u.getTenant().getId().equals(tenantId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Utilisateur introuvable"));

        if (!isSuperAdmin()) {
            verifierPerimetre(
                    getJwt().getSubject(),
                    utilisateur.getDepartement().getId(),
                    tenantId);
        }

        utilisateur.restore();
        keycloakAdminService.enableUser(utilisateur.getKeycloakId());
        utilisateurRepository.save(utilisateur);

        log.info("User restauré: {}", userId);
        return utilisateurMapper.toResponse(utilisateur);
    }

    @Override
    public void renvoyerEmailActivation(UUID userId) {
        UUID tenantId = getTenantId();
        Utilisateur utilisateur = getUtilisateurOuErreur(userId, tenantId);

        if (!isSuperAdmin()) {
            verifierPerimetre(
                    getJwt().getSubject(),
                    utilisateur.getDepartement().getId(),
                    tenantId);
        }

        keycloakAdminService.sendActivationEmail(utilisateur.getKeycloakId());
        log.info("Email activation renvoyé pour: {}", userId);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private void verifierPerimetre(
            String acteurKeycloakId,
            UUID departementId,
            UUID tenantId) {

        Set<UUID> departementsManager =
                getDepartementsAdministres(acteurKeycloakId, tenantId);

        if (!departementsManager.contains(departementId)) {
            throw new AccessDeniedException("Département hors périmètre");
        }
    }

    private Set<UUID> getDepartementsAdministres(
            String keycloakId,
            UUID tenantId) {

        Utilisateur acteur = utilisateurRepository
                .findByKeycloakIdAndDeletedFalse(keycloakId)
                .orElseThrow(() -> new EntityNotFoundException("Acteur introuvable"));

        return acteur.getAffectations().stream()
                .filter(a -> StatutAffectation.ACTIF.equals(a.getStatut()))
                .flatMap(a -> a.getProfilStandard().getContenus().stream())
                .map(Contenir::getRole)
                .filter(Role::getAdministration)
                .map(r -> r.getDepartement().getId())
                .collect(Collectors.toSet());
    }

    private boolean isSuperAdmin() {
        return SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private Utilisateur getUtilisateurOuErreur(UUID userId, UUID tenantId) {
        return utilisateurRepository.findByIdAndDeletedFalse(userId)
                .filter(u -> u.getTenant().getId().equals(tenantId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Utilisateur introuvable"));
    }

    private Jwt getJwt() {
        return (Jwt) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
    }

    private UUID getTenantId() {
        return UUID.fromString(
                getJwt().getClaimAsString("tenant_id"));
    }
}