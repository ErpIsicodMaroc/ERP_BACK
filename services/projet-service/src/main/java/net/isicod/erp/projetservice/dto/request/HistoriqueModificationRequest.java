package net.isicod.erp.projetservice.dto.request;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import net.isicod.erp.projetservice.entity.Ticket;

import java.util.UUID;

@Data
public class HistoriqueModificationRequest {


    @NotBlank(message = "Le champ modifié est obligatoire")
    private String champModifie;

    @NotBlank(message = "L'ancienne valeur est obligatoire")
    private String ancienneValeur;

    @NotBlank(message = "La nouvelle valeur est obligatoire")
    private String nouvelleValeur;

    @NotNull(message = "Le ticket est obligatoire")
    private UUID ticketId;
}
