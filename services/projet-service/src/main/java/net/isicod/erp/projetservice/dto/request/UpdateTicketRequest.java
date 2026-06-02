package net.isicod.erp.projetservice.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
public class UpdateTicketRequest {

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    private String description;

    private Float storyPoints;

    private Float resteAFaire;

    @NotNull(message = "Le statut est obligatoire")
    private UUID statut ;

    private UUID ticketParentId;

    private UUID iterationId;

    private UUID membreEquipeId;

    private UUID typeTicketId;

    private UUID prioriteId;

    private Set<UUID> labelIds = new HashSet<>();
}
