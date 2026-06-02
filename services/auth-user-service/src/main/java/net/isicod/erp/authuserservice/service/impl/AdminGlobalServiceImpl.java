//
//package net.isicod.erp.authuserservice.service.impl;
//
//import co.elastic.clients.elasticsearch.security.get_token.UserRealm;
//import jakarta.persistence.EntityNotFoundException;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import net.isicod.erp.authuserservice.dto.request.CreateUserRequest;
//import net.isicod.erp.authuserservice.dto.request.UpdateUserRequest;
//import net.isicod.erp.authuserservice.dto.response.UserResponse;
//import net.isicod.erp.authuserservice.entity.Departement;
//import net.isicod.erp.authuserservice.entity.Profil;
//import net.isicod.erp.authuserservice.entity.Tenant;
//import net.isicod.erp.authuserservice.entity.Utilisateur;
//import net.isicod.erp.authuserservice.mapper.UserMapper;
//import net.isicod.erp.authuserservice.repository.*;
//import net.isicod.erp.authuserservice.service.KeycloakAdminService;
//import net.isicod.erp.authuserservice.service.AdminGlobalService;
//import org.keycloak.admin.client.Keycloak;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
//import org.springframework.stereotype.Service;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class AdminGlobalServiceImpl implements AdminGlobalService {
//
//    private final UserMapper userMapper;
//
//    private final AdminGlobalRepository userRepository;
//    private final ProfilRepository profilRepository;
//    private final DepartementRepository departementRepository;
//    private final KeycloakAdminService keycloakAdminService;
//
//    private final JavaMailSender mailSender;
//
//    public UserResponse createUserByAdminGlobal(CreateUserRequest request ) {
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Jwt jwt = (Jwt) authentication.getPrincipal();
//        String adminKeycloakId = jwt.getSubject();
//
//        Utilisateur admin = userRepository.findByKeycloakId(adminKeycloakId).orElseThrow(null);
//
//        Tenant tenant = admin.getTenant();
//
//        if (userRepository.existsByEmail(request.getEmail())) {
//            throw new IllegalArgumentException("Un utilisateur avec cet email existe déjà");
//        }
//
//        Departement departement = departementRepository
//                .findById(request.getDepartementId())
//                .orElseThrow(() -> new EntityNotFoundException("Departement introuvable"));
//
//
//        Set<Profil> profils = new HashSet<>(profilRepository.findAllById(request.getProfilIds()));
//        if (profils.size() != request.getProfilIds().size()) {
//            throw new EntityNotFoundException("Un ou plusieurs profils introuvables");
//        }
//
//        for(Profil profil : profils){
//            if (!keycloakAdminService.isAdminDepartement(profil.getKeycloakGroupId()) &&
//                    !profil.getDepartement().getId().equals(departement.getId())) {
//                throw new IllegalArgumentException(
//                        "Le profil '" + profil.getProfilName() + "' n'appartient pas au département " + departement.getName()
//                );
//            }
//        }
//
//        String keycloakId = keycloakAdminService.createUser(request);
//
//        var user = userMapper.toEntity(request);
//        user.setKeycloakId(keycloakId);
//        user.setDepartement(departement);
//        user.setTenant(tenant);
//        user.setProfils(profils);
//
//        try {
//            userRepository.save(user);
//        } catch (Exception e) {
//            keycloakAdminService.deleteUser(keycloakId);
//            throw new IllegalStateException("Erreur lors de la création de l'utilisateur");
//        }
//
//        try {
//            keycloakAdminService.sendActivationEmail(keycloakId);
//        } catch (Exception e) {
//            log.error("Email non envoyé pour: {}", keycloakId);
//        }
//
//        return userMapper.toResponse(user);
//    }
//
//    @Override
//    public UserResponse assignProfileToUser(UUID profilId ,UUID userId) {
//
//        Utilisateur user = userRepository.findByIdAndDeletedFalse(userId)
//                .orElseThrow( () -> new EntityNotFoundException("Utilisateur introuvable"));
//
//        Profil newProfil = profilRepository.findById(profilId)
//                .orElseThrow( () -> new EntityNotFoundException("profil introuvable"));
//
//
//        boolean dejaAssigne = user.getProfils().stream()
//                .anyMatch(profil -> profilId.equals(profil.getId()));
//
//        if (dejaAssigne) {
//            throw new IllegalStateException("Ce profil est déjà assigné à cet utilisateur");
//        }
//        if (!keycloakAdminService.isAdminDepartement(newProfil.getKeycloakGroupId()) &&
//                !newProfil.getDepartement().getId().equals(user.getDepartement().getId())) {
//            throw new IllegalArgumentException(
//                    "Le profil '" + newProfil.getProfilName() + "' n'appartient pas au département " + user.getDepartement().getName()
//            );
//        }
//
//        user.getProfils().add(newProfil);
//        userRepository.save(user);
//
//        keycloakAdminService.assignProfile(user.getKeycloakId(),newProfil);
//
//        return userMapper.toResponse(user);
//    }
//
//    @Override
//    public UserResponse assignProfilesToUser(Set<UUID> profilsIds ,UUID userId) {
//
//        Utilisateur user = userRepository.findByIdAndDeletedFalse(userId)
//                .orElseThrow( () -> new EntityNotFoundException("Utilisateur introuvable"));
//
//        Set<Profil> newProfils = new HashSet<>(profilRepository.findAllById(profilsIds));
//        if(newProfils.size() != profilsIds.size()){
//            throw new EntityNotFoundException("Un ou plusieurs profils introuvables");
//        }
//
//        for(Profil profil : newProfils){
//            if (!keycloakAdminService.isAdminDepartement(profil.getKeycloakGroupId()) &&
//                    !profil.getDepartement().getId().equals(user.getDepartement().getId())) {
//                throw new IllegalArgumentException(
//                    "Le profil '" + profil.getProfilName() + "' n'appartient pas au département " + user.getDepartement().getName()
//                );
//            }
//        }
//
//        for (Profil newProfil : newProfils) {
//            boolean dejaAssigne = user.getProfils().stream()
//                    .anyMatch(existingProfil -> existingProfil.getId().equals(newProfil.getId()));
//
//            if (dejaAssigne) {
//                throw new IllegalStateException(
//                        "Le profil '" + newProfil.getProfilName() + "' est déjà assigné à cet utilisateur"
//                );
//            }
//        }
//
//        keycloakAdminService.assignProfiles(user.getKeycloakId(),newProfils);
//
//        user.getProfils().addAll(newProfils);
//
//        userRepository.save(user);
//
//        return userMapper.toResponse(user);
//    }
//
//    @Override
//    public UserResponse removeProfileFromUser(UUID profileId, UUID userId){
//
//        Utilisateur user = userRepository.findByIdAndDeletedFalse(userId)
//                .orElseThrow( () -> new EntityNotFoundException("Utilisateur introuvable"));
//        Profil profil = profilRepository.findById(profileId)
//                .orElseThrow( () -> new EntityNotFoundException("Profile introuvable"));
//
//        if(user.getProfils().size() == 1){
//            throw new IllegalStateException("Impossible de supprimer ce profil car l'utilisateur doit avoir au moins un profil assigné");
//        }
//        if(keycloakAdminService.isAdminDepartement(profil.getKeycloakGroupId())){
//            UUID departementId = user.getDepartement().getId();
//            List<Utilisateur> departementAdmins = userRepository.findByProfils_IdAndDepartement_IdAndDeletedFalse(profileId,departementId);
//            if(departementAdmins.size() == 1){
//                throw new IllegalStateException("Impossible de supprimer ce profil car il n'y a pas d'autre administrateur pour ce département");
//            }
//        }
//        keycloakAdminService.removeProfileFromUser(user.getKeycloakId(), profil.getKeycloakGroupId());
//        user.getProfils().remove(profil);
//        userRepository.save(user);
//
//        return userMapper.toResponse(user);
//
//    }
//
//
//    @Override
//    public UserResponse updateUserByAdminGlobal(UpdateUserRequest updateUserRequest,UUID userId) {
//
//        Utilisateur existingUser = userRepository.findByIdAndDeletedFalse(userId)
//                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
//
//        Departement newDepartement = departementRepository.findById(updateUserRequest.getDepartementId())
//                .orElseThrow(() -> new EntityNotFoundException("Departement introuvable"));
//
//        Set<Profil> newProfils = new HashSet<>(profilRepository.findAllById(updateUserRequest.getProfilsIds()));
//
//        if(newProfils.size() != updateUserRequest.getProfilsIds().size()){
//            throw new IllegalArgumentException("Un ou plusieurs profils introuvables");
//        }
//
//        for(Profil profil : newProfils){
//            if (!keycloakAdminService.isAdminDepartement(profil.getKeycloakGroupId()) &&
//                    !profil.getDepartement().getId().equals(newDepartement.getId())) {
//                throw new IllegalArgumentException(
//                        "Le profil '" + profil.getProfilName() + "' n'appartient pas au département " + newDepartement.getName()
//                );
//            }
//        }
//
//        if(newDepartement.getId().equals(existingUser.getDepartement().getId())){
//            boolean userIsAdminDepartement = existingUser.getProfils().stream()
//                    .anyMatch(profil -> keycloakAdminService.isAdminDepartement(profil.getKeycloakGroupId()));
//
//            boolean newProfilsHasAdminDepartement = newProfils.stream()
//                    .anyMatch(profil -> keycloakAdminService.isAdminDepartement(profil.getKeycloakGroupId()));
//
//            if (userIsAdminDepartement && !newProfilsHasAdminDepartement) {
//                UUID departementId = existingUser.getDepartement().getId();
//                Profil adminProfil = existingUser.getProfils().stream()
//                        .filter(p -> keycloakAdminService.isAdminDepartement(p.getKeycloakGroupId()))
//                        .findFirst().get();
//
//                List<Utilisateur> departementAdmins = userRepository.findByProfils_IdAndDepartement_IdAndDeletedFalse(
//                        adminProfil.getId(),
//                        departementId
//                );
//                if(departementAdmins.size() == 1){
//                    throw new IllegalStateException("Cet utilisateur est le seul administrateur du département, veuillez conserver le profil '" + adminProfil.getProfilName() + "' dans la liste des profils");
//                }
//
//            }
//        }
//
//        userMapper.updateEntity(updateUserRequest, existingUser);
//        existingUser.setDepartement(newDepartement);
//        existingUser.setProfils(newProfils);
//
//        keycloakAdminService.updateUser(updateUserRequest,existingUser.getKeycloakId());
//
//        userRepository.save(existingUser);
//
//        return userMapper.toResponse(existingUser);
//    }
//
//    @Override
//    public List<UserResponse> getDepartementAdmins(UUID departementId) {
//
//        List<Profil> profils = profilRepository.findAll();
//
//        Profil profilAdminDepartement = profils.stream()
//                .filter(profil -> keycloakAdminService.isAdminDepartement(profil.getKeycloakGroupId()))
//                .findFirst()
//                .orElseThrow(() -> new EntityNotFoundException("Ce département n'a aucun profil administrateur"));
//
//        List<Utilisateur> departementAdmins = userRepository.findByProfils_IdAndDepartement_IdAndDeletedFalse(profilAdminDepartement.getId() ,departementId);
//        if(departementAdmins.isEmpty()){
//            throw new EntityNotFoundException("Ce département n'a aucun administrateur");
//        }
//
//        List <UserResponse> departementAdminsResponse = departementAdmins
//                .stream()
//                .map(userMapper::toResponse)
//                .collect(Collectors.toList());
//
//        return departementAdminsResponse ;
//    }
//
//    @Override
//    public List<UserResponse> getAllAdmins() {
//
//        Profil profilAdminDepartement = profilRepository.findAll().stream()
//                .filter(profil -> keycloakAdminService.isAdminDepartement(profil.getKeycloakGroupId()))
//                .findFirst()
//                .orElseThrow(() -> new EntityNotFoundException("Profil Admin Departement n'exist pas"));
//
//        List <Utilisateur> allAdmins = userRepository.findByProfils_IdAndDeletedFalse(profilAdminDepartement.getId());
//        if(allAdmins.isEmpty()){
//            throw new EntityNotFoundException("Pas d'admin départements");
//        }
//
//        List<UserResponse> users = allAdmins.stream()
//                .map(userMapper :: toResponse)
//                .collect(Collectors.toList());
//
//        return users;
//    }
//
//
//    @Override
//    public UserResponse getUser(UUID userId) {
//        Utilisateur user = userRepository.findByIdAndDeletedFalse(userId)
//                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
//
//        return userMapper.toResponse(user);
//    }
//
//    @Override
//    public List<UserResponse> getUsersByDepartement(UUID departementId) {
//        List<Utilisateur> users = userRepository.findAllByDepartement_IdAndDeletedFalse(departementId);
//        if(users.isEmpty()){
//            throw new EntityNotFoundException("Ce département n'a aucun utilisateur");
//        }
//        List<UserResponse> userResponses = users.stream()
//                .map(userMapper:: toResponse)
//                .collect(Collectors.toList());
//
//        return userResponses;
//    }
//
//    @Override
//    public List<UserResponse> getAllUsers(){
//        List<Utilisateur> users = userRepository.findByDeletedFalse();
//        if(users.isEmpty()){
//            throw new EntityNotFoundException("Aucun utilisateur");
//        }
//        List<UserResponse> userResponses = users.stream()
//                .map(userMapper:: toResponse)
//                .collect(Collectors.toList());
//
//        return userResponses;
//    }
//
//    @Override
//    public void deleteUser(UUID userId){
//        Utilisateur user = userRepository.findByIdAndDeletedFalse(userId)
//                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Jwt jwt = (Jwt) authentication.getPrincipal();
//        String deletedByKeycloakId = jwt.getSubject();
//
//        keycloakAdminService.disableUser(user.getKeycloakId());
//        user.softDelete(deletedByKeycloakId);
//
//        userRepository.save(user);
//    }
//
//
//    @Override
//    public UserResponse restoreUser(UUID userId){
//
//        Utilisateur deletedUser = userRepository.findById(userId)
//                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
//
//        deletedUser.restore();
//
//        keycloakAdminService.enableUser(deletedUser.getKeycloakId());
//
//        userRepository.save(deletedUser);
//
//        return userMapper.toResponse(deletedUser);
//    }
//
//    @Override
//    public List<UserResponse> getDeletedUsers() {
//
//        List<Utilisateur> deltedUsers = userRepository.findByDeletedTrue();
//        if(deltedUsers.isEmpty()){
//            throw new EntityNotFoundException("Aucun utilisateur supprimé trouvé");
//        }
//        List<UserResponse> users = deltedUsers.stream()
//                .map(userMapper :: toResponse)
//                .collect(Collectors.toList());
//
//        return users;
//    }
//
//    @Override
//    public void ResendActivationEmail(UUID userId){
//
//        Utilisateur user = userRepository.findByIdAndDeletedFalse(userId)
//                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
//
//        keycloakAdminService.sendActivationEmail(user.getKeycloakId());
//
//    }
//
//    @Override
//    public void requestReactivation(String email){
//
//        log.info("Email >>>>>>>>>>>>>>>>>>>>>>>>>>> {}", email);
//
//        Utilisateur user = userRepository.findByEmailAndDeletedFalse(email)
//                .orElseThrow(() -> new EntityNotFoundException("Aucun compte trouvé"));
//
//
//        Utilisateur createdBy = userRepository.findByKeycloakId(user.getCreatedBy())
//                .orElseThrow(() -> new EntityNotFoundException("Uilisateur introuvable"));
//
//        SimpleMailMessage message = new SimpleMailMessage();
//
//        message.setTo(createdBy.getEmail()); // not user.getEmail()
//        message.setSubject("Demande de réactivation de compte");
//        message.setText(
//                "Bonjour,\n\n" +
//                        "L'utilisateur " + user.getPrenom() + " " + user.getNom() +
//                        " (" + user.getEmail() + ") demande un nouveau lien d'activation.\n\n" +
//                        "Veuillez lui renvoyer un lien d'activation depuis l'application."
//        );
//
//        mailSender.send(message);
//
//    }
//
//    @Override
//    public void changeEmail(String email , UUID userId){
//        Utilisateur user = userRepository.findByIdAndDeletedFalse(userId)
//                .orElseThrow(()-> new EntityNotFoundException("Utilisateur introuvable"));
//
//        System.out.println("Hello this is my string  "+email);
//        log.info("Hello this is my string {}", email);
//
//        keycloakAdminService.updateEmail(email , user.getKeycloakId());
//        user.setEmail(email);
//        userRepository.save(user);
//
//    }
//
//    @Override
//    public UserResponse getUserByKeycloakId(String userKeycloakId){
//
//        Utilisateur user = userRepository.getUserByKeycloakIdAndDeletedFalse(userKeycloakId)
//                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
//
//        return  userMapper.toResponse(user);
//    }
//
//
//}
//
