package net.isicod.erp.authuserservice.service;


import net.isicod.erp.authuserservice.dto.request.CreateUtilisateurInterneRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUserRequest;
import net.isicod.erp.authuserservice.dto.response.UtilisateurResponse;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface AdminGlobalService {

    UtilisateurResponse createUserByAdminGlobal(CreateUtilisateurInterneRequest createUserRequest);
    UtilisateurResponse assignProfilesToUser(Set<UUID> profilsIds, UUID userId );
    UtilisateurResponse assignProfileToUser(UUID profilId, UUID userId );
    UtilisateurResponse updateUserByAdminGlobal(UpdateUserRequest UpdateUserRequest,UUID userId);
    UtilisateurResponse removeProfileFromUser(UUID profileId, UUID userId);
    List<UtilisateurResponse> getDepartementAdmins(UUID departementId);
    UtilisateurResponse getUser(UUID userId);
    List<UtilisateurResponse> getAllUsers();
    List<UtilisateurResponse> getUsersByDepartement(UUID departementId);
    List<UtilisateurResponse> getAllAdmins();
    void deleteUser(UUID userId);
    UtilisateurResponse restoreUser(UUID userId);
    List<UtilisateurResponse> getDeletedUsers();
    void ResendActivationEmail(UUID userId);
    void requestReactivation(String email);
    void changeEmail(String email , UUID userId);
    UtilisateurResponse getUserByKeycloakId(String userKeycloakId);

}

