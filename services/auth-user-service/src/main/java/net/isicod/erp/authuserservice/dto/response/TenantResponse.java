package net.isicod.erp.authuserservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantResponse {
    private UUID id;
    private String code;
    private String name;
    private String ice;
    private String ifFiscal;
    private String patente;
    private String rc;
    private String cnss;
    private String address;
    private String city;
    private String phone;
    private String email;
    private Boolean isActive;
}
