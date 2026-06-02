package net.isicod.erp.authuserservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileRoleResponse {

    private String id;
    private String name;
    private String description;
    private boolean composite;
}
