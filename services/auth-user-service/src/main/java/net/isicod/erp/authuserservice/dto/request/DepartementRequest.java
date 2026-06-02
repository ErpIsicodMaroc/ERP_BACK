package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartementRequest {

    @NotBlank(message = "Le nom du département est obligatoire")
    @Pattern(
            regexp = "^[a-zA-ZàâäéèêëîïôöùûüçÀÂÄÉÈÊËÎÏÔÖÙÛÜÇ][a-zA-Z0-9àâäéèêëîïôöùûüçÀÂÄÉÈÊËÎÏÔÖÙÛÜÇ\\s_/\\\\(),-]*$",
            message = "Le nom doit commencer par une lettre et ne peut contenir que des lettres, chiffres et les caractères spéciaux autorisés"
    )
    private String libelle;

    private String description;
}