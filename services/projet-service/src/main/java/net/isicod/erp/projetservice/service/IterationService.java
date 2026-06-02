package net.isicod.erp.projetservice.service;

import net.isicod.erp.projetservice.dto.request.CloseSprintRequest;
import net.isicod.erp.projetservice.dto.response.CloseSprintResponse;
import net.isicod.erp.projetservice.dto.response.IterationResponse;

import java.util.UUID;

public interface IterationService {

    IterationResponse startSprint(UUID iterationId);

    CloseSprintResponse closeSprint(UUID iterationId, CloseSprintRequest request);
}
