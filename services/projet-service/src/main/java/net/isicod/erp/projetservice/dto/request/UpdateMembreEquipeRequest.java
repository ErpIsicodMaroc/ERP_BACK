package net.isicod.erp.projetservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;


@Data
public class UpdateMembreEquipeRequest {

    @NotNull(message = "Le rôle est obligatoire")
    private UUID roleProjetId;
}
