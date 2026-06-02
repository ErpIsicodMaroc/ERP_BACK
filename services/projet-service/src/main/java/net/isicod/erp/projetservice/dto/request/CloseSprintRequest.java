package net.isicod.erp.projetservice.dto.request;

import lombok.Data;

import java.util.UUID;

@Data
public class CloseSprintRequest {

    private ReliquatDestination destination;

    private UUID targetIterationId;

    public enum ReliquatDestination {
        BACKLOG,
        SPRINT_PLANIFIE
    }
}
