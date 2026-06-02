package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.request.ContenirRequest;
import net.isicod.erp.authuserservice.dto.response.ContenirResponse;
import net.isicod.erp.authuserservice.entity.Contenir;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        uses = {JustificationMapper.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ContenirMapper {

    @Mapping(target = "profilId", source = "profil.id")
    @Mapping(target = "profilLibelle", source = "profil.libelle")
    @Mapping(target = "roleId", source = "role.id")
    @Mapping(target = "roleLabel", source = "role.label")
    ContenirResponse toResponse(Contenir contenir);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profil", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    Contenir toEntity(ContenirRequest request);
}
