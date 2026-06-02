//package net.isicod.erp.authuserservice.service.impl;
//
//import org.springframework.security.oauth2.jwt.Jwt;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import ma.erp.commons.dto.PageRequestDTO;
//import ma.erp.commons.dto.PageResponseDTO;
//import ma.erp.commons.exception.BusinessException;
//import ma.erp.commons.exception.ResourceNotFoundException;
//import net.isicod.erp.authuserservice.dto.request.ProfilRequest;
//import net.isicod.erp.authuserservice.dto.response.ProfilResponse;
//import net.isicod.erp.authuserservice.entity.Departement;
//import net.isicod.erp.authuserservice.entity.Profil;
//import net.isicod.erp.authuserservice.entity.Utilisateur;
//import net.isicod.erp.authuserservice.mapper.ProfilMapper;
//import net.isicod.erp.authuserservice.repository.DepartementRepository;
//import net.isicod.erp.authuserservice.repository.ProfilRepository;
//import net.isicod.erp.authuserservice.repository.UserRepository;
//import net.isicod.erp.authuserservice.service.KeycloakAdminService;
//import net.isicod.erp.authuserservice.service.ProfilService;
//import org.springframework.data.domain.Page;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//@Transactional
//public class ProfilServiceImpl implements ProfilService {
//
//    private final ProfilRepository profilRepository;
//    private final DepartementRepository departementRepository;
//    private final UserRepository userRepository;
//    private final ProfilMapper profilMapper;
//    private final KeycloakAdminService keycloakAdminService;
//
//    // Créer un profil ─────────────────────────────────────────
//
//    @Override
//    public ProfilResponse createProfil(ProfilRequest request) {
//        request.setProfilName(request.getProfilName().toUpperCase());
//        log.debug("Création du profil: {}", request.getProfilName());
//
//        Departement departement = departementRepository.findByIdActive(request.getDepartementId())
//                .orElseThrow(() -> new ResourceNotFoundException("Departement", request.getDepartementId()));
//
//        if (profilRepository.existsByProfilNameAndDepartement_IdAndDeletedFalse(
//                request.getProfilName(), request.getDepartementId())) {
//            throw new BusinessException("Un profil avec ce nom existe déjà dans ce département");
//        }
//
//        String keycloakGroupId = keycloakAdminService.createGroup(request.getProfilName());
//        log.info("Groupe Keycloak créé avec ID: {}", keycloakGroupId);
//
//        Profil profil = profilMapper.toEntity(request);
//        profil.setKeycloakGroupId(keycloakGroupId);
//        profil.setDepartement(departement);
//
//        Profil saved = profilRepository.save(profil);
//        log.info("Profil créé en BD avec ID: {}", saved.getId());
//
//        return profilMapper.toResponse(saved);
//    }
//
//    // Modifier un profil ─────────────────────────────────────
//
//    @Override
//    public ProfilResponse updateProfil(UUID id, ProfilRequest request) {
//
//        String profilName = request.getProfilName().trim().toUpperCase();
//        log.debug("Mise à jour du profil ID: {} avec nom: {}", id, profilName);
//
//        Profil existing = profilRepository.findByIdActive(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Profil", id));
//
//        Departement departement = departementRepository.findByIdActive(request.getDepartementId())
//                .orElseThrow(() -> new ResourceNotFoundException("Departement", request.getDepartementId()));
//
//        if (profilRepository.existsByProfilNameAndIdNot(profilName, id)) {
//            throw new BusinessException("Un profil avec ce nom existe déjà");
//        }
//
//        keycloakAdminService.updateGroup(existing.getKeycloakGroupId(), profilName);
//        log.info("Groupe Keycloak mis à jour: {}", existing.getKeycloakGroupId());
//
//        existing.setProfilName(profilName);
//        existing.setDepartement(departement);
//
//        Profil saved = profilRepository.save(existing);
//        log.info("Profil mis à jour en BD avec ID: {}", id);
//
//        return profilMapper.toResponse(saved);
//    }
//
//    // Supprimer un profil ─────────────────────────────────────
//
//    @Override
//    public void deleteProfil(UUID id) {
//        log.debug("Suppression du profil ID: {}", id);
//
//        Profil profil = profilRepository.findByIdActive(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Profil", id));
//
//        keycloakAdminService.deleteGroup(profil.getKeycloakGroupId());
//        log.info("Groupe Keycloak supprimé: {}", profil.getKeycloakGroupId());
//
//        profil.softDelete(getCurrentUser());
//        profilRepository.save(profil);
//        log.info("Profil soft-deleted en BD avec ID: {}", id);
//    }
//
//    // Consulter tous les profils ──────────────────────────────
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<ProfilResponse> getAllProfils() {
//        return profilRepository.findAllActive().stream()
//                .map(profilMapper::toResponse)
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public PageResponseDTO<ProfilResponse> getAllProfils(PageRequestDTO pageRequest) {
//        Page<Profil> page = profilRepository.findAllActive(pageRequest.toPageable());
//        List<ProfilResponse> content = page.getContent().stream()
//                .map(profilMapper::toResponse)
//                .collect(Collectors.toList());
//
//        return PageResponseDTO.<ProfilResponse>builder()
//                .content(content)
//                .page(page.getNumber())
//                .size(page.getSize())
//                .totalElements(page.getTotalElements())
//                .totalPages(page.getTotalPages())
//                .first(page.isFirst())
//                .last(page.isLast())
//                .empty(page.isEmpty())
//                .build();
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<ProfilResponse> getProfilsByDepartement(UUID departementId) {
//        departementRepository.findByIdActive(departementId)
//                .orElseThrow(() -> new ResourceNotFoundException("Departement", departementId));
//
//        return profilRepository.findByDepartementIdAndDeletedFalse(departementId).stream()
//                .map(profilMapper::toResponse)
//                .collect(Collectors.toList());
//    }
//    @Override
//    public void assignProfilToUser(UUID utilisateurId, UUID profilId) {
//        log.debug("Affectation du profil {} à l'utilisateur {}", profilId, utilisateurId);
//
//        Utilisateur user = userRepository.findByIdActive(utilisateurId)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", utilisateurId));
//
//        Profil profil = profilRepository.findByIdActive(profilId)
//                .orElseThrow(() -> new ResourceNotFoundException("Profil", profilId));
//
//        String adminKeycloakId = getCurrentUserKeycloakId();
//        Utilisateur admin = userRepository.findByKeycloakId(adminKeycloakId)
//                .orElseThrow(() -> new ResourceNotFoundException("Admin connecté introuvable", adminKeycloakId));
//
//        // Vérifier que l'admin a un département
//        if (admin.getDepartement() == null) {
//            throw new BusinessException("L'admin connecté n'est pas associé à un département");
//        }
//
//        UUID adminDeptId = admin.getDepartement().getId();
//
//        // Les 3 départements doivent être identiques
//        if (profil.getDepartement() == null ||
//                !profil.getDepartement().getId().equals(adminDeptId)) {
//            throw new BusinessException("Ce profil n'appartient pas à votre département");
//        }
//
//        if (user.getDepartement() == null ||
//                !user.getDepartement().getId().equals(adminDeptId)) {
//            throw new BusinessException("Cet utilisateur n'appartient pas à votre département");
//        }
//
//        if (user.getProfils().contains(profil)) {
//            throw new BusinessException("L'utilisateur possède déjà ce profil");
//        }
//
//        keycloakAdminService.addUserToGroup(user.getKeycloakId(), profil.getKeycloakGroupId());
//        log.info("Utilisateur {} ajouté au groupe Keycloak {}", user.getKeycloakId(), profil.getKeycloakGroupId());
//
//        user.getProfils().add(profil);
//        userRepository.save(user);
//        log.info("Profil {} affecté à l'utilisateur {} en BD", profilId, utilisateurId);
//    }
//
//    @Override
//    public void removeProfilFromUser(UUID utilisateurId, UUID profilId) {
//        log.debug("Retrait du profil {} de l'utilisateur {}", profilId, utilisateurId);
//
//        Utilisateur user = userRepository.findByIdActive(utilisateurId)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", utilisateurId));
//
//        Profil profil = profilRepository.findByIdActive(profilId)
//                .orElseThrow(() -> new ResourceNotFoundException("Profil", profilId));
//
//        String adminKeycloakId = getCurrentUserKeycloakId();
//        Utilisateur admin = userRepository.findByKeycloakId(adminKeycloakId)
//                .orElseThrow(() -> new ResourceNotFoundException("Admin connecté introuvable", adminKeycloakId));
//
//        if (admin.getDepartement() == null) {
//            throw new BusinessException("L'admin connecté n'est pas associé à un département");
//        }
//
//        UUID adminDeptId = admin.getDepartement().getId();
//
//        if (profil.getDepartement() == null ||
//                !profil.getDepartement().getId().equals(adminDeptId)) {
//            throw new BusinessException("Ce profil n'appartient pas à votre département");
//        }
//
//        if (user.getDepartement() == null ||
//                !user.getDepartement().getId().equals(adminDeptId)) {
//            throw new BusinessException("Cet utilisateur n'appartient pas à votre département");
//        }
//
//        if (!user.getProfils().contains(profil)) {
//            throw new BusinessException("L'utilisateur ne possède pas ce profil");
//        }
//
//        keycloakAdminService.removeUserFromGroup(user.getKeycloakId(), profil.getKeycloakGroupId());
//        log.info("Utilisateur {} retiré du groupe Keycloak {}", user.getKeycloakId(), profil.getKeycloakGroupId());
//
//        user.getProfils().remove(profil);
//        userRepository.save(user);
//        log.info("Profil {} retiré de l'utilisateur {} en BD", profilId, utilisateurId);
//    }
//    private String getCurrentUser() {
//        try {
//            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//
//            if (authentication == null || !authentication.isAuthenticated()) {
//                return "system";
//            }
//
//            // Lire preferred_username depuis le token JWT
//            if (authentication.getPrincipal() instanceof Jwt jwt) {
//                String username = jwt.getClaimAsString("preferred_username");
//                return username != null ? username : authentication.getName();
//            }
//
//            return authentication.getName();
//
//        } catch (Exception e) {
//            log.warn("Impossible de récupérer l'utilisateur courant: {}", e.getMessage());
//            return "system";
//        }
//    }
//    // Récupérer le keycloakId de l'admin connecté depuis le token
//    private String getCurrentUserKeycloakId() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication.getPrincipal() instanceof org.springframework.security.oauth2.jwt.Jwt jwt) {
//            return jwt.getSubject(); // jwt.sub = keycloakId
//        }
//        throw new BusinessException("Impossible de récupérer l'identité de l'admin connecté");
//    }
//}
