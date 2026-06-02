package net.isicod.erp.projetservice.repository;

import net.isicod.erp.projetservice.entity.Rapport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RapportRepository extends JpaRepository<Rapport, UUID> {

    Boolean existsByProjet_IdAndDeletedFalse(UUID projetId);
}