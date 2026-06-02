package net.isicod.erp.projetservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IterationResponse {

    private UUID id;
    private String nom;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String objectif;
    private UUID statutId;
    private String statutLabel;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
