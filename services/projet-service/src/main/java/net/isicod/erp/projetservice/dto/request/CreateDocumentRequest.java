package net.isicod.erp.projetservice.dto.request;


import lombok.Data;
import net.isicod.erp.projetservice.entity.Commentaire;

import java.util.UUID;

@Data
public class CreateDocumentRequest {

    private UUID commentaireId;
}
