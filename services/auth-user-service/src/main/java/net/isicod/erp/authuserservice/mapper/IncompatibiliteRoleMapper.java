package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.request.IncompatibiliteRoleRequest;
import net.isicod.erp.authuserservice.dto.response.IncompatibiliteRoleResponse;
import net.isicod.erp.authuserservice.entity.IncompatibiliteRole;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface IncompatibiliteRoleMapper {

    @Mapping(target = "roleAId", source = "roleA.id")
    @Mapping(target = "roleALabel", source = "roleA.label")
    @Mapping(target = "roleBId", source = "roleB.id")
    @Mapping(target = "roleBLabel", source = "roleB.label")
    IncompatibiliteRoleResponse toResponse(IncompatibiliteRole incompatibiliteRole);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roleA", ignore = true)
    @Mapping(target = "roleB", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    IncompatibiliteRole toEntity(IncompatibiliteRoleRequest request);
}
