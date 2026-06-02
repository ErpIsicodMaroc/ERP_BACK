package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.request.IncompatibiliteProfilRequest;
import net.isicod.erp.authuserservice.dto.response.IncompatibiliteProfilResponse;
import net.isicod.erp.authuserservice.entity.IncompatibiliteProfil;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface IncompatibiliteProfilMapper {

    @Mapping(target = "profilAId", source = "profilA.id")
    @Mapping(target = "profilALibelle", source = "profilA.libelle")
    @Mapping(target = "profilBId", source = "profilB.id")
    @Mapping(target = "profilBLibelle", source = "profilB.libelle")
    IncompatibiliteProfilResponse toResponse(IncompatibiliteProfil incompatibiliteProfil);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profilA", ignore = true)
    @Mapping(target = "profilB", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    IncompatibiliteProfil toEntity(IncompatibiliteProfilRequest request);
}
