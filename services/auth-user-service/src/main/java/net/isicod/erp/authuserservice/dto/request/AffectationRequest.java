package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import net.isicod.erp.authuserservice.entity.enums.StatutAffectation;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AffectationRequest {

    @NotNull(message = "L'utilisateur est obligatoire")
    private UUID utilisateurId;

    @NotNull(message = "Le profil est obligatoire")
    private UUID profilStandardId;

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutAffectation statut;
}
