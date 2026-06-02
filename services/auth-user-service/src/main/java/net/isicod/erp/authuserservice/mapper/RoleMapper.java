package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.entity.Role;
import net.isicod.erp.authuserservice.dto.response.RoleResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface RoleMapper {
    @Mapping(target = "departementId", source = "departement.id")
    RoleResponseDTO toDTO(Role role);
}