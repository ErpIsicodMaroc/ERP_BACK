package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfilInclusionRequest {

    @NotNull(message = "Le profil parent est obligatoire")
    private UUID profilParentId;

    @NotNull(message = "Le profil inclus est obligatoire")
    private UUID profilInclusId;
}
