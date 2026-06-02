package net.isicod.erp.projetservice.repository;

import net.isicod.erp.projetservice.entity.Projet;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjetRepository extends JpaRepository<Projet, UUID> {

    Optional<Projet> findByIdAndDeletedFalse(UUID projetId);

    Boolean existsByCleUnique(String cleUnique);

    List<Projet> findByMembresEquipe_UtilisateurIdAndDeletedFalse(UUID userId);

    @EntityGraph(attributePaths = {"statut", "membresEquipe", "membresEquipe.roleProjet", "tickets", "iterations"})
    Optional<Projet> findWithDetailsByIdAndDeletedFalse(UUID projetId);

    // OPTIONNEL : Chargement optimisé pour la clôture (évite le LazyLoading sur le statut)
    @EntityGraph(attributePaths = {"statut"})
    Optional<Projet> findWithStatusByIdAndDeletedFalse(UUID projetId);
}
