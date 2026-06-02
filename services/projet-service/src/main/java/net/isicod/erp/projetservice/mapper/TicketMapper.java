package net.isicod.erp.projetservice.mapper;


import net.isicod.erp.projetservice.dto.request.CreateTicketRequest;
import net.isicod.erp.projetservice.dto.request.UpdateTicketRequest;
import net.isicod.erp.projetservice.dto.response.TicketResponse;
import net.isicod.erp.projetservice.entity.Label;
import net.isicod.erp.projetservice.entity.Ticket;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface TicketMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "titre" , source = "titre")
    @Mapping(target = "description" , source = "description")
    @Mapping(target = "storyPoints" , source = "storyPoints")
    Ticket toEntity(CreateTicketRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "titre" , source = "titre")
    @Mapping(target = "description" , source = "description")
    @Mapping(target = "storyPoints" , source = "storyPoints")
    @Mapping(target = "resteAFaire" , source = "resteAFaire")
    void updateEntity(UpdateTicketRequest request , @MappingTarget Ticket existingTicket);

    @Mapping(target = "statutId", source = "statut.id")
    @Mapping(target = "statutLabel", source = "statut.label")
    @Mapping(target = "ticketParentId", source = "ticketParent.id")
    @Mapping(target = "iterationId", source = "iteration.id")
    @Mapping(target = "iterationNom", source = "iteration.nom")
    @Mapping(target = "membreEquipeId", source = "membreEquipe.id")
    @Mapping(target = "typeTicketId", source = "typeTicket.id")
    @Mapping(target = "typeTicketLabel", source = "typeTicket.label")
    @Mapping(target = "prioriteId", source = "priorite.id")
    @Mapping(target = "prioriteLabel", source = "priorite.label")
    @Mapping(target = "labels", source = "labels")
    TicketResponse toResponse(Ticket ticket);

    default Set<String> mapLabels(Set<Label> labels) {
        if (labels == null) return new HashSet<>();
        return labels.stream()
                .map(Label::getLabel)
                .collect(Collectors.toSet());
    }

}
