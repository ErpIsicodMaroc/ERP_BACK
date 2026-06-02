package net.isicod.erp.authuserservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.erp.commons.dto.PageRequestDTO;
import ma.erp.commons.dto.PageResponseDTO;
import net.isicod.erp.authuserservice.dto.request.ProfilRequest;
import net.isicod.erp.authuserservice.dto.response.ProfileRolesResponse;
import net.isicod.erp.authuserservice.dto.response.ProfilResponse;
import net.isicod.erp.authuserservice.service.ProfilService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import net.isicod.erp.authuserservice.dto.request.AssignRoleToProfilRequest;
import net.isicod.erp.authuserservice.service.ProfilRoleService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/profils")
@RequiredArgsConstructor
public class ProfilController {
//
//    private final ProfilService profilService;
//    private final ProfilRoleService profilRoleService;
//    // Créer un profil
//    @PostMapping
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_PROFILE_CREATE')")
//    public ResponseEntity<ProfilResponse> createProfil(
//            @Valid @RequestBody ProfilRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(profilService.createProfil(request));
//    }
//
//    // Modifier un profil
//    @PutMapping("/{id}")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_PROFILE_UPDATE')")
//    public ResponseEntity<ProfilResponse> updateProfil(
//            @PathVariable UUID id,
//            @Valid @RequestBody ProfilRequest request) {
//        return ResponseEntity.ok(profilService.updateProfil(id, request));
//    }
//
//    // Supprimer un profil
//    @DeleteMapping("/{id}")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_PROFILE_DELETE')")
//    public ResponseEntity<Void> deleteProfil(@PathVariable UUID id) {
//        profilService.deleteProfil(id);
//        return ResponseEntity.noContent().build();
//    }
//
//    // Consulter tous les profils (liste simple)
//    @GetMapping
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_PROFILE_VIEW')")
//    public ResponseEntity<List<ProfilResponse>> getAllProfils() {
//        return ResponseEntity.ok(profilService.getAllProfils());
//    }
//
//    @GetMapping("/departement/{departementId}")
//    @PreAuthorize("hasAuthority('ADMIN_DEPARTEMENT_PROFILE_VIEW')")
//    public ResponseEntity<List<ProfilResponse>> getProfilsByDepartement(@PathVariable UUID departementId) {
//        return ResponseEntity.ok(profilService.getProfilsByDepartement(departementId));
//    }
//
//    // Consulter tous les profils (paginé)
//    @GetMapping("/paginated")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_PROFILE_VIEW')")
//    public ResponseEntity<PageResponseDTO<ProfilResponse>> getAllProfilsPaginated(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "createdAt") String sortBy,
//            @RequestParam(defaultValue = "DESC") String sortDirection) {
//
//        PageRequestDTO pageRequest = PageRequestDTO.builder()
//                .page(page)
//                .size(size)
//                .sortBy(sortBy)
//                .sortDirection(sortDirection)
//                .build();
//
//        return ResponseEntity.ok(profilService.getAllProfils(pageRequest));
//    }
//
//    // Affecter un profil à un utilisateur
//    @PostMapping("/{profilId}/utilisateurs/{utilisateurId}")
//    @PreAuthorize("hasAuthority('ADMIN_DEPARTEMENT_USER_ASSIGN_PROFILE')")
//    public ResponseEntity<Void> assignProfilToUser(
//            @PathVariable UUID profilId,
//            @PathVariable UUID utilisateurId) {
//        profilService.assignProfilToUser(utilisateurId, profilId);
//        return ResponseEntity.noContent().build();
//    }
//
//    // Retirer un profil d'un utilisateur
//    @DeleteMapping("/{profilId}/utilisateurs/{utilisateurId}")
//    @PreAuthorize("hasAuthority('ADMIN_DEPARTEMENT_USER_REMOVE_PROFILE')")
//    public ResponseEntity<Void> removeProfilFromUser(
//            @PathVariable UUID profilId,
//            @PathVariable UUID utilisateurId) {
//        profilService.removeProfilFromUser(utilisateurId, profilId);
//        return ResponseEntity.noContent().build();
//    }
//
//    @PostMapping("/{profilId}/roles")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_PROFILE_ASSIGN_ROLE')")
//    public ResponseEntity<Void> assignRoleToProfil(
//            @PathVariable UUID profilId,
//            @Valid @RequestBody AssignRoleToProfilRequest request) {
//        profilRoleService.assignRoleToProfil(profilId, request.getRoleId());
//        return ResponseEntity.noContent().build();
//    }
//
//    @GetMapping("/{profilId}/roles")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_ROLE_PROFILE_VIEW')")
//    public ResponseEntity<ProfileRolesResponse> getRolesByProfil(@PathVariable UUID profilId) {
//        return ResponseEntity.ok(profilRoleService.getRolesByProfil(profilId));
//    }
//
//    @DeleteMapping("/{profilId}/roles/{roleId}")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_PROFILE_REMOVE_ROLE')")
//    public ResponseEntity<Void> removeRoleFromProfil(
//            @PathVariable UUID profilId,
//            @PathVariable UUID roleId) {
//        profilRoleService.removeRoleFromProfil(profilId, roleId);
//        return ResponseEntity.noContent().build();
//    }

}
