package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JustificationRequest {

    @NotBlank(message = "Le motif est obligatoire")
    private String motif;
}
