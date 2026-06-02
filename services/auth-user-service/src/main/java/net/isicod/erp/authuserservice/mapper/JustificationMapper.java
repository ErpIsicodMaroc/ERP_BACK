package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.request.JustificationRequest;
import net.isicod.erp.authuserservice.dto.response.JustificationResponse;
import net.isicod.erp.authuserservice.entity.Justification;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface JustificationMapper {

    JustificationResponse toResponse(Justification justification);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "dateArchivage", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    Justification toEntity(JustificationRequest request);
}
