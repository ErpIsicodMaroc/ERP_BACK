package net.isicod.erp.authuserservice.repository;

import ma.erp.commons.repository.BaseRepository;
import net.isicod.erp.authuserservice.entity.Departement;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepartementRepository extends BaseRepository<Departement> {

    Optional<Departement> findByIdAndDeletedFalse(UUID id);

    Optional<Departement> findByLibelle(String libelle);

    // département transverse → isDepartement = false
    Optional<Departement> findByIsDepartementFalseAndTenant_Id(UUID tenantId);

    // tous les départements métier → isDepartement = true
    java.util.List<Departement> findAllByIsDepartementTrueAndTenant_IdAndDeletedFalse(UUID tenantId);
}