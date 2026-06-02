package net.isicod.erp.venteservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de mise à jour pour Produit.
 * Tous les champs sont optionnels (seuls les champs fournis seront mis à jour).
 *
 * @author ERP Toolkit
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProduitUpdateDTO {
    @Size(
            max = 30
    )
    @Schema
    private String reference;

    @Size(
            max = 200
    )
    @Schema
    private String designation;

    @Schema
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
