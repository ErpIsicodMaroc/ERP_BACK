package net.isicod.erp.projetservice.dto.request;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class WorklogRequest {

    @NotNull(message = "La date de travail est obligatoire")
    private LocalDate dateTravail;

    @NotNull(message = "La durée est obligatoire")
    private Float dureeHeures;

    private String commentaire;

    @NotNull(message = "Le ticket est obligatoire")
    private UUID ticketId;
}
