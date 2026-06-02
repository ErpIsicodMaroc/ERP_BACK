package net.isicod.erp.projetservice.mapper;



import net.isicod.erp.projetservice.dto.request.CreateMembreEquipeRequest;
import net.isicod.erp.projetservice.dto.request.UpdateMembreEquipeRequest;
import net.isicod.erp.projetservice.dto.response.MembreEquipeResponse;
import net.isicod.erp.projetservice.dto.response.UserResponse;
import net.isicod.erp.projetservice.entity.MembreEquipe;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(componentModel = "spring")
public interface MembreEquipeMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "utilisateurId", source = "utilisateurId")
    MembreEquipe toEntity(CreateMembreEquipeRequest request);

    @BeanMapping(ignoreByDefault = true)
    void updateEntity(UpdateMembreEquipeRequest request, @MappingTarget MembreEquipe existingMembreEquipe );

//    @Mapping(target = "roleProjetId", source = "roleProjet.id")
//    @Mapping(target = "roleProjetLabel", source = "roleProjet.label")
//    @Mapping(target = "utilisateurNom",  ignore = true)
//    @Mapping(target = "utilisateurEmail", ignore = true)
//    MembreEquipeResponse toResponse(MembreEquipe membreEquipe);

    @Mapping(target = "id", source = "membreEquipe.id")
    @Mapping(target = "utilisateurId", source = "membreEquipe.utilisateurId")
    @Mapping(target = "roleProjetId", source = "membreEquipe.roleProjet.id")
    @Mapping(target = "roleProjetLabel", source = "membreEquipe.roleProjet.label")
    @Mapping(target = "utilisateurNom", source = "userResponse.nom")
    @Mapping(target = "utilisateurPrenom", source = "userResponse.prenom")
    @Mapping(target = "utilisateurEmail", source = "userResponse.email")
    MembreEquipeResponse toResponse(MembreEquipe membreEquipe,UserResponse userResponse);
}
