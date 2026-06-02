package net.isicod.erp.projetservice.mapper;


import net.isicod.erp.projetservice.dto.request.RefEntityRequest;
import net.isicod.erp.projetservice.dto.response.RefEntityResponse;
import net.isicod.erp.projetservice.entity.StatutTicket;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StatutTicketMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "code", source = "code")
    @Mapping(target = "label", source = "label")
    @Mapping(target = "labelAR", source = "labelAR")
    StatutTicket toEntity(RefEntityRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "code", source = "code")
    @Mapping(target = "label", source = "label")
    @Mapping(target = "labelAR", source = "labelAR")
    void updateEntity(RefEntityRequest request , @MappingTarget StatutTicket existingStatutTicket);

    RefEntityResponse toResponse(StatutTicket statutTicket);


}
