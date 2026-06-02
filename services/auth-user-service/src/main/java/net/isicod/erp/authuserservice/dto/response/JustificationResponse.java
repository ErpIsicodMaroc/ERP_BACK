package net.isicod.erp.authuserservice.dto.response;

import lombok.*;
import net.isicod.erp.authuserservice.entity.enums.StatutJustification;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JustificationResponse {

    private UUID id;
    private String motif;
    private StatutJustification statut;
    private LocalDateTime dateCreation;
    private LocalDateTime dateArchivage;
    
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
