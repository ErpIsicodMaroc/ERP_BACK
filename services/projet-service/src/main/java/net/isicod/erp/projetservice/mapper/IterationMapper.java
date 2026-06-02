package net.isicod.erp.projetservice.mapper;


import net.isicod.erp.projetservice.dto.request.CreateCommentaireRequest;
import net.isicod.erp.projetservice.dto.request.CreateIterationRequest;
import net.isicod.erp.projetservice.dto.request.UpdateCommentaireRequest;
import net.isicod.erp.projetservice.dto.request.UpdateIterationRequest;
import net.isicod.erp.projetservice.dto.response.CommentaireResponse;
import net.isicod.erp.projetservice.dto.response.IterationResponse;
import net.isicod.erp.projetservice.entity.Commentaire;
import net.isicod.erp.projetservice.entity.Iteration;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface IterationMapper {


    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nom", source = "nom")
    @Mapping(target = "dateDebut", source = "dateDebut")
    @Mapping(target = "dateFin", source = "dateFin")
    @Mapping(target = "objectif", source = "objectif")
    Iteration toEntity(CreateIterationRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nom", source = "nom")
    @Mapping(target = "dateDebut", source = "dateDebut")
    @Mapping(target = "dateFin", source = "dateFin")
    @Mapping(target = "objectif", source = "objectif")
    void updateEntity(UpdateIterationRequest request, @MappingTarget Iteration existingIteration );

    @Mapping(target = "statutId", source = "statut.id")
    @Mapping(target = "statutLabel", source = "statut.label")
    IterationResponse toResponse(Iteration iteration);
}
