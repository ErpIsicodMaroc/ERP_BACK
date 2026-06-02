package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.response.TenantResponse;
import net.isicod.erp.authuserservice.entity.Tenant;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TenantMapper {
    TenantResponse toResponse(Tenant tenant);
}