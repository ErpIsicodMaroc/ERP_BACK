package net.isicod.erp.projetservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateCommentaireRequest {

    @NotBlank(message = "Le contenu du commentaire est obligatoire")
    @Size(max = 255, message = "Le contenu du commentaire ne doit pas dépasser 255 caractères")
    private String contenu;

}
