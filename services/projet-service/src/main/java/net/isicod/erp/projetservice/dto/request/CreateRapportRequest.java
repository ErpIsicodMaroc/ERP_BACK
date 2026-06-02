package net.isicod.erp.projetservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class CreateRapportRequest {

    @NotBlank(message = "Les données sont obligatoires")
    private String donnees;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    @NotNull(message = "Le projet est obligatoire")
    private UUID projetId;

    @NotNull(message = "Le type de rapport est obligatoire")
    private UUID typeRapportId;
}
