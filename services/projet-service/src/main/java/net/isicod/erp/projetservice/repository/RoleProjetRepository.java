package net.isicod.erp.projetservice.repository;

import net.isicod.erp.projetservice.entity.RoleProjet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;


@Repository
public interface RoleProjetRepository extends JpaRepository<RoleProjet, UUID> {


}
