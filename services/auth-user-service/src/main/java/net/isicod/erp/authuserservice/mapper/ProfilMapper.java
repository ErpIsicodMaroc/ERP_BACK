package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.request.ProfilRequest;
import net.isicod.erp.authuserservice.dto.response.ProfilResponse;
import net.isicod.erp.authuserservice.entity.ProfilStandard;
import net.isicod.erp.authuserservice.entity.Contenir;
import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(
        componentModel = "spring",
        uses = {RoleMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ProfilMapper {

    @Mapping(target = "roleNames", source = "contenus")
    ProfilResponse toResponse(ProfilStandard profil);

    default Set<String> mapContenirToRoleNames(Set<Contenir> contenus) {
        if (contenus == null) return null;
        return contenus.stream()
                .map(contenir -> contenir.getRole().getLabel())
                .collect(Collectors.toSet());
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "keycloakGroupId", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    ProfilStandard toEntity(ProfilRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "keycloakGroupId", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntityFromRequest(ProfilRequest request, @MappingTarget ProfilStandard profil);
}