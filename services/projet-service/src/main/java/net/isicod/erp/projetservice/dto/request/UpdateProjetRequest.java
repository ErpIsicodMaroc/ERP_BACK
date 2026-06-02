package net.isicod.erp.projetservice.dto.request;


import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import net.isicod.erp.projetservice.entity.enums.Methodologie;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class UpdateProjetRequest {

    @NotBlank(message = "Le nom du projet est obligatoire")
    private String nom;

    private String cleUnique;

    private String description;

    private Float budgetEstime;

    private Float budgetReel;

    @NotNull(message = "La méthodologie est obligatoire")
    private Methodologie methodologie;

    @NotNull(message = "Le statut est obligatoire")
    private UUID statutId ;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFinPrevue;

    private LocalDate dateFinReelle;

}
