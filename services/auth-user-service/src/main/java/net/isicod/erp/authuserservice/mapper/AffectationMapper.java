package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.request.AffectationRequest;
import net.isicod.erp.authuserservice.dto.response.AffectationResponse;
import net.isicod.erp.authuserservice.entity.Affectation;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface AffectationMapper {

    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    @Mapping(target = "utilisateurNomComplet", expression = "java(affectation.getUtilisateur() != null ? affectation.getUtilisateur().getNom() + \" \" + affectation.getUtilisateur().getPrenom() : null)")
    @Mapping(target = "profilStandardId", source = "profilStandard.id")
    @Mapping(target = "profilStandardLibelle", source = "profilStandard.libelle")
    AffectationResponse toResponse(Affectation affectation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    @Mapping(target = "profilStandard", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    Affectation toEntity(AffectationRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    @Mapping(target = "profilStandard", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntityFromRequest(AffectationRequest request, @MappingTarget Affectation affectation);
}
