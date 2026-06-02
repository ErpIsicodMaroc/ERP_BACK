package net.isicod.erp.projetservice.mapper;


import net.isicod.erp.projetservice.dto.request.CreateProjetRequest;
import net.isicod.erp.projetservice.dto.request.UpdateProjetRequest;
import net.isicod.erp.projetservice.dto.response.ProjetResponse;
import net.isicod.erp.projetservice.entity.Projet;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProjetMapper {


    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nom",  source = "nom")
    @Mapping(target = "cleUnique", source = "cleUnique")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "budgetEstime", source = "budgetEstime")
    @Mapping(target = "methodologie", source = "methodologie")
    @Mapping(target = "dateDebut", source = "dateDebut")
    @Mapping(target = "dateFinPrevue", source = "dateFinPrevue")
    Projet toEntity(CreateProjetRequest request);


    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nom",  source = "nom")
    @Mapping(target = "cleUnique",  source = "cleUnique")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "budgetEstime", source = "budgetEstime")
    @Mapping(target = "budgetReel", source = "budgetReel")
    @Mapping(target = "methodologie", source = "methodologie")
    @Mapping(target = "dateDebut", source = "dateDebut")
    @Mapping(target = "dateFinPrevue", source = "dateFinPrevue")
    @Mapping(target = "dateFinReelle", source = "dateFinReelle")
    void updateEntity(UpdateProjetRequest request , @MappingTarget Projet existingProjet);


    @Mapping(target = "statutId", source = "statut.id")
    @Mapping(target = "statutLabel", source = "statut.label")
    ProjetResponse toResponse(Projet projet);

}
