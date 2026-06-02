package net.isicod.erp.authuserservice.service;

import net.isicod.erp.authuserservice.dto.response.ProfileRolesResponse;

import java.util.UUID;

public interface ProfilRoleService {

    void assignRoleToProfil(UUID profilId, UUID roleId);

    void removeRoleFromProfil(UUID profilId, UUID roleId);

    ProfileRolesResponse getRolesByProfil(UUID profilId);
}
