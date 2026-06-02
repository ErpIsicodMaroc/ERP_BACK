package net.isicod.erp.venteservice.mapper;

import net.isicod.erp.venteservice.dto.ProduitCreateDTO;
import net.isicod.erp.venteservice.dto.ProduitResponseDTO;
import net.isicod.erp.venteservice.dto.ProduitUpdateDTO;
import net.isicod.erp.venteservice.entity.Produit;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

/**
 * Mapper MapStruct pour Produit.
 * Convertit entre Entity et DTOs.
 *
 * @author ERP Toolkit
 * @version 1.0.0
 */
@Mapper(
        componentModel = "spring"
)
public interface ProduitMapper {
    /**
     * Convertit une entité en ResponseDTO.
     * @param entity L'entité à convertir
     * @return Le DTO de réponse
     */
    ProduitResponseDTO toResponseDto(Produit entity);

    /**
     * Convertit un CreateDTO en entité.
     * @param createDto Le DTO de création
     * @return L'entité créée
     */
    Produit toEntity(ProduitCreateDTO createDto);

    /**
     * Met à jour une entité existante avec les données de UpdateDTO.
     * @param updateDto Le DTO de mise à jour
     * @param entity L'entité à mettre à jour
     */
    void updateEntity(ProduitUpdateDTO updateDto, @MappingTarget Produit entity);
}
