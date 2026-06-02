package net.isicod.erp.authuserservice.dto.response;

import lombok.*;
import net.isicod.erp.authuserservice.entity.enums.NiveauIncompatibilite;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncompatibiliteRoleResponse {

    private UUID id;
    private UUID roleAId;
    private String roleALabel;
    private UUID roleBId;
    private String roleBLabel;
    private NiveauIncompatibilite niveau;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
