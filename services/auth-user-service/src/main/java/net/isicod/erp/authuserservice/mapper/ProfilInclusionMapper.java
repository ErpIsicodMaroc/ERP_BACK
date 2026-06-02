package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.request.ProfilInclusionRequest;
import net.isicod.erp.authuserservice.dto.response.ProfilInclusionResponse;
import net.isicod.erp.authuserservice.entity.ProfilInclusion;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ProfilInclusionMapper {

    @Mapping(target = "profilParentId", source = "profilParent.id")
    @Mapping(target = "profilParentLibelle", source = "profilParent.libelle")
    @Mapping(target = "profilInclusId", source = "profilInclus.id")
    @Mapping(target = "profilInclusLibelle", source = "profilInclus.libelle")
    ProfilInclusionResponse toResponse(ProfilInclusion profilInclusion);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profilParent", ignore = true)
    @Mapping(target = "profilInclus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    ProfilInclusion toEntity(ProfilInclusionRequest request);
}
