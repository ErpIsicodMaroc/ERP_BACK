package net.isicod.erp.projetservice.dto.request;


import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateCommentaireRequest {

    @NotBlank(message = "Le contenu du commentaire est obligatoire")
    @Size(max = 255, message = "Le contenu du commentaire ne doit pas dépasser 255 caractères")
    private String contenu;

    @NotNull(message = "Le ticket est obligatoire")
    private UUID ticketId;
}
