package net.isicod.erp.authuserservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.authuserservice.dto.request.StatusUpdateRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUserRequest;
import net.isicod.erp.authuserservice.service.AdminDepartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Gestion des utilisateurs — CRUD + actions admin département.
 * Autorisation par rôle Keycloak : USER_CREATE, USER_VIEW, USER_UPDATE.
 * context-path: /api/auth → URLs finales: /api/auth/users/...
 */
@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class AdminDepartmentController {

//    private final AdminDepartmentService adminDepartmentService;
//
//    @PostMapping("/create-departement")
//    @PreAuthorize("hasAuthority('ADMIN_DEPARTEMENT_USER_CREATE')")
//    @ResponseStatus(HttpStatus.CREATED)
//    public ResponseEntity<UserResponse> createUserForDepartementAdmin(
//            @RequestBody CreateUserRequest createUserRequest,
//            @AuthenticationPrincipal Jwt jwt) {
//
//        UserResponse userResponse = adminDepartmentService.createUserForDepartementAdmin(createUserRequest, jwt);
//        return new ResponseEntity<>(userResponse, HttpStatus.CREATED);
//    }
//
//    @GetMapping("/departement/{departementId}")
//    @PreAuthorize("hasAuthority('ADMIN_DEPARTEMENT_USER_VIEW')")
//    public ResponseEntity<List<UserResponse>> getUsersByDepartement(
//            @PathVariable UUID departementId) {
//
//        List<UserResponse> users = adminDepartmentService.getUsersByDepartement(departementId);
//        return ResponseEntity.ok(users);
//    }
//
//    @PatchMapping("/{id}")
//    @PreAuthorize("hasAuthority('ADMIN_DEPARTEMENT_USER_UPDATE')")
//    public ResponseEntity<UserResponse> updateUser(
//            @PathVariable UUID id,
//            @RequestBody UpdateUserRequest updateUserRequest) {
//
//        UserResponse userResponse = adminDepartmentService.updateUser(id, updateUserRequest);
//        return ResponseEntity.ok(userResponse);
//    }
//
//    @PatchMapping("/{id}/status")
//    @PreAuthorize("hasAuthority('ADMIN_DEPARTEMENT_USER_UPDATE')")
//    public ResponseEntity<UserResponse> updateUserStatus(
//            @PathVariable UUID id,
//            @RequestBody StatusUpdateRequest statusUpdateRequest) {
//
//        UserResponse userResponse = adminDepartmentService.updateUserStatus(id, statusUpdateRequest.getStatut());
//        return ResponseEntity.ok(userResponse);
//    }
}
