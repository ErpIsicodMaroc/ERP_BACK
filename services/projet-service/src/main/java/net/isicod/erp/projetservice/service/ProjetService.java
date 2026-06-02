package net.isicod.erp.projetservice.service;

import net.isicod.erp.projetservice.dto.request.CreateProjetRequest;
import net.isicod.erp.projetservice.dto.request.UpdateProjetRequest;
import net.isicod.erp.projetservice.dto.response.ProjetResponse;
import net.isicod.erp.projetservice.dto.response.ProjetDetailsResponse;

import java.util.List;
import java.util.UUID;

public interface ProjetService {

    ProjetResponse createProjet(CreateProjetRequest request);

    ProjetResponse updateProjet(UUID projetId , UpdateProjetRequest updateProjetRequest);

    List<ProjetResponse> getMyProjects();

    void supprimerDefinitivementProjet(UUID projetId);

    ProjetDetailsResponse consulterDetailsProjet(UUID projetId, UUID utilisateurId);

    /**
     * Clôture un projet en mettant à jour son statut et sa date de fin réelle.
     * @param projetId L'identifiant unique du projet à clôturer
     * @return Les informations du projet mis à jour
     */
    ProjetResponse cloturerProjet(UUID projetId);
}
