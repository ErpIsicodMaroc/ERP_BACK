package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import net.isicod.erp.authuserservice.entity.enums.NiveauIncompatibilite;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncompatibiliteRoleRequest {

    @NotNull(message = "Le premier rôle est obligatoire")
    private UUID roleAId;

    @NotNull(message = "Le deuxième rôle est obligatoire")
    private UUID roleBId;

    @NotNull(message = "Le niveau d'incompatibilité est obligatoire")
    private NiveauIncompatibilite niveau;
}
