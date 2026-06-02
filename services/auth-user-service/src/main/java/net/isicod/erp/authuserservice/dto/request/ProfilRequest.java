package net.isicod.erp.authuserservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

import net.isicod.erp.authuserservice.entity.enums.CategorieProfil;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfilRequest {

    @NotBlank(message = "Le libellé du profil est obligatoire")
    private String libelle;

    @NotNull(message = "La catégorie est obligatoire")
    private CategorieProfil categorie;
}