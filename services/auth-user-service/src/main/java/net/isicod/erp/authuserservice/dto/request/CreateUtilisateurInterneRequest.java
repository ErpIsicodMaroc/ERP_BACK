package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUtilisateurInterneRequest {

    @NotBlank(message = "Le nom est obligatoire")
    @Pattern(
            regexp = "^[a-zA-Z\\s]+$",
            message = "Le nom ne doit contenir que des lettres"
    )
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Pattern(
            regexp = "^[a-zA-Z\\s]+$",
            message = "Le nom ne doit contenir que des lettres"
    )
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format email invalide")
    private String email;

    @NotBlank(message = "Le département est obligatoire")
    private UUID departementId;
}