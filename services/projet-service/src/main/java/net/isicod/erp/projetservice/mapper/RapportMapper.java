package net.isicod.erp.projetservice.mapper;

import net.isicod.erp.projetservice.dto.request.CreateRapportRequest;
import net.isicod.erp.projetservice.dto.request.UpdateRapportRequest;
import net.isicod.erp.projetservice.dto.response.RapportResponse;
import net.isicod.erp.projetservice.entity.Rapport;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RapportMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "donnees",  source = "donnees")
    @Mapping(target = "dateDebut", source = "dateDebut")
    @Mapping(target = "dateFin", source = "dateFin")
    Rapport toEntity(CreateRapportRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "donnees",  source = "donnees")
    @Mapping(target = "dateDebut", source = "dateDebut")
    @Mapping(target = "dateFin", source = "dateFin")
    void updateEntity(UpdateRapportRequest request , @MappingTarget Rapport existingRapport);

    @Mapping(target = "projetId", source = "projet.id")
    @Mapping(target = "projetNom", source = "projet.nom")
    @Mapping(target = "typeRapportId", source = "typeRapport.id")
    @Mapping(target = "typeRapportLabel", source = "typeRapport.label")
    RapportResponse toResponse(Rapport rapport);
}
