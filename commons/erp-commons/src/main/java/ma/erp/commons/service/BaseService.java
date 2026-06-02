package ma.erp.commons.service;

import ma.erp.commons.dto.PageRequestDTO;
import ma.erp.commons.dto.PageResponseDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interface de service de base pour toutes les entités.
 * Définit les opérations CRUD standardisées.
 */
public interface BaseService<DTO> {

    /**
     * Crée une nouvelle entité.
     */
    DTO create(DTO dto);

    /**
     * Met à jour une entité existante.
     */
    DTO update(UUID id, DTO dto);

    /**
     * Supprime une entité (soft delete).
     */
    void delete(UUID id);

    /**
     * Supprime définitivement une entité (hard delete).
     */
    void hardDelete(UUID id);

    /**
     * Restaure une entité supprimée.
     */
    DTO restore(UUID id);

    /**
     * Trouve une entité par son ID.
     */
    Optional<DTO> findById(UUID id);

    /**
     * Trouve une entité par son ID ou lance une exception.
     */
    DTO findByIdOrThrow(UUID id);

    /**
     * Trouve toutes les entités.
     */
    List<DTO> findAll();

    /**
     * Trouve toutes les entités avec pagination.
     */
    PageResponseDTO<DTO> findAll(PageRequestDTO pageRequest);

    /**
     * Compte le nombre total d'entités actives.
     */
    long count();

    /**
     * Vérifie si une entité existe.
     */
    boolean exists(UUID id);
}
