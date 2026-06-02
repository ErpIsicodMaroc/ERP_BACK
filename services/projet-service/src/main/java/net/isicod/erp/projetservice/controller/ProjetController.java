package net.isicod.erp.projetservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.projetservice.dto.request.CreateProjetRequest;
import net.isicod.erp.projetservice.dto.request.UpdateProjetRequest;
import net.isicod.erp.projetservice.dto.response.ProjetResponse;
import net.isicod.erp.projetservice.service.ProjetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import net.isicod.erp.projetservice.dto.response.ProjetDetailsResponse;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/projets")
public class ProjetController {

    private final ProjetService projetService;

    @PostMapping
    public ResponseEntity<ProjetResponse> createProjet(@Valid @RequestBody CreateProjetRequest request) {
        ProjetResponse response = projetService.createProjet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PutMapping("/update/{projetId}")
    public ResponseEntity<ProjetResponse> updateProjet(@PathVariable UUID projetId , @RequestBody UpdateProjetRequest updateProjetRequest){
        ProjetResponse projetResponse = projetService.updateProjet(projetId,updateProjetRequest);
        return new ResponseEntity<>(projetResponse , HttpStatus.OK);
    }
    @DeleteMapping("/{projetId}/hard-delete")
    public ResponseEntity<Void> supprimerDefinitivementProjet(@PathVariable UUID projetId) {
        projetService.supprimerDefinitivementProjet(projetId);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{projetId}/details")
    public ResponseEntity<ProjetDetailsResponse> consulterDetailsProjet(
            @PathVariable UUID projetId,
            @RequestParam UUID utilisateurId
    ) {
        ProjetDetailsResponse projetDetailsResponse =
                projetService.consulterDetailsProjet(projetId, utilisateurId);

        return new ResponseEntity<>(projetDetailsResponse, HttpStatus.OK);
    }
    @GetMapping("/my-projects")
    public ResponseEntity<List<ProjetResponse>> getMyProjects(){
        List<ProjetResponse> projets = projetService.getMyProjects();
        return new ResponseEntity<>(projets,HttpStatus.OK);
    }
    @PatchMapping("/{projetId}/cloturer")
    public ResponseEntity<ProjetResponse> cloturerProjet(@PathVariable UUID projetId) {
        log.info("Requête d'API reçue pour clôturer le projet avec l'ID : {}", projetId);
        ProjetResponse response = projetService.cloturerProjet(projetId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
