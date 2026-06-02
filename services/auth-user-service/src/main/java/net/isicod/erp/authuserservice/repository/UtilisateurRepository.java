package net.isicod.erp.authuserservice.repository;

import ma.erp.commons.repository.BaseRepository;
import net.isicod.erp.authuserservice.entity.Utilisateur;
import net.isicod.erp.authuserservice.entity.enums.TypeUtilisateur;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UtilisateurRepository extends BaseRepository<Utilisateur> {

    // ── Recherche par ID ──────────────────────────────────────────────────

    Optional<Utilisateur> findByIdAndDeletedFalse(UUID id);

    // ── Recherche par email ───────────────────────────────────────────────

    Optional<Utilisateur> findByEmailAndTenant_IdAndDeletedFalse(
            String email, UUID tenantId);

    boolean existsByEmailAndTenant_IdAndDeletedFalse(
            String email, UUID tenantId);

    // ── Recherche par Keycloak ID ─────────────────────────────────────────

    Optional<Utilisateur> findByKeycloakIdAndDeletedFalse(String keycloakId);

    // ── Lister par tenant ─────────────────────────────────────────────────

    List<Utilisateur> findAllByTenant_IdAndDeletedFalse(UUID tenantId);

    // ── Lister par département ────────────────────────────────────────────

    List<Utilisateur> findAllByDepartement_IdAndTenant_IdAndDeletedFalse(
            UUID departementId, UUID tenantId);

    // ── Lister INTERNE en attente RH ──────────────────────────────────────

    List<Utilisateur> findAllByTypeAndEstEmployeFalseAndTenant_IdAndDeletedFalse(
            TypeUtilisateur type, UUID tenantId);

    // ── Lister supprimés ──────────────────────────────────────────────────

    List<Utilisateur> findByDeletedTrueAndTenant_Id(UUID tenantId);
}