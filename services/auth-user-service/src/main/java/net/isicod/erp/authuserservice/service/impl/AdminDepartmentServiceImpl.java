//package net.isicod.erp.authuserservice.service.impl;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import net.isicod.erp.authuserservice.dto.request.CreateUserRequest;
//import net.isicod.erp.authuserservice.dto.request.UpdateUserRequest;
//import net.isicod.erp.authuserservice.dto.response.UserResponse;
//import net.isicod.erp.authuserservice.entity.Departement;
//import net.isicod.erp.authuserservice.entity.Profil;
//import net.isicod.erp.authuserservice.entity.Tenant;
//import net.isicod.erp.authuserservice.entity.Utilisateur;
//import net.isicod.erp.authuserservice.entity.enums.StatutCompte;
//import net.isicod.erp.authuserservice.mapper.UserMapper;
//import net.isicod.erp.authuserservice.repository.DepartementRepository;
//import net.isicod.erp.authuserservice.repository.ProfilRepository;
//import net.isicod.erp.authuserservice.repository.TenantRepository;
//import net.isicod.erp.authuserservice.repository.UserRepository;
//import net.isicod.erp.authuserservice.service.KeycloakAdminService;
//import net.isicod.erp.authuserservice.service.AdminDepartmentService;
//import net.isicod.erp.authuserservice.service.ProfilService;
//import org.keycloak.admin.client.Keycloak;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.access.AccessDeniedException;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Objects;
//import java.util.Set;
//import java.util.UUID;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class
//AdminDepartmentServiceImpl implements AdminDepartmentService {
//
//
//    private final Keycloak keycloakAdmin;
//    private final UserMapper userMapper;
//
//    @Value("${keycloak.realm}")
//    private String realm;
//
//    private final UserRepository userRepository;
//    private final ProfilRepository profilRepository;
//    private final DepartementRepository departementRepository;
//    private final TenantRepository tenantRepository;
//    private final KeycloakAdminService keycloakAdminService;
//    private final ProfilService profilService;
//
//
//    @Override
//    public UserResponse createUserForDepartementAdmin(CreateUserRequest request, Jwt jwt) {
//        String currentKeycloakId = jwt.getSubject();
//        String currentUsername = jwt.getClaimAsString("preferred_username");
//        // Le token Keycloak contient les roles et les groupes de l'utilisateur.
//        // Le claim sub contient le keycloak_id, utilisé pour retrouver le Utilisateur en base.
//
//        Utilisateur currentUser = userRepository.findByKeycloakId(currentKeycloakId)
//                .or(() -> userRepository.findByEmail(currentUsername))
//                .orElseThrow(() -> new RuntimeException("Utilisateur courant introuvable"));
//
//        if (currentUser.getDepartement() == null) {
//            throw new RuntimeException("L'utilisateur courant n'est pas rattaché à un département");
//        }
//
//        UUID currentDepartementId = currentUser.getDepartement().getId();
//        request.setDepartementId(currentDepartementId);
//
//        if (request.getTenantId() == null) {
//            if (currentUser.getTenant() == null) {
//                throw new RuntimeException("Tenant introuvable pour l'utilisateur courant");
//            }
//            request.setTenantId(currentUser.getTenant().getId());
//        }
//
//        Departement departement = departementRepository
//                .findById(currentDepartementId)
//                .orElseThrow(() -> new RuntimeException("Departement introuvable"));
//
//        Tenant tenant = tenantRepository
//                .findById(request.getTenantId())
//                .orElseThrow(() -> new RuntimeException("Tenant introuvable"));
//
//        if (!Objects.equals(tenant.getId(), currentUser.getTenant() != null ? currentUser.getTenant().getId() : null)) {
//            throw new RuntimeException("Le tenant doit être le même que celui de l'admin département");
//        }
//
//        Set<Profil> profils = loadProfils(request);
//        ensureProfilsBelongToDepartement(profils, currentDepartementId);
//
//        String keycloakId = keycloakAdminService.createUser(request);
//        Utilisateur user = buildUser(request, departement, tenant, profils, keycloakId);
//        userRepository.save(user);
//        log.info("Utilisateur département créé avec keycloakId: {}", keycloakId);
//
//        return userMapper.toResponse(user);
//    }
//
//    private Set<Profil> loadProfils(CreateUserRequest request) {
//        if (request.getProfilIds() == null || request.getProfilIds().isEmpty()) {
//            return new HashSet<>();
//        }
//
//        Set<Profil> profils = new HashSet<>(profilRepository.findAllById(request.getProfilIds()));
//        if (profils.size() != request.getProfilIds().size()) {
//            throw new RuntimeException("Un ou plusieurs profils introuvables");
//        }
//        return profils;
//    }
//
//    private void ensureProfilsBelongToDepartement(Set<Profil> profils, java.util.UUID departementId) {
//        boolean invalid = profils.stream()
//                .anyMatch(profil -> profil.getDepartement() == null || !departementId.equals(profil.getDepartement().getId()));
//        if (invalid) {
//            throw new RuntimeException("Tous les profils doivent appartenir au département de l'admin");
//        }
//    }
//
//    private Utilisateur buildUser(CreateUserRequest request,
//                           Departement departement,
//                           Tenant tenant,
//                           Set<Profil> profils,
//                           String keycloakId) {
//        Utilisateur user = userMapper.toEntity(request);
//        user.setKeycloakId(keycloakId);
//        user.setDepartement(departement);
//        user.setTenant(tenant);
//        user.setProfils(profils);
//        return user;
//    }
//
//    @Override
//    @Transactional
//    public UserResponse updateUser(UUID userId, UpdateUserRequest request) {
//        Utilisateur currentUser = getCurrentDepartmentAdmin();
//        Utilisateur user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
//        ensureSameDepartement(user, currentUser);
//
//        if (request.getNom() != null) {
//            user.setNom(request.getNom());
//        }
//        if (request.getPrenom() != null) {
//            user.setPrenom(request.getPrenom());
//        }
//
//        user.setUpdatedAt(LocalDateTime.now());
//        user.setUpdatedBy(getCurrentUsername());
//
//        keycloakAdminService.updateUser(request, user.getKeycloakId());
//
//        Utilisateur updatedUser = userRepository.save(user);
//        return userMapper.toResponse(updatedUser);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<UserResponse> getUsersByDepartement(UUID departementId) {
//        Utilisateur currentUser = getCurrentDepartmentAdmin();
//        if (currentUser.getDepartement() == null || !departementId.equals(currentUser.getDepartement().getId())) {
//            throw new AccessDeniedException("Accès refusé : département différent");
//        }
//        return userRepository.findByDepartementIdAndDeletedFalse(departementId)
//                .stream()
//                .map(userMapper::toResponse)
//                .toList();
//    }
//
//    @Override
//    @Transactional
//    public UserResponse updateUserStatus(UUID userId, StatutCompte statut) {
//        Utilisateur currentUser = getCurrentDepartmentAdmin();
//        Utilisateur user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
//        ensureSameDepartement(user, currentUser);
//
//        if (statut == null) {
//            throw new RuntimeException("Le statut est obligatoire");
//        }
//
//        user.setStatut(statut);
//        if (statut == StatutCompte.SUPPRIME) {
//            user.softDelete(getCurrentUsername());
//        } else if (statut == StatutCompte.ACTIF) {
//            user.restore();
//        }
//
//        user.setUpdatedAt(LocalDateTime.now());
//        user.setUpdatedBy(getCurrentUsername());
//
//        Utilisateur updatedUser = userRepository.save(user);
//        return userMapper.toResponse(updatedUser);
//    }
//
//    private Utilisateur getCurrentDepartmentAdmin() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null || !authentication.isAuthenticated()) {
//            throw new AccessDeniedException("Utilisateur non authentifié");
//        }
//
//        String identity = authentication.getName();
//        return userRepository.findByKeycloakId(identity)
//                .or(() -> userRepository.findByEmail(identity))
//                .orElseThrow(() -> new AccessDeniedException("Utilisateur courant introuvable"));
//    }
//
//    private void ensureSameDepartement(Utilisateur targetUser, Utilisateur currentUser) {
//        if (targetUser.getDepartement() == null || currentUser.getDepartement() == null ||
//                !targetUser.getDepartement().getId().equals(currentUser.getDepartement().getId())) {
//            throw new AccessDeniedException("Accès refusé : département différent");
//        }
//    }
//
//    private String getCurrentUsername() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
//            return "system";
//        }
//        return authentication.getName();
//    }
//}
//
