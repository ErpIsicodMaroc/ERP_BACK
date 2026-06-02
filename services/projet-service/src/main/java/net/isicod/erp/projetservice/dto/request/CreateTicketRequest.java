package net.isicod.erp.projetservice.dto.request;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import net.isicod.erp.projetservice.entity.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
public class CreateTicketRequest {

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    private String description;

    private Float storyPoints;

    @NotNull(message = "Le statut est obligatoire")
    private UUID statutId;

    @NotNull(message = "Le projet est obligatoire")
    private UUID projetId;

    private UUID ticketParentId;

    private UUID iterationId;

    private UUID membreEquipeId;

    private UUID typeTicketId;

    private UUID prioriteId;

    private Set<UUID> labelIds = new HashSet<>();

}
