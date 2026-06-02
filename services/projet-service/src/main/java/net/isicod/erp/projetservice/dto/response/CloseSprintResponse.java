package net.isicod.erp.projetservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.isicod.erp.projetservice.dto.request.CloseSprintRequest;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloseSprintResponse {

    private IterationResponse sprint;

    private boolean reliquatDetected;

    private int transferredTicketsCount;

    private CloseSprintRequest.ReliquatDestination destination;
}
