package net.isicod.erp.authuserservice.controller;

import lombok.RequiredArgsConstructor;
import net.isicod.erp.authuserservice.dto.response.RoleResponseDTO;
import net.isicod.erp.authuserservice.service.RoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {
//
//    private final RoleService roleService;
//
//    @GetMapping("/all")
//    @PreAuthorize("hasAuthority('ADMIN_GLOBAL_ROLE_VIEW')")
//    public ResponseEntity<List<RoleResponseDTO>> getAllRoles() {
//        return ResponseEntity.ok(roleService.getAllRoles());
//    }
}