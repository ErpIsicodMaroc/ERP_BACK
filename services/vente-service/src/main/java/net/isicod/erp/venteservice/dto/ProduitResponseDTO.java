package net.isicod.erp.venteservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.dto.BaseDTO;

/**
 * DTO de réponse pour Produit.
 * Contient tous les champs pour l'affichage.
 *
 * @author ERP Toolkit
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ProduitResponseDTO extends BaseDTO {
    @Size(
            max = 30
    )
    @Schema(
            required = true
    )
    private String reference;

    @Size(
            max = 200
    )
    @Schema(
            required = true
    )
    private String designation;

    @Schema(
            required = true
    )
    private BigDecimal prixUnitaire;

    @Schema
    private Integer quantiteStock;

    @Size(
            max = 50
    )
    @Schema
    private String categorie;

    @Size(
            max = 1000
    )
    @Schema
    private String description;

    @Schema
    private Boolean actif;
}
