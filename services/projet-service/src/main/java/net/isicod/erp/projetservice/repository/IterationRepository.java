package net.isicod.erp.projetservice.repository;


import net.isicod.erp.projetservice.entity.Iteration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface IterationRepository extends JpaRepository<Iteration, UUID> {

    Boolean existsByProjet_IdAndDeletedFalse(UUID projetId);
    Optional<Iteration> findByIdAndDeletedFalse(UUID iterationId);
    Boolean existsByProjet_IdAndStatut_CodeIgnoreCaseAndDeletedFalse(UUID projetId, String statutCode);
}
