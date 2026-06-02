package net.isicod.erp.projetservice.mapper;


import net.isicod.erp.projetservice.dto.request.CreateCommentaireRequest;
import net.isicod.erp.projetservice.dto.request.UpdateCommentaireRequest;
import net.isicod.erp.projetservice.dto.response.CommentaireResponse;
import net.isicod.erp.projetservice.entity.Commentaire;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CommentaireMapper {


    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "contenu", source = "contenu")
    Commentaire toEntity(CreateCommentaireRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "contenu", source = "contenu")
    void updateEntity(UpdateCommentaireRequest request, @MappingTarget Commentaire existingCommentaire );

    @Mapping(target = "ticketId", source = "ticket.id")
    @Mapping(target = "membreEquipeId", source = "membreEquipe.id")
    @Mapping(target = "auteurUtilisateurId", source = "membreEquipe.utilisateurId")
    @Mapping(target = "auteurRoleProjetId", source = "membreEquipe.roleProjet.id")
    @Mapping(target = "auteurRoleProjetLabel", source = "membreEquipe.roleProjet.label")
    @Mapping(target = "auteurNom", ignore = true)
    @Mapping(target = "auteurPrenom", ignore = true)
    @Mapping(target = "auteurEmail", ignore = true)
    @Mapping(target = "modified", ignore = true)
    @Mapping(target = "modifiedLabel", ignore = true)
    @Mapping(target = "canUpdate", ignore = true)
    @Mapping(target = "canDelete", ignore = true)
    @Mapping(target = "mentions", ignore = true)
    CommentaireResponse toResponse(Commentaire commentaire);

}
