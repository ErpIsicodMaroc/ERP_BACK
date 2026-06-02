package ma.erp.commons.repository;

import ma.erp.commons.entity.BaseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository de base pour toutes les entités.
 * Fournit les méthodes CRUD de base avec support du soft delete.
 */
@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity> 
        extends JpaRepository<T, UUID>, JpaSpecificationExecutor<T> {

    /**
     * Trouve toutes les entités non supprimées.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.deleted = false")
    List<T> findAllActive();

    /**
     * Trouve toutes les entités non supprimées avec pagination.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.deleted = false")
    Page<T> findAllActive(Pageable pageable);

    /**
     * Trouve une entité non supprimée par son ID.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.id = :id AND e.deleted = false")
    Optional<T> findByIdActive(UUID id);

    /**
     * Trouve toutes les entités supprimées.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.deleted = true")
    List<T> findAllDeleted();

    /**
     * Compte le nombre d'entités non supprimées.
     */
    @Query("SELECT COUNT(e) FROM #{#entityName} e WHERE e.deleted = false")
    long countActive();

    /**
     * Vérifie si une entité existe et n'est pas supprimée.
     */
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM #{#entityName} e WHERE e.id = :id AND e.deleted = false")
    boolean existsByIdActive(UUID id);
}
