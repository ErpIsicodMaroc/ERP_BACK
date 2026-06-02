package net.isicod.erp.authuserservice.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContenirResponse {

    private UUID id;
    private UUID profilId;
    private String profilLibelle;
    private UUID roleId;
    private String roleLabel;
    
    private JustificationResponse justification;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
