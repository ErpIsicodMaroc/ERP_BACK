package net.isicod.erp.authuserservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileRolesResponse {

    private UUID profilId;
    private String profilName;
    private String keycloakGroupId;
    private String keycloakGroupName;
    private String keycloakGroupPath;
    private int directRoleCount;
    private int effectiveRoleCount;
    private List<ProfileRoleResponse> directRoles;
    private List<ProfileRoleResponse> effectiveRoles;
}
