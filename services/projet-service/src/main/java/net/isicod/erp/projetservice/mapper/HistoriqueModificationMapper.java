package net.isicod.erp.projetservice.mapper;


import net.isicod.erp.projetservice.dto.request.HistoriqueModificationRequest;
import net.isicod.erp.projetservice.dto.response.HistoriqueModificationResponse;
import net.isicod.erp.projetservice.entity.HistoriqueModification;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HistoriqueModificationMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "champModifie" , source = "champModifie")
    @Mapping(target = "ancienneValeur" , source = "ancienneValeur")
    @Mapping(target = "nouvelleValeur" , source = "nouvelleValeur")
    HistoriqueModification toEntity(HistoriqueModificationRequest request);

    HistoriqueModificationResponse toResponse(HistoriqueModification historiqueModification);
}
