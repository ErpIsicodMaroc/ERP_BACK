package net.isicod.erp.projetservice.dto.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import net.isicod.erp.projetservice.entity.RoleProjet;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class CreateMembreEquipeRequest {

    @NotNull(message = "L'utilisateur est obligatoire")
    private UUID utilisateurId;

    @NotNull(message = "Le projet est obligatoire")
    private UUID projetId;

    @NotNull(message = "Le rôle est obligatoire")
    private UUID roleProjetId;
}
