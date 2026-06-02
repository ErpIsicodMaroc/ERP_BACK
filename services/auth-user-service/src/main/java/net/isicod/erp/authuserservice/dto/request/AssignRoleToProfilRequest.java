package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class AssignRoleToProfilRequest {

    @NotNull(message = "L'identifiant du rôle est obligatoire")
    private UUID roleId;
}