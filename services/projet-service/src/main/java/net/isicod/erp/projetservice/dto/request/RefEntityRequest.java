package net.isicod.erp.projetservice.dto.request;


import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class RefEntityRequest {

    @NotBlank(message = "Le code est obligatoire")
    private String code;

    @NotBlank(message = "Le label est obligatoire")
    private String label;

    private String labelAR;

}
