package net.isicod.erp.venteservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de création pour Produit.
 * Contient les champs requis pour créer une nouvelle instance.
 *
 * @author ERP Toolkit
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProduitCreateDTO {
    @NotBlank
    @Size(
            max = 30
    )
    @Schema(
            required = true
    )
    private String reference;

    @NotBlank
    @Size(
            max = 200
    )
    @Schema(
            required = true
    )
    private String designation;

    @NotNull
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
