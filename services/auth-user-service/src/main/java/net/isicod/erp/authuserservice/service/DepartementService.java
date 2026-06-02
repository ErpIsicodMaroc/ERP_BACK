package net.isicod.erp.authuserservice.service;


import org.springframework.security.oauth2.jwt.Jwt;
import net.isicod.erp.authuserservice.dto.request.DepartementRequest;
import net.isicod.erp.authuserservice.dto.response.DepartementResponse;

import java.util.List;
import java.util.UUID;

public interface DepartementService {


    DepartementResponse createDepartement(DepartementRequest departementRequest);
    DepartementResponse getDepartement(UUID departementId);
    DepartementResponse updateDepartement(DepartementRequest departementRequest, UUID departementId);
    void deleteDepartement(UUID departementId);
    List<DepartementResponse> getDepartements();
}
