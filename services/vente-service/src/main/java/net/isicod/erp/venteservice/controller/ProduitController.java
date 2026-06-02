package net.isicod.erp.venteservice.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import ma.erp.commons.web.BaseController;
import net.isicod.erp.venteservice.dto.ProduitResponseDTO;
import net.isicod.erp.venteservice.service.ProduitService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST pour la gestion de Produit.
 * Expose les endpoints CRUD.
 *
 * @author ERP Toolkit
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/produit")
@Slf4j
@Tag(name = "Produit", description = "Gestion des Produits")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("isAuthenticated()")
public class ProduitController extends BaseController<ProduitResponseDTO, ProduitService> {

    public ProduitController(ProduitService service) {
        super(service);
    }

    @Override
    protected String getEntityName() {
        return "Produit";
    }
}

