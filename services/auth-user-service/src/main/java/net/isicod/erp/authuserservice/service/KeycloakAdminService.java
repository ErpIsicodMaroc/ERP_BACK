package net.isicod.erp.authuserservice.service;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.authuserservice.dto.request.CreateUtilisateurInterneRequest;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.GroupResource;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakAdminService {

    private final Keycloak keycloakAdmin;

    @Value("${keycloak.realm}")
    private String realm;

    // ─── Utilisateurs ─────────────────────────────────────────────────────

    /**
     * Crée un utilisateur dans Keycloak avec mot de passe temporaire aléatoire.
     * Retourne le keycloakId généré.
     */
    public String createUser(CreateUtilisateurInterneRequest request) {
        UserRepresentation user = buildUserRepresentation(
                request.getNom(),
                request.getPrenom(),
                request.getEmail()
        );

        try (Response response = getRealmResource().users().create(user)) {
            if (response.getStatus() == 201) {
                String location = response.getHeaderString("Location");
                String keycloakId = location.substring(
                        location.lastIndexOf("/") + 1);
                log.info("Utilisateur Keycloak créé: {}", keycloakId);
                return keycloakId;
            } else if (response.getStatus() == 409) {
                throw new IllegalArgumentException(
                        "L'email existe déjà dans Keycloak: " + request.getEmail());
            } else {
                throw new RuntimeException(
                        "Erreur création utilisateur Keycloak, status: "
                                + response.getStatus());
            }
        }
    }

    /**
     * Met à jour nom et prénom dans Keycloak.
     */
    public void updateUser(String nom, String prenom, String keycloakId) {
        UserResource userResource = getRealmResource().users().get(keycloakId);
        UserRepresentation user = userResource.toRepresentation();
        user.setFirstName(prenom);
        user.setLastName(nom);
        userResource.update(user);
        log.debug("Utilisateur Keycloak mis à jour: {}", keycloakId);
    }

    /**
     * Met à jour l'email dans Keycloak.
     * Force re-vérification email.
     */
    public void updateEmail(String email, String keycloakId) {
        UserResource userResource = getRealmResource().users().get(keycloakId);
        UserRepresentation user = userResource.toRepresentation();
        user.setEmail(email);
        user.setUsername(email);
        user.setEmailVerified(false);
        userResource.update(user);
        log.debug("Email Keycloak mis à jour pour: {}", keycloakId);
    }

    /**
     * Supprime définitivement un utilisateur de Keycloak.
     * Utilisé uniquement en rollback si la sauvegarde BD échoue.
     */
    public void deleteUser(String keycloakId) {
        getRealmResource().users().get(keycloakId).remove();
        log.debug("Utilisateur Keycloak supprimé: {}", keycloakId);
    }

    /**
     * Désactive un compte Keycloak.
     * L'utilisateur ne peut plus se connecter.
     */
    public void disableUser(String keycloakId) {
        UserResource userResource = getRealmResource().users().get(keycloakId);
        UserRepresentation user = userResource.toRepresentation();
        user.setEnabled(false);
        userResource.update(user);
        log.debug("Utilisateur Keycloak désactivé: {}", keycloakId);
    }

    /**
     * Réactive un compte Keycloak.
     * L'utilisateur peut se reconnecter.
     */
    public void enableUser(String keycloakId) {
        UserResource userResource = getRealmResource().users().get(keycloakId);
        UserRepresentation user = userResource.toRepresentation();
        user.setEnabled(true);
        userResource.update(user);
        log.debug("Utilisateur Keycloak activé: {}", keycloakId);
    }

    /**
     * Envoie un email d'activation à l'utilisateur.
     * L'utilisateur reçoit un lien pour :
     *   - définir son mot de passe (UPDATE_PASSWORD)
     *   - vérifier son email (VERIFY_EMAIL)
     */
    public void sendActivationEmail(String keycloakId) {
        getRealmResource()
                .users()
                .get(keycloakId)
                .executeActionsEmail(
                        List.of("UPDATE_PASSWORD", "VERIFY_EMAIL")
                );
        log.debug("Email d'activation envoyé à: {}", keycloakId);
    }

    // ─── Groupes (Profils Standards) ──────────────────────────────────────

    /**
     * Crée un groupe Keycloak correspondant à un ProfilStandard.
     * Retourne le keycloakGroupId généré.
     */
    public String createGroup(String groupName) {
        GroupRepresentation group = new GroupRepresentation();
        group.setName(groupName);

        try (Response response = getRealmResource().groups().add(group)) {
            if (response.getStatus() == 201) {
                String location = response.getHeaderString("Location");
                String groupId = location.substring(
                        location.lastIndexOf("/") + 1);
                log.info("Groupe Keycloak créé: {} → {}", groupName, groupId);
                return groupId;
            } else if (response.getStatus() == 409) {
                throw new IllegalArgumentException(
                        "Un groupe avec ce nom existe déjà: " + groupName);
            } else {
                throw new RuntimeException(
                        "Erreur création groupe Keycloak, status: "
                                + response.getStatus());
            }
        }
    }

    /**
     * Met à jour le nom d'un groupe Keycloak.
     */
    public void updateGroup(String keycloakGroupId, String newName) {
        GroupRepresentation group = getRealmResource()
                .groups().group(keycloakGroupId).toRepresentation();
        group.setName(newName);
        getRealmResource().groups().group(keycloakGroupId).update(group);
        log.debug("Groupe Keycloak mis à jour: {} → {}", keycloakGroupId, newName);
    }

    /**
     * Supprime un groupe Keycloak.
     */
    public void deleteGroup(String keycloakGroupId) {
        getRealmResource().groups().group(keycloakGroupId).remove();
        log.debug("Groupe Keycloak supprimé: {}", keycloakGroupId);
    }

    /**
     * Ajoute un utilisateur à un groupe Keycloak.
     * Utilisé lors de l'affectation d'un profil standard à un utilisateur.
     */
    public void addUserToGroup(String keycloakUserId, String keycloakGroupId) {
        getRealmResource().users().get(keycloakUserId).joinGroup(keycloakGroupId);
        log.debug("User {} ajouté au groupe {}", keycloakUserId, keycloakGroupId);
    }

    /**
     * Retire un utilisateur d'un groupe Keycloak.
     * Utilisé lors du retrait d'un profil standard d'un utilisateur.
     */
    public void removeUserFromGroup(String keycloakUserId, String keycloakGroupId) {
        getRealmResource().users().get(keycloakUserId).leaveGroup(keycloakGroupId);
        log.debug("User {} retiré du groupe {}", keycloakUserId, keycloakGroupId);
    }

    // ─── Client Roles sur les groupes ─────────────────────────────────────

    /**
     * Assigne un client role à un groupe Keycloak.
     * Utilisé lors de la synchronisation profil → groupe KC.
     * ex: assigner "manageUser" de erp-rh-paie-service au groupe Responsable_RH
     */
    public void assignClientRoleToGroup(
            String keycloakGroupId,
            String clientId,
            String roleName) {
        try {
            String clientUuid = getClientUuid(clientId);
            RoleRepresentation role = getRealmResource()
                    .clients().get(clientUuid)
                    .roles().get(roleName)
                    .toRepresentation();

            getRealmResource()
                    .groups().group(keycloakGroupId)
                    .roles().clientLevel(clientUuid)
                    .add(List.of(role));

            log.debug("Rôle '{}' assigné au groupe '{}'", roleName, keycloakGroupId);
        } catch (NotFoundException e) {
            throw new RuntimeException(
                    "Rôle ou groupe introuvable: " + roleName);
        }
    }

    /**
     * Retire un client role d'un groupe Keycloak.
     * Utilisé lors du retrait d'un rôle d'un profil standard.
     */
    public void removeClientRoleFromGroup(
            String keycloakGroupId,
            String clientId,
            String roleName) {
        try {
            String clientUuid = getClientUuid(clientId);
            RoleRepresentation role = getRealmResource()
                    .clients().get(clientUuid)
                    .roles().get(roleName)
                    .toRepresentation();

            getRealmResource()
                    .groups().group(keycloakGroupId)
                    .roles().clientLevel(clientUuid)
                    .remove(List.of(role));

            log.debug("Rôle '{}' retiré du groupe '{}'", roleName, keycloakGroupId);
        } catch (NotFoundException e) {
            throw new RuntimeException(
                    "Rôle ou groupe introuvable: " + roleName);
        }
    }

    /**
     * Retourne tous les client roles d'un groupe Keycloak.
     * Utilisé pour vérifier la cohérence BD ↔ Keycloak.
     */
    public List<RoleRepresentation> getGroupClientRoles(
            String keycloakGroupId,
            String clientId) {
        String clientUuid = getClientUuid(clientId);
        return getRealmResource()
                .groups().group(keycloakGroupId)
                .roles().clientLevel(clientUuid)
                .listAll();
    }

    // ─── Helpers privés ───────────────────────────────────────────────────

    private RealmResource getRealmResource() {
        return keycloakAdmin.realm(realm);
    }

    private String getClientUuid(String clientId) {
        return getRealmResource()
                .clients()
                .findByClientId(clientId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "Client Keycloak introuvable: " + clientId))
                .getId();
    }

    private UserRepresentation buildUserRepresentation(
            String nom,
            String prenom,
            String email) {

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(UUID.randomUUID().toString());
        credential.setTemporary(true);

        UserRepresentation user = new UserRepresentation();
        user.setUsername(email);
        user.setEmail(email);
        user.setFirstName(prenom);
        user.setLastName(nom);
        user.setEnabled(true);
        user.setEmailVerified(false);
        user.setCredentials(Collections.singletonList(credential));
        return user;
    }

    private boolean isSystemRole(String roleName) {
        return roleName == null
                || roleName.startsWith("uma_")
                || roleName.startsWith("offline_")
                || roleName.startsWith("default-roles");
    }
}