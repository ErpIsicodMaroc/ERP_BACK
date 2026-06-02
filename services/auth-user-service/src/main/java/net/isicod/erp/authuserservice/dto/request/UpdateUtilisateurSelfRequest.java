package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUtilisateurSelfRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    private String profilePictureUrl;

    /**
     * L'utilisateur peut indiquer s'il est disponible ou non
     * ex: vacances, congé → actif = false
     */
    private Boolean actif;
}