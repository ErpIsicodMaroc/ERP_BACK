//package net.isicod.erp.authuserservice.service.impl;
//
//import jakarta.persistence.EntityNotFoundException;
//import net.isicod.erp.authuserservice.dto.request.DepartementRequest;
//import net.isicod.erp.authuserservice.entity.Utilisateur;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.oauth2.jwt.Jwt;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import net.isicod.erp.authuserservice.dto.response.DepartementResponse;
//import net.isicod.erp.authuserservice.entity.Departement;
//import net.isicod.erp.authuserservice.entity.Tenant;
//import net.isicod.erp.authuserservice.mapper.DepartementMapper;
//import net.isicod.erp.authuserservice.repository.*;
//import net.isicod.erp.authuserservice.service.DepartementService;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
//import org.springframework.stereotype.Service;
//
//
//import java.time.LocalDateTime;
//import java.util.*;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class DepartementServiceImpl implements DepartementService {
//
//    private final DepartementRepository  departementRepository;
//    private final TenantRepository tenantRepository;
//    private final DepartementMapper departementMapper;
//    private final UserRepository userRepository;
//    private final ProfilRepository profilRepository;
//
//    @Override
//    public DepartementResponse createDepartement(DepartementRequest departementRequest) {
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Jwt jwt = (Jwt) authentication.getPrincipal();
//        String adminKeycloakId = jwt.getSubject();
//
//        Utilisateur admin = userRepository.findByKeycloakId(adminKeycloakId).orElseThrow(null);
//
//        Tenant tenant = admin.getTenant();
//
//        if(departementRepository.existsByNameIgnoreCaseAndDeletedFalse(departementRequest.getName())){
//            throw new IllegalStateException("Ce nom de département est déjà utilisé");
//        }
//
//        var departement = departementMapper.toEntity(departementRequest);
//
//        departement.setTenant(tenant);
//
//        departementRepository.save(departement);
//
//        return departementMapper.toResponse(departement);
//    }
//
//    @Override
//    public List<DepartementResponse> getDepartements(){
//
//        List<Departement> departements = departementRepository.findByDeletedFalse();
//        List <DepartementResponse> departementResponses = new ArrayList<>();
//
//        for (Departement departement: departements){
//            departementResponses.add(departementMapper.toResponse(departement));
//        }
//        return departementResponses;
//    }
//
//    @Override
//    public DepartementResponse getDepartement(UUID departementId){
//
//        Departement departement = departementRepository
//                .findByIdAndDeletedFalse(departementId)
//                .orElseThrow(() -> new EntityNotFoundException("Département introuvable"));
//
//
//        return departementMapper.toResponse(departement);
//    }
//
//    @Override
//    public DepartementResponse updateDepartement(DepartementRequest updtedDepartement, UUID departementId){
//
//        Departement departement = departementRepository.findByIdAndDeletedFalse(departementId)
//                .orElseThrow(() -> new EntityNotFoundException("Département introuvable"));
//
//        if(departementRepository.existsByNameIgnoreCaseAndDeletedFalse(departement.getName())){
//            throw new IllegalStateException("Ce nom de département est déjà utilisé");
//        }
//
//        departementMapper.updateEntity(updtedDepartement , departement);
//
//        departementRepository.save(departement);
//
//        return departementMapper.toResponse(departement);
//    }
//
//
//    @Override
//    public void deleteDepartement(UUID departementId) {
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Jwt jwt = (Jwt) authentication.getPrincipal();
//        String CurrentUserKeycloakId = jwt.getSubject();
//
//        Departement departement = departementRepository
//                .findByIdAndDeletedFalse(departementId)
//                .orElseThrow(() -> new EntityNotFoundException("Département introuvable"));
//
//        boolean hasUsers = userRepository.existsByDepartementId(departementId);
//        boolean hasProfils = profilRepository.existsByDepartementId(departementId);
//
//        if(hasProfils || hasUsers){
//            throw new IllegalStateException("Suppression impossible : ce département est associé à des utilisateurs ou des profils");
//        }
//
//        departement.softDelete(CurrentUserKeycloakId);
//
//        departementRepository.save(departement);
//    }
//}
//
