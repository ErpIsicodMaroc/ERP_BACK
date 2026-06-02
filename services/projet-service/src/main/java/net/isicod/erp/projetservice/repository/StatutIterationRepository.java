package net.isicod.erp.projetservice.repository;

import net.isicod.erp.projetservice.entity.StatutIteration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StatutIterationRepository extends JpaRepository<StatutIteration, UUID> {

    Optional<StatutIteration> findByCodeIgnoreCase(String code);
}
