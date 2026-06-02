package net.isicod.erp.authuserservice.service;

import ma.erp.commons.dto.PageRequestDTO;
import ma.erp.commons.dto.PageResponseDTO;
import net.isicod.erp.authuserservice.dto.request.ProfilRequest;
import net.isicod.erp.authuserservice.dto.response.ProfilResponse;

import java.util.List;
import java.util.UUID;

public interface ProfilService {

    // Créer un profil (groupe Keycloak)
    ProfilResponse createProfil(ProfilRequest request);

    // Modifier un profil (groupe Keycloak)
    ProfilResponse updateProfil(UUID id, ProfilRequest request);

    // Supprimer un profil (groupe Keycloak)
    void deleteProfil(UUID id);

    // Consulter tous les profils existants
    List<ProfilResponse> getAllProfils();
    PageResponseDTO<ProfilResponse> getAllProfils(PageRequestDTO pageRequest);

    List<ProfilResponse> getProfilsByDepartement(UUID departementId);

    // Affecter un profil à un utilisateur
    void assignProfilToUser(UUID utilisateurId, UUID profilId);

    // Retirer un profil d'un utilisateur
    void removeProfilFromUser(UUID utilisateurId, UUID profilId);
}