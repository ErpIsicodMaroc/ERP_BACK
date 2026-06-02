package net.isicod.erp.authuserservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import net.isicod.erp.authuserservice.entity.enums.Portee;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleResponseDTO {
    private UUID id;
    private String code;
    private String label;
    private String description;
    private Portee portee;
    private UUID departementId;
    private Boolean sensible;
    private Boolean administration;
}