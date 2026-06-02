//package net.isicod.erp.authuserservice.service.impl;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import net.isicod.erp.authuserservice.dto.response.ProfileRolesResponse;
//import net.isicod.erp.authuserservice.entity.Profil;
//import net.isicod.erp.authuserservice.entity.Role;
//import net.isicod.erp.authuserservice.repository.ProfilRepository;
//import net.isicod.erp.authuserservice.repository.RoleRepository;
//import net.isicod.erp.authuserservice.service.KeycloakAdminService;
//import net.isicod.erp.authuserservice.service.ProfilRoleService;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.UUID;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class ProfilRoleServiceImpl implements ProfilRoleService {
//
//    private final ProfilRepository profilRepository;
//    private final RoleRepository roleRepository;
//    private final KeycloakAdminService keycloakAdminService;
//
//    @Override
//    @Transactional
//    public void assignRoleToProfil(UUID profilId, UUID roleId) {
//        Profil profil = profilRepository.findById(profilId)
//                .orElseThrow(() -> new RuntimeException("Profil introuvable"));
//
//        Role role = roleRepository.findById(roleId)
//                .orElseThrow(() -> new RuntimeException("Rôle introuvable"));
//
//        if (profil.getRoles().contains(role)) {
//            throw new RuntimeException("Ce rôle est déjà associé à ce profil");
//        }
//
//        keycloakAdminService.assignRealmRoleToGroup(
//                profil.getKeycloakGroupId(),
//                role.getKeycloakRoleId()
//        );
//
//        profil.getRoles().add(role);
//        profilRepository.save(profil);
//
//        log.info("Rôle {} associé au profil {}", role.getKeycloakRoleId(), profil.getProfilName());
//    }
//
//    @Override
//    @Transactional
//    public void removeRoleFromProfil(UUID profilId, UUID roleId) {
//        Profil profil = profilRepository.findById(profilId)
//                .orElseThrow(() -> new RuntimeException("Profil introuvable"));
//
//        Role role = roleRepository.findById(roleId)
//                .orElseThrow(() -> new RuntimeException("Rôle introuvable"));
//
//        if (!profil.getRoles().contains(role)) {
//            throw new RuntimeException("Ce rôle n'est pas associé à ce profil");
//        }
//
//        keycloakAdminService.removeRealmRoleFromGroup(
//                profil.getKeycloakGroupId(),
//                role.getKeycloakRoleId()
//        );
//
//        profil.getRoles().remove(role);
//        profilRepository.save(profil);
//
//        log.info("Rôle {} retiré du profil {}", role.getKeycloakRoleId(), profil.getProfilName());
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public ProfileRolesResponse getRolesByProfil(UUID profilId) {
//        Profil profil = profilRepository.findById(profilId)
//                .orElseThrow(() -> new RuntimeException("Profil introuvable"));
//
//        return keycloakAdminService.getProfileRoles(profil);
//    }
//}
