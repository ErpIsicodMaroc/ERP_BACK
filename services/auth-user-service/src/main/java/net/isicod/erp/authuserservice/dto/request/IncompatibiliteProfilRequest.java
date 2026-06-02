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
public class IncompatibiliteProfilRequest {

    @NotNull(message = "Le premier profil est obligatoire")
    private UUID profilAId;

    @NotNull(message = "Le deuxième profil est obligatoire")
    private UUID profilBId;

    @NotNull(message = "Le niveau d'incompatibilité est obligatoire")
    private NiveauIncompatibilite niveau;
}
