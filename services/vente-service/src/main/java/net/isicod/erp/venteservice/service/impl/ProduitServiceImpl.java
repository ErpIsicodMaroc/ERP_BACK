package net.isicod.erp.venteservice.service.impl;

import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.service.AbstractBaseService;
import net.isicod.erp.venteservice.dto.ProduitResponseDTO;
import net.isicod.erp.venteservice.entity.Produit;
import net.isicod.erp.venteservice.mapper.ProduitMapper;
import net.isicod.erp.venteservice.repository.ProduitRepository;
import net.isicod.erp.venteservice.service.ProduitService;
import org.springframework.stereotype.Service;
import ma.erp.commons.entity.SoftDeleteEntity;

/**
 * Implémentation du service Produit.
 * Contient la logique métier.
 *
 * @author ERP Toolkit
 * @version 1.0.0
 */
@Service
@Slf4j
public class ProduitServiceImpl extends AbstractBaseService<Produit, ProduitResponseDTO, ProduitRepository> implements ProduitService {

    private final ProduitMapper mapper;

    public ProduitServiceImpl(ProduitRepository repository, ProduitMapper mapper) {
        super(repository);
        this.mapper = mapper;
    }

    @Override
    protected Produit toEntity(ProduitResponseDTO dto) {
        // Pour la création/mise à jour, utiliser les DTOs spécifiques via le mapper
        Produit entity = new Produit();
        entity.setReference(dto.getReference());
        entity.setDesignation(dto.getDesignation());
        entity.setPrixUnitaire(dto.getPrixUnitaire());
        entity.setQuantiteStock(dto.getQuantiteStock());
        entity.setCategorie(dto.getCategorie());
        entity.setDescription(dto.getDescription());
        entity.setActif(dto.getActif());
        return entity;
    }

    @Override
    protected ProduitResponseDTO toDto(Produit entity) {
        return mapper.toResponseDto(entity);
    }

    @Override
    protected String getEntityName() {
        return "Produit";
    }
}
