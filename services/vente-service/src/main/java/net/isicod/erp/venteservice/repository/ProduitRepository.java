package net.isicod.erp.venteservice.repository;

import ma.erp.commons.repository.BaseRepository;
import net.isicod.erp.venteservice.entity.Produit;
import org.springframework.stereotype.Repository;

/**
 * Repository pour Produit.
 * Gère les opérations CRUD sur l'entité Produit.
 *
 * @author ERP Toolkit
 * @version 1.0.0
 */
@Repository
public interface ProduitRepository extends BaseRepository<Produit> {
}
