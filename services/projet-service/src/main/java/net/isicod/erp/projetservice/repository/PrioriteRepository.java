package net.isicod.erp.projetservice.repository;

import net.isicod.erp.projetservice.entity.Priorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PrioriteRepository extends JpaRepository<Priorite, UUID> {


}
