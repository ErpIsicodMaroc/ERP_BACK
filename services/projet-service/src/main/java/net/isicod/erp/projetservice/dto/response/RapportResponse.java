package net.isicod.erp.projetservice.dto.response;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.isicod.erp.projetservice.entity.Projet;
import net.isicod.erp.projetservice.entity.TypeRapport;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RapportResponse {

    private UUID id;
    private String donnees;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private UUID projetId;
    private String projetNom;
    private UUID typeRapportId;
    private String typeRapportLabel;
}
