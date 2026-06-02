package net.isicod.erp.projetservice.dto.response;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.isicod.erp.projetservice.entity.*;
import net.isicod.erp.projetservice.entity.enums.Methodologie;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetResponse {

    private UUID id;
    private String nom;
    private String cleUnique;
    private String description;
    private Float budgetEstime;
    private Float budgetReel;
    private Methodologie methodologie;
    private UUID statutId;
    private String statutLabel;
    private LocalDate dateDebut;
    private LocalDate dateFinPrevue;
    private LocalDate dateFinReelle;
    private Integer ticketsTotal;
    private Integer ticketsTermines;
    private Integer progression;
    private String  sprintActif;
}
