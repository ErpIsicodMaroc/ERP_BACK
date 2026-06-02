package net.isicod.erp.authuserservice.service;

import net.isicod.erp.authuserservice.dto.response.RoleResponseDTO;
import java.util.List;

public interface RoleService {
    List<RoleResponseDTO> getAllRoles();
}