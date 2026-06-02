package net.isicod.erp.authuserservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.authuserservice.dto.request.UpdateUserRequest;
import net.isicod.erp.authuserservice.service.AdminGlobalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Gestion des utilisateurs — CRUD + actions admin.
 * Nécessite le rôle ADMIN ou SUPER_ADMIN.
 * context-path: /api/auth → URLs finales: /api/auth/users/...
 */
@Slf4j
@RestController
@RequestMapping("/admin-global/users")
@RequiredArgsConstructor
public class AdminGlobalController {

//    private final AdminGlobalService adminGlobalService;
//
//
//    @PostMapping("/create")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_CREATE')")
//    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest createUserRequest) {
//        UserResponse userResponse = adminGlobalService.createUserByAdminGlobal(createUserRequest);
//        return new ResponseEntity<>(userResponse, HttpStatus.CREATED);
//    }
//
//
//    @PatchMapping("/assign-profile/{userId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_ASSIGN_PROFILE')")
//    public ResponseEntity<UserResponse> assignProfileToUser(@RequestBody UUID profileId, @PathVariable UUID userId){
//        UserResponse userResponse = adminGlobalService.assignProfileToUser(profileId,userId);
//        return new ResponseEntity<>(userResponse , HttpStatus.OK);
//    }
//
//    @PatchMapping("/assign-profiles/{userId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_ASSIGN_PROFILE')")
//    public ResponseEntity<UserResponse> assignProfilesToUser(@RequestBody Set<UUID> profilesId, @PathVariable UUID userId){
//        UserResponse userResponse = adminGlobalService.assignProfilesToUser(profilesId,userId);
//        return new ResponseEntity<>(userResponse , HttpStatus.OK);
//    }
//
//
//    @PatchMapping("/remove-profile/{userId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_REMOVE_PROFILE')")
//    public ResponseEntity<UserResponse> removeProfileFromUser(@RequestBody UUID profileId, @PathVariable UUID userId){
//        UserResponse userResponse = adminGlobalService.removeProfileFromUser(profileId,userId);
//        return new ResponseEntity<>(userResponse , HttpStatus.OK);
//    }
//
//    @PutMapping("/update/{userId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_UPDATE')")
//    public ResponseEntity<UserResponse> UpdateUSer(@Valid @RequestBody UpdateUserRequest updateUserRequest, @PathVariable UUID userId ){
//        UserResponse userResponse = adminGlobalService.updateUserByAdminGlobal(updateUserRequest,userId);
//        return new ResponseEntity<>(userResponse , HttpStatus.OK);
//    }
//
//    @GetMapping("/get/departement-admins/{departementId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_VIEW')")
//    public ResponseEntity<List<UserResponse>> getDepartementAdmins(@PathVariable UUID departementId ){
//        List<UserResponse> departementAdmins = adminGlobalService.getDepartementAdmins(departementId);
//        return new ResponseEntity<>(departementAdmins, HttpStatus.OK);
//    }
//    @GetMapping("/get/user/{userId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_VIEW')")
//    public ResponseEntity<UserResponse> getUser(@PathVariable UUID userId){
//        UserResponse user = adminGlobalService.getUser(userId);
//        return new ResponseEntity<>(user , HttpStatus.OK);
//    }
//
//    @GetMapping("/get/all")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_VIEW')")
//    public ResponseEntity<List<UserResponse>> getAllUsers(){
//        List <UserResponse> users = adminGlobalService.getAllUsers();
//        return new ResponseEntity<>(users, HttpStatus.OK);
//    }
//
//    @GetMapping("/get/all/{departementId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_VIEW')")
//    public ResponseEntity<List<UserResponse>> getUsersByDepartment(@PathVariable UUID departementId){
//        List<UserResponse> users = adminGlobalService.getUsersByDepartement(departementId);
//        return new ResponseEntity<>(users, HttpStatus.OK);
//    }
//
//    @GetMapping("/get/all-admins")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_VIEW')")
//    public ResponseEntity<List<UserResponse>> getAllAdmins(){
//        List<UserResponse> users = adminGlobalService.getAllAdmins();
//        return new ResponseEntity<>(users, HttpStatus.OK);
//    }
//
//    @DeleteMapping("/delete/{userId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_DELETE')")
//    public ResponseEntity<String> deleteUser(@PathVariable UUID userId){
//        adminGlobalService.deleteUser(userId);
//        return ResponseEntity.ok("L'utilisateur a été supprimé avec succè");
//    }
//
//    @PatchMapping("/restore/{userId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_RESTORE_DELETE')")
//    public ResponseEntity<UserResponse> restoreUser(@PathVariable UUID userId){
//        UserResponse userResponse = adminGlobalService.restoreUser(userId);
//        return  new ResponseEntity<>(userResponse, HttpStatus.OK);
//    }
//
//    @GetMapping("/get/deleted-users")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_DELETED_VIEW')")
//    public ResponseEntity<List<UserResponse>> getDeletedUsers(){
//        List<UserResponse> users = adminGlobalService.getDeletedUsers();
//        return new ResponseEntity<>(users , HttpStatus.OK);
//    }
//
//    @PostMapping("/send-activation-email/{userId}")
////    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_USER_SEND_ACTIVATION_EMAIL')")
//    public ResponseEntity<String> sendActivationEmail(@PathVariable UUID userId){
//        adminGlobalService.ResendActivationEmail(userId);
//        return ResponseEntity.ok("Email d'activation envoyé avec succès");
//    }
//
//    @PostMapping("/request-reactivation")
//    public ResponseEntity<Void> requestReactivation(@RequestBody String email) {
//        adminGlobalService.requestReactivation(email);
//        return ResponseEntity.ok().build();
//    }
//
//    @PatchMapping("/change-email/{userId}")
//    public ResponseEntity<String> changeEmail(@RequestBody String email,@PathVariable UUID userId) {
//        adminGlobalService.changeEmail(email , userId);
//        System.out.println("Hello this is my string  "+email);
//        log.info("Hello this is my string {}", email);
//        return ResponseEntity.ok("email changed");
//    }
//
//    @GetMapping("/get/user/keycloak-id/{userKeycloakId}")
//    public ResponseEntity<UserResponse> getUserByKeycloakId(@PathVariable String userKeycloakId){
//        UserResponse userResponse = adminGlobalService.getUserByKeycloakId(userKeycloakId);
//        return new ResponseEntity<>(userResponse,HttpStatus.OK);
//    }
//
////
////    /**
////     * GET /api/auth/users — Liste tous les utilisateurs.
////     */
////    @GetMapping
////    public ResponseEntity<List<UserResponse>> findAll() {
////        List<UserResponse> users = userRepository.findAll()
////                .stream()
////                .map(this::toResponse)
////                .toList();
////        return ResponseEntity.ok(users);
////    }
//
//
//
//
////
////    /**
////     * GET /api/auth/users/{id} — Détail d'un utilisateur.
////     */
////    @GetMapping("/{id}")
////    public ResponseEntity<UserResponse> findById(@PathVariable UUID id) {
////        User user = userRepository.findById(id)
////                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + id));
////        return ResponseEntity.ok(toResponse(user));
////    }
////
////    /**
////     * DELETE /api/auth/users/{id} — Désactive l'utilisateur (soft).
////     */
////    @DeleteMapping("/{id}")
////    public ResponseEntity<Void> disable(@PathVariable UUID id) {
////        User user = userRepository.findById(id)
////                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + id));
////
////        // Désactiver dans Keycloak
////        if (user.getKeycloakId() != null) {
////            keycloakAdminService.disableUser(user.getKeycloakId());
////        }
////
////        // Désactiver en BDD locale
////        user.setIsActive(false);
////        userRepository.save(user);
////        log.info("Utilisateur {} désactivé", id);
////
////        return ResponseEntity.noContent().build();
////    }
////
////    /**
////     * PATCH /api/auth/users/{id}/enable — Réactive un utilisateur.
////     */
////    @PatchMapping("/{id}/enable")
////    public ResponseEntity<UserResponse> enable(@PathVariable UUID id) {
////        User user = userRepository.findById(id)
////                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + id));
////
////        if (user.getKeycloakId() != null) {
////            keycloakAdminService.enableUser(user.getKeycloakId());
////        }
////
////        user.setIsActive(true);
////        User saved = userRepository.save(user);
////        return ResponseEntity.ok(toResponse(saved));
////    }
////

}
