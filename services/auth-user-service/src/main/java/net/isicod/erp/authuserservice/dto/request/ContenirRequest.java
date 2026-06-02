package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContenirRequest {

    @NotNull(message = "Le profil est obligatoire")
    private UUID profilId;

    @NotNull(message = "Le rôle est obligatoire")
    private UUID roleId;

    private JustificationRequest justification;
}
