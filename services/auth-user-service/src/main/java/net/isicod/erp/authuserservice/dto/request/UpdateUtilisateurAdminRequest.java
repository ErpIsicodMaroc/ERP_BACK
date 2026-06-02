package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import net.isicod.erp.authuserservice.entity.enums.StatutCompte;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUtilisateurAdminRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    private String profilePictureUrl;

    private UUID departementId;

    private StatutCompte statut;


}