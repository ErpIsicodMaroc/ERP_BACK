package net.isicod.erp.projetservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {

    private UUID id;
    private String titre;
    private String description;
    private Float storyPoints;
    private Float resteAFaire;
    private UUID statutId ;
    private String statutLabel;
    private UUID ticketParentId;
    private UUID iterationId;
    private String iterationNom;
    private UUID membreEquipeId;
    private UUID typeTicketId;
    private String typeTicketLabel;
    private UUID prioriteId;
    private String prioriteLabel;
    private Set<String> labels;

}
