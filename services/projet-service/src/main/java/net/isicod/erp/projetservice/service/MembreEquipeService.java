package net.isicod.erp.projetservice.service;

import net.isicod.erp.projetservice.dto.request.CreateMembreEquipeRequest;
import net.isicod.erp.projetservice.dto.response.MembreEquipeResponse;
import net.isicod.erp.projetservice.dto.response.UserResponse;

import java.util.UUID;

public interface MembreEquipeService {

    UserResponse getUserbyId(UUID userId);
    MembreEquipeResponse AssignMembreToProjet(CreateMembreEquipeRequest createMembreEquipeRequest);
    void removeMembreFromProjet(UUID membreId);
}
