package net.isicod.erp.authuserservice.service;

import net.isicod.erp.authuserservice.dto.request.CreateUtilisateurInterneRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUtilisateurAdminRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUtilisateurSelfRequest;
import net.isicod.erp.authuserservice.dto.response.UtilisateurResponse;

import java.util.List;
import java.util.UUID;

public interface UtilisateurInterneService {

    UtilisateurResponse creerInterne(CreateUtilisateurInterneRequest request);

    UtilisateurResponse modifierParAdmin(UUID userId, UpdateUtilisateurAdminRequest request);

    UtilisateurResponse modifierParSelf(UpdateUtilisateurSelfRequest request);

    UtilisateurResponse consulter(UUID userId);

    List<UtilisateurResponse> listerTous();

    List<UtilisateurResponse> listerParDepartement(UUID departementId);

    List<UtilisateurResponse> listerAttenteRH();

    void supprimer(UUID userId);

    UtilisateurResponse restaurer(UUID userId);

    void renvoyerEmailActivation(UUID userId);
}