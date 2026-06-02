package net.isicod.erp.projetservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class UpdateIterationRequest {

    @NotBlank(message = "Le nom de l'itération est obligatoire")
    private String nom;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    @NotBlank(message = "L'objectif est obligatoire")
    private String objectif;

    @NotBlank(message = "")
    private UUID statutId ;

}
