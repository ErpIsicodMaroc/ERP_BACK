package net.isicod.erp.projetservice.controller;

import lombok.RequiredArgsConstructor;
import net.isicod.erp.projetservice.dto.request.CloseSprintRequest;
import net.isicod.erp.projetservice.dto.response.CloseSprintResponse;
import net.isicod.erp.projetservice.dto.response.IterationResponse;
import net.isicod.erp.projetservice.service.IterationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/iterations")
public class IterationController {

    private final IterationService iterationService;

    @PatchMapping("/{iterationId}/start")
    public ResponseEntity<IterationResponse> startSprint(@PathVariable UUID iterationId) {
        return ResponseEntity.ok(iterationService.startSprint(iterationId));
    }

    @PatchMapping("/{iterationId}/close")
    public ResponseEntity<CloseSprintResponse> closeSprint(
            @PathVariable UUID iterationId,
            @RequestBody(required = false) CloseSprintRequest request) {
        return ResponseEntity.ok(iterationService.closeSprint(iterationId, request));
    }
}
