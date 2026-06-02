package net.isicod.erp.authuserservice.dto.response;

import lombok.*;
import net.isicod.erp.authuserservice.entity.enums.StatutAffectation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AffectationResponse {

    private UUID id;
    private UUID utilisateurId;
    private String utilisateurNomComplet;
    private UUID profilStandardId;
    private String profilStandardLibelle;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutAffectation statut;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
