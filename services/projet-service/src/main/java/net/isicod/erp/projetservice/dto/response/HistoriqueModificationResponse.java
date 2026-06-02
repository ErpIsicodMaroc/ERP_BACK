package net.isicod.erp.projetservice.dto.response;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoriqueModificationResponse {

    private UUID id;
    private String champModifie;
    private String ancienneValeur;
    private String nouvelleValeur;
    private LocalDateTime createdAt;
    private String createdBy;
}
