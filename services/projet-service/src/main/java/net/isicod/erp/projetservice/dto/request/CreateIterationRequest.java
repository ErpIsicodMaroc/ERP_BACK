package net.isicod.erp.projetservice.dto.request;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import net.isicod.erp.projetservice.entity.Projet;
import net.isicod.erp.projetservice.entity.Ticket;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
public class CreateIterationRequest {

    @NotBlank(message = "Le nom de l'itération est obligatoire")
    private String nom;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    private String objectif;

    @NotBlank(message = "")
    private UUID statutId ;

    @NotNull(message = "Le projet est obligatoire")
    private UUID projetId;

}
