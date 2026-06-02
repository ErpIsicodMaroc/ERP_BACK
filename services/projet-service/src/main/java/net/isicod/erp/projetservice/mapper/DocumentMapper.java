package net.isicod.erp.projetservice.mapper;

import net.isicod.erp.projetservice.dto.request.CreateDocumentRequest;
import net.isicod.erp.projetservice.dto.response.DocumentResponse;
import net.isicod.erp.projetservice.entity.Document;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DocumentMapper {


    @BeanMapping(ignoreByDefault = true)
    Document toEntity(CreateDocumentRequest documentRequeste);

    DocumentResponse toResponse(Document document);
}
