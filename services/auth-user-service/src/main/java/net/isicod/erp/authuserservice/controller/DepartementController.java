package net.isicod.erp.authuserservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.authuserservice.dto.request.DepartementRequest;
import net.isicod.erp.authuserservice.dto.response.DepartementResponse;
import net.isicod.erp.authuserservice.repository.DepartementRepository;
import net.isicod.erp.authuserservice.service.DepartementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/departements")
@RequiredArgsConstructor
public class DepartementController {
//
//    private final DepartementRepository departementRepository;
//    private final DepartementService departementService;
//
//    @PostMapping("/create")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_DEPARTEMENT_CREATE')")
//    public ResponseEntity<DepartementResponse> createDepartement(@Valid @RequestBody DepartementRequest departementRequest) {
//        DepartementResponse departementResponse = departementService.createDepartement(departementRequest);
//        return new ResponseEntity<>(departementResponse, HttpStatus.CREATED);
//
//    }
//
//    @GetMapping("/get")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_DEPARTEMENT_VIEW')")
//    public ResponseEntity<List<DepartementResponse>> getDepartements(){
//        List <DepartementResponse> departements = departementService.getDepartements();
//        return new ResponseEntity<>(departements, HttpStatus.OK);
//    }
//
//    @GetMapping("/get/{departementId}")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_DEPARTEMENT_VIEW')")
//    public ResponseEntity<DepartementResponse> getDepartementsById(@PathVariable UUID departementId){
//        DepartementResponse departement = departementService.getDepartement(departementId);
//        return new ResponseEntity<>(departement, HttpStatus.OK);
//    }
//
//    @PutMapping("/update/{departementId}")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_DEPARTEMENT_UPDATE')")
//    public ResponseEntity<DepartementResponse> updateDepartemment(@PathVariable UUID departementId , @Valid @RequestBody DepartementRequest request){
//        DepartementResponse updatedDepartement = departementService.updateDepartement(request, departementId);
//        return new ResponseEntity<>(updatedDepartement, HttpStatus.OK);
//    }
//
//
//    @DeleteMapping("/delete/{departementId}")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_DEPARTEMENT_DELETE')")
//    public ResponseEntity<String> deleteDepartement(@PathVariable UUID departementId){
//        departementService.deleteDepartement(departementId);
//        return ResponseEntity.ok("Département supprimé avec succès");
//    }

}
