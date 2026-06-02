package ma.erp.commons.service;

import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.dto.PageRequestDTO;
import ma.erp.commons.dto.PageResponseDTO;
import ma.erp.commons.entity.BaseEntity;
import ma.erp.commons.entity.SoftDeleteEntity;
import ma.erp.commons.exception.ResourceNotFoundException;
import ma.erp.commons.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implémentation abstraite du service de base.
 * Fournit les opérations CRUD communes pour toutes les entités.
 *
 * @param <E> Type de l'entité
 * @param <D> Type du DTO
 * @param <R> Type du repository
 */
@Slf4j
@Transactional
public abstract class AbstractBaseService<E extends SoftDeleteEntity, D, R extends BaseRepository<E>>
        implements BaseService<D> {

    protected final R repository;

    protected AbstractBaseService(R repository) {
        this.repository = repository;
    }

    /**
     * Convertit un DTO en entité.
     * Doit être implémenté par les classes filles.
     */
    protected abstract E toEntity(D dto);

    /**
     * Convertit une entité en DTO.
     * Doit être implémenté par les classes filles.
     */
    protected abstract D toDto(E entity);

    /**
     * Retourne le nom de l'entité pour les messages d'erreur.
     */
    protected abstract String getEntityName();

    @Override
    public D create(D dto) {
        log.debug("Création d'une nouvelle entité {}", getEntityName());
        E entity = toEntity(dto);
        E savedEntity = repository.save(entity);
        log.info("{} créé avec l'ID: {}", getEntityName(), savedEntity.getId());
        return toDto(savedEntity);
    }

    @Override
    public D update(UUID id, D dto) {
        log.debug("Mise à jour de {} avec l'ID: {}", getEntityName(), id);
        E existingEntity = repository.findByIdActive(id)
            .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), id));
        
        E updatedEntity = toEntity(dto);
        updatedEntity.setId(existingEntity.getId());
        updatedEntity.setCreatedAt(existingEntity.getCreatedAt());
        updatedEntity.setCreatedBy(existingEntity.getCreatedBy());
        updatedEntity.setVersion(existingEntity.getVersion());
        
        E savedEntity = repository.save(updatedEntity);
        log.info("{} mis à jour avec l'ID: {}", getEntityName(), id);
        return toDto(savedEntity);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Suppression (soft) de {} avec l'ID: {}", getEntityName(), id);
        E entity = repository.findByIdActive(id)
            .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), id));
        
        entity.softDelete(getCurrentUser());
        repository.save(entity);
        log.info("{} supprimé (soft) avec l'ID: {}", getEntityName(), id);
    }

    @Override
    public void hardDelete(UUID id) {
        log.debug("Suppression définitive de {} avec l'ID: {}", getEntityName(), id);
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(getEntityName(), id);
        }
        repository.deleteById(id);
        log.warn("{} supprimé définitivement avec l'ID: {}", getEntityName(), id);
    }

    @Override
    public D restore(UUID id) {
        log.debug("Restauration de {} avec l'ID: {}", getEntityName(), id);
        E entity = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), id));
        
        if (!entity.isDeleted()) {
            log.warn("{} avec l'ID {} n'est pas supprimé", getEntityName(), id);
        }
        
        entity.restore();
        E restoredEntity = repository.save(entity);
        log.info("{} restauré avec l'ID: {}", getEntityName(), id);
        return toDto(restoredEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<D> findById(UUID id) {
        log.debug("Recherche de {} avec l'ID: {}", getEntityName(), id);
        return repository.findByIdActive(id)
            .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public D findByIdOrThrow(UUID id) {
        return findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<D> findAll() {
        log.debug("Récupération de tous les {}", getEntityName());
        return repository.findAllActive().stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<D> findAll(PageRequestDTO pageRequest) {
        log.debug("Récupération de {} avec pagination: page={}, size={}", 
            getEntityName(), pageRequest.getPage(), pageRequest.getSize());
        
        Page<E> page = repository.findAllActive(pageRequest.toPageable());
        List<D> dtos = page.getContent().stream()
            .map(this::toDto)
            .collect(Collectors.toList());
        
        return PageResponseDTO.<D>builder()
            .content(dtos)
            .page(page.getNumber())
            .size(page.getSize())
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .first(page.isFirst())
            .last(page.isLast())
            .empty(page.isEmpty())
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return repository.countActive();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(UUID id) {
        return repository.existsByIdActive(id);
    }

    /**
     * Retourne l'utilisateur courant pour l'audit.
     * À surcharger dans les implémentations pour récupérer l'utilisateur du contexte de sécurité.
     */
    protected String getCurrentUser() {
        // Par défaut, retourne "system"
        // À surcharger dans les services pour utiliser SecurityContextHolder
        return "system";
    }
}
