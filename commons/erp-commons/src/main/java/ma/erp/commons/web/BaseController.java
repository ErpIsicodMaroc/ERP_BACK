package ma.erp.commons.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.dto.ApiResponse;
import ma.erp.commons.dto.PageRequestDTO;
import ma.erp.commons.dto.PageResponseDTO;
import ma.erp.commons.service.BaseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller REST de base pour toutes les entités.
 * Fournit les endpoints CRUD standardisés avec documentation Swagger.
 *
 * @param <D> Type du DTO
 * @param <S> Type du service
 */
@Slf4j
public abstract class BaseController<D, S extends BaseService<D>> {

    protected final S service;

    protected BaseController(S service) {
        this.service = service;
    }

    /**
     * Retourne le nom de l'entité pour les messages et la documentation.
     */
    protected abstract String getEntityName();

    @PostMapping
    @Operation(summary = "Créer une nouvelle entité")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Entité créée avec succès"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Données invalides"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<ApiResponse<D>> create(
            @Valid @RequestBody D dto) {
        
        log.debug("Requête POST pour créer {}", getEntityName());
        D created = service.create(dto);
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ma.erp.commons.dto.ApiResponse.success(
                getEntityName() + " créé avec succès", 
                created
            ));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une entité existante")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Entité mise à jour avec succès"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Données invalides"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Entité non trouvée"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<ApiResponse<D>> update(
            @Parameter(description = "ID de l'entité") @PathVariable UUID id,
            @Valid @RequestBody D dto) {
        
        log.debug("Requête PUT pour mettre à jour {} avec ID: {}", getEntityName(), id);
        D updated = service.update(id, dto);
        
        return ResponseEntity.ok(
            ma.erp.commons.dto.ApiResponse.success(
                getEntityName() + " mis à jour avec succès", 
                updated
            )
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une entité (soft delete)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Entité supprimée avec succès"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Entité non trouvée"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(description = "ID de l'entité") @PathVariable UUID id) {
        
        log.debug("Requête DELETE pour supprimer {} avec ID: {}", getEntityName(), id);
        service.delete(id);
        
        return ResponseEntity.ok(
            ma.erp.commons.dto.ApiResponse.success(
                getEntityName() + " supprimé avec succès", 
                null
            )
        );
    }

    @DeleteMapping("/{id}/hard")
    @Operation(summary = "Supprimer définitivement une entité")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Entité supprimée définitivement"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Entité non trouvée"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<ApiResponse<Void>> hardDelete(
            @Parameter(description = "ID de l'entité") @PathVariable UUID id) {
        
        log.warn("Requête DELETE HARD pour supprimer définitivement {} avec ID: {}", getEntityName(), id);
        service.hardDelete(id);
        
        return ResponseEntity.ok(
            ma.erp.commons.dto.ApiResponse.success(
                getEntityName() + " supprimé définitivement", 
                null
            )
        );
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurer une entité supprimée")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Entité restaurée avec succès"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Entité non trouvée"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    public ResponseEntity<ApiResponse<D>> restore(
            @Parameter(description = "ID de l'entité") @PathVariable UUID id) {
        
        log.debug("Requête PATCH pour restaurer {} avec ID: {}", getEntityName(), id);
        D restored = service.restore(id);
        
        return ResponseEntity.ok(
            ma.erp.commons.dto.ApiResponse.success(
                getEntityName() + " restauré avec succès", 
                restored
            )
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une entité par son ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Entité trouvée"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Entité non trouvée"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<ApiResponse<D>> findById(
            @Parameter(description = "ID de l'entité") @PathVariable UUID id) {
        
        log.debug("Requête GET pour récupérer {} avec ID: {}", getEntityName(), id);
        D dto = service.findByIdOrThrow(id);
        
        return ResponseEntity.ok(
            ma.erp.commons.dto.ApiResponse.success(dto)
        );
    }

    @GetMapping
    @Operation(summary = "Récupérer toutes les entités")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Liste des entités récupérée"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<ApiResponse<List<D>>> findAll() {
        log.debug("Requête GET pour récupérer tous les {}", getEntityName());
        List<D> dtos = service.findAll();
        
        return ResponseEntity.ok(
            ma.erp.commons.dto.ApiResponse.success(dtos)
        );
    }

    @GetMapping("/page")
    @Operation(summary = "Récupérer les entités avec pagination")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Page d'entités récupérée"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Paramètres de pagination invalides"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<ApiResponse<PageResponseDTO<D>>> findAllPaginated(
            @Parameter(description = "Numéro de page (0-based)") 
            @RequestParam(defaultValue = "0") Integer page,
            
            @Parameter(description = "Taille de la page") 
            @RequestParam(defaultValue = "10") Integer size,
            
            @Parameter(description = "Champ de tri") 
            @RequestParam(defaultValue = "createdAt") String sortBy,
            
            @Parameter(description = "Direction du tri (ASC/DESC)") 
            @RequestParam(defaultValue = "DESC") String sortDirection) {
        
        log.debug("Requête GET paginée pour {} - page: {}, size: {}", 
            getEntityName(), page, size);
        
        PageRequestDTO pageRequest = PageRequestDTO.builder()
            .page(page)
            .size(size)
            .sortBy(sortBy)
            .sortDirection(sortDirection)
            .build();
        
        PageResponseDTO<D> pageResponse = service.findAll(pageRequest);
        
        return ResponseEntity.ok(
            ma.erp.commons.dto.ApiResponse.success(pageResponse)
        );
    }

    @GetMapping("/count")
    @Operation(summary = "Compter le nombre total d'entités actives")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Comptage effectué"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<ApiResponse<Long>> count() {
        log.debug("Requête GET pour compter les {}", getEntityName());
        long count = service.count();
        
        return ResponseEntity.ok(
            ma.erp.commons.dto.ApiResponse.success(count)
        );
    }

    @GetMapping("/{id}/exists")
    @Operation(summary = "Vérifier si une entité existe")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Vérification effectuée"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<ApiResponse<Boolean>> exists(
            @Parameter(description = "ID de l'entité") @PathVariable UUID id) {
        
        log.debug("Requête GET pour vérifier l'existence de {} avec ID: {}", getEntityName(), id);
        boolean exists = service.exists(id);
        
        return ResponseEntity.ok(
            ma.erp.commons.dto.ApiResponse.success(exists)
        );
    }
}
