package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.request.DepartementRequest;
import net.isicod.erp.authuserservice.dto.response.DepartementResponse;
import net.isicod.erp.authuserservice.entity.Departement;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(componentModel = "spring")
public interface DepartementMapper {

    DepartementResponse toResponse(Departement departement);

    @Mapping(target = "libelle", expression = "java(request.getLibelle() != null ? request.getLibelle().trim() : null)")
    @Mapping(target = "description", expression = "java(request.getDescription() != null ? request.getDescription().trim() : null)")
    @BeanMapping(ignoreByDefault = true)
    Departement toEntity(DepartementRequest request);

    @Mapping(target = "libelle", expression = "java(updatedDepartement.getLibelle() != null ? updatedDepartement.getLibelle().trim() : null)")
    @Mapping(target = "description", expression = "java(updatedDepartement.getDescription() != null ? updatedDepartement.getDescription().trim() : null)")
    @BeanMapping(ignoreByDefault = true)
    void updateEntity(DepartementRequest updatedDepartement ,@MappingTarget Departement existingDepartement );


}
