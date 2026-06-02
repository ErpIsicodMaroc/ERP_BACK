package net.isicod.erp.projetservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.projetservice.dto.request.CreateMembreEquipeRequest;
import net.isicod.erp.projetservice.dto.response.MembreEquipeResponse;
import net.isicod.erp.projetservice.dto.response.UserResponse;
import net.isicod.erp.projetservice.repository.MembreEquipeRepository;
import net.isicod.erp.projetservice.service.Impl.MembreEquipeServiceImpl;
import net.isicod.erp.projetservice.service.MembreEquipeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/membre-equipe")
public class MembreEquipeController {

    private final MembreEquipeService membreEquipeService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getAllUsers(@PathVariable UUID id){
        UserResponse user = membreEquipeService.getUserbyId(id);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PostMapping("/create")
    public ResponseEntity<MembreEquipeResponse> AssignMembreToProjet(@RequestBody CreateMembreEquipeRequest request){
        MembreEquipeResponse  membreEquipeResponse = membreEquipeService.AssignMembreToProjet(request);
        return new ResponseEntity<>(membreEquipeResponse, HttpStatus.CREATED);
    }

    @DeleteMapping("/remove/{membreId}")
    public ResponseEntity<String> removeMembreFromProjet(@PathVariable UUID membreId){
        membreEquipeService.removeMembreFromProjet(membreId);
        return ResponseEntity.ok("Le membre a été retiré du projet avec succès");
    }
}
