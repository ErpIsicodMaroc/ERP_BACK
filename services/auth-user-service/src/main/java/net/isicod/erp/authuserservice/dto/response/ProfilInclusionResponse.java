package net.isicod.erp.authuserservice.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfilInclusionResponse {

    private UUID id;
    private UUID profilParentId;
    private String profilParentLibelle;
    private UUID profilInclusId;
    private String profilInclusLibelle;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
