package net.isicod.erp.projetservice.client;


import net.isicod.erp.projetservice.dto.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "auth-user-service", url = "http://localhost:8081/api/auth/admin-global/users")
public interface UserFeignClient {

    @GetMapping("/get/all")
    List<UserResponse> getAllUsers();

    @GetMapping("/all/{departementId}")
    List<UserResponse> getUsersByDepartement(@PathVariable("departementId") UUID departementId);

    @GetMapping("/get/user/{userId}")
    UserResponse getUserById(@PathVariable("userId") UUID id);

    @GetMapping("/get/user/keycloak-id/{userKeycloakId}")
    UserResponse getUserByKeycloakId(@PathVariable("userKeycloakId") String id);
}
