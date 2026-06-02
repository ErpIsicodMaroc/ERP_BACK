//package net.isicod.erp.authuserservice.service.impl;
//
//import lombok.RequiredArgsConstructor;
//import net.isicod.erp.authuserservice.dto.response.RoleResponseDTO;
//import net.isicod.erp.authuserservice.mapper.RoleMapper;
//import net.isicod.erp.authuserservice.service.RoleService;
//import org.keycloak.admin.client.Keycloak;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class RoleServiceImpl implements RoleService {
//
//    private final Keycloak keycloak;
//    private final RoleMapper roleMapper;
//
//    @Value("${keycloak.realm}")
//    private String realmName;
//
//    @Override
//    public List<RoleResponseDTO> getAllRoles() {
//        return keycloak.realm(realmName)
//                .roles()
//                .list()
//                .stream()
//                .map(roleMapper::toDTO)
//                .collect(Collectors.toList());
//    }
//}