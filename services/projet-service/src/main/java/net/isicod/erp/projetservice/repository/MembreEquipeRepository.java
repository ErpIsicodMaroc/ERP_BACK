package net.isicod.erp.projetservice.repository;

import net.isicod.erp.projetservice.entity.MembreEquipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface MembreEquipeRepository extends JpaRepository<MembreEquipe, UUID> {

    Boolean existsByUtilisateurIdAndProjet_IdAndDeletedFalse(UUID utilisateurId,UUID projetId);
    Optional<MembreEquipe> findByIdAndDeletedFalse(UUID membreId);
    Optional<MembreEquipe> findByUtilisateurIdAndDeletedFalse(UUID utilisateurId);
    Optional<MembreEquipe> findByUtilisateurIdAndProjet_IdAndDeletedFalse(UUID utilisateurId, UUID projetId);
    List<MembreEquipe> findAllByProjet_IdAndDeletedFalse(UUID projetId);
    Boolean existsByProjet_IdAndDeletedFalse(UUID projetId);
}
