package net.isicod.erp.authuserservice.service;

import net.isicod.erp.authuserservice.dto.request.CreateUtilisateurInterneRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUserRequest;
import net.isicod.erp.authuserservice.dto.response.UtilisateurResponse;
import net.isicod.erp.authuserservice.entity.enums.StatutCompte;

import java.util.List;
import java.util.UUID;

public interface AdminDepartmentService {


    UtilisateurResponse createUserForDepartementAdmin(CreateUtilisateurInterneRequest createUserRequest, org.springframework.security.oauth2.jwt.Jwt jwt);

    UtilisateurResponse updateUser(UUID userId, UpdateUserRequest updateUserRequest);

    UtilisateurResponse updateUserStatus(UUID userId, StatutCompte statut);

    List<UtilisateurResponse> getUsersByDepartement(UUID departementId);

}
