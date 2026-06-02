package net.isicod.erp.authuserservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * KeycloakSyncService — synchronisation BD → Keycloak
 *
 * IMPORTANT : La source de vérité est la BD (pas Keycloak).
 * Ce service pousse les changements de la BD vers KC.
 * Il ne lit JAMAIS KC pour mettre à jour la BD.
 *
 * Les opérations de sync sont déléguées à KeycloakAdminService.
 * Ce service orchestre les appels métier complexes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakSyncService {

    private final KeycloakAdminService keycloakAdminService;

    /**
     * Sync profil standard → groupe KC
     * Appelé quand un rôle est ajouté/retiré d'un profil standard
     */
    public void syncProfilToGroup(
            String keycloakGroupId,
            String clientId,
            String roleName,
            boolean add) {
        try {
            if (add) {
                keycloakAdminService.assignClientRoleToGroup(
                        keycloakGroupId, clientId, roleName);
                log.debug("Sync KC: rôle '{}' ajouté au groupe '{}'",
                        roleName, keycloakGroupId);
            } else {
                keycloakAdminService.removeClientRoleFromGroup(
                        keycloakGroupId, clientId, roleName);
                log.debug("Sync KC: rôle '{}' retiré du groupe '{}'",
                        roleName, keycloakGroupId);
            }
        } catch (Exception e) {
            log.error("Erreur sync KC groupe '{}' rôle '{}': {}",
                    keycloakGroupId, roleName, e.getMessage());
            throw e;
        }
    }

    /**
     * Sync utilisateur → groupe KC
     * Appelé lors d'une affectation ou retrait de profil
     */
    public void syncUserToGroup(
            String keycloakUserId,
            String keycloakGroupId,
            boolean add) {
        try {
            if (add) {
                keycloakAdminService.addUserToGroup(keycloakUserId, keycloakGroupId);
                log.debug("Sync KC: user '{}' ajouté au groupe '{}'",
                        keycloakUserId, keycloakGroupId);
            } else {
                keycloakAdminService.removeUserFromGroup(keycloakUserId, keycloakGroupId);
                log.debug("Sync KC: user '{}' retiré du groupe '{}'",
                        keycloakUserId, keycloakGroupId);
            }
        } catch (Exception e) {
            log.error("Erreur sync KC user '{}' groupe '{}': {}",
                    keycloakUserId, keycloakGroupId, e.getMessage());
            throw e;
        }
    }
}