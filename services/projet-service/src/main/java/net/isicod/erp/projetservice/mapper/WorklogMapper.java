package net.isicod.erp.projetservice.mapper;

import net.isicod.erp.projetservice.dto.request.WorklogRequest;
import net.isicod.erp.projetservice.dto.response.ProjetResponse;
import net.isicod.erp.projetservice.entity.Worklog;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface WorklogMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "dateTravail" , source = "dateTravail")
    @Mapping(target = "dureeHeures" , source = "dureeHeures")
    @Mapping(target = "commentaire" , source = "commentaire")
    Worklog toEntity(WorklogRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "dateTravail" , source = "dateTravail")
    @Mapping(target = "dureeHeures" , source = "dureeHeures")
    @Mapping(target = "commentaire" , source = "commentaire")
    void updateEntity(WorklogRequest request , @MappingTarget Worklog existinWorklog);

    ProjetResponse toResponse(Worklog worklog);
}
