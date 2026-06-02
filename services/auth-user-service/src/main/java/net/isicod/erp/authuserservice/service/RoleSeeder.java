package net.isicod.erp.authuserservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.authuserservice.config.RolesConfigProperties;
import net.isicod.erp.authuserservice.entity.Departement;
import net.isicod.erp.authuserservice.entity.Role;
import net.isicod.erp.authuserservice.repository.DepartementRepository;
import net.isicod.erp.authuserservice.repository.RoleRepository;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleSeeder {

    private final RoleRepository roleRepository;
    private final DepartementRepository departementRepository;
    private final Keycloak keycloakAdmin;
    private final RolesConfigProperties rolesConfig;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        log.info("=== RoleSeeder démarrage ===");

        if (rolesConfig.getRoles() == null || rolesConfig.getRoles().isEmpty()) {
            log.warn("Aucun rôle défini dans roles-config.yml");
            return;
        }

        // Récupérer département transverse — inséré par Liquibase
        Departement transverse = departementRepository
                .findByLibelle("TRANSVERSE")
                .orElseThrow(() -> new RuntimeException(
                        "Département transverse introuvable — vérifier Liquibase data"));

        // Récupérer UUID du client KC
        String clientUuid = getClientUuid();

        int created = 0;
        int skipped = 0;

        for (RolesConfigProperties.RoleConfig config : rolesConfig.getRoles()) {
            try {
                // 1. Créer dans KC si absent
                boolean kcCreated = seedKeycloak(config, clientUuid);

                // 2. Créer en BD si absent
                boolean bdCreated = seedBD(config, transverse, clientUuid);

                if (bdCreated) created++;
                else skipped++;

            } catch (Exception e) {
                log.error("Erreur seed rôle '{}': {}",
                        config.getCode(), e.getMessage());
            }
        }

        log.info("=== RoleSeeder terminé — créés: {} / ignorés: {} ===",
                created, skipped);
    }

    // ── Seed Keycloak ─────────────────────────────────────────────────

    private boolean seedKeycloak(
            RolesConfigProperties.RoleConfig config,
            String clientUuid) {
        try {
            boolean exists = keycloakAdmin.realm(realm)
                    .clients().get(clientUuid)
                    .roles().list()
                    .stream()
                    .anyMatch(r -> r.getName().equals(config.getCode()));

            if (!exists) {
                RoleRepresentation role = new RoleRepresentation();
                role.setName(config.getCode());
                role.setDescription(config.getDescription());
                keycloakAdmin.realm(realm)
                        .clients().get(clientUuid)
                        .roles().create(role);
                log.debug("KC rôle créé: {}", config.getCode());
                return true;
            }
            return false;
        } catch (Exception e) {
            log.warn("Impossible de créer rôle KC '{}': {}",
                    config.getCode(), e.getMessage());
            return false;
        }
    }

    // ── Seed BD ───────────────────────────────────────────────────────

    private boolean seedBD(
            RolesConfigProperties.RoleConfig config,
            Departement transverse,
            String clientUuid) {

        if (roleRepository.existsByCode(config.getCode())) {
            log.debug("BD rôle déjà existant: {}", config.getCode());
            return false;
        }

        // Récupérer keycloakRoleId depuis KC
        String keycloakRoleId = getKeycloakRoleId(config.getCode(), clientUuid);

        Role role = Role.builder()
                .code(config.getCode())
                .label(config.getCode())
                .description(config.getDescription())
                .portee(config.getPortee())
                .departement(transverse)
                .sensible(config.isSensible())
                .administration(config.isAdministration())
                .keycloakRoleId(keycloakRoleId)
                .build();

        roleRepository.save(role);
        log.debug("BD rôle créé: {}", config.getCode());
        return true;
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private String getKeycloakRoleId(String roleCode, String clientUuid) {
        try {
            return keycloakAdmin.realm(realm)
                    .clients().get(clientUuid)
                    .roles().get(roleCode)
                    .toRepresentation()
                    .getId();
        } catch (Exception e) {
            log.warn("keycloakRoleId non récupéré pour: {}", roleCode);
            return null;
        }
    }

    private String getClientUuid() {
        return keycloakAdmin.realm(realm)
                .clients()
                .findByClientId(clientId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "Client KC introuvable: " + clientId))
                .getId();
    }
}