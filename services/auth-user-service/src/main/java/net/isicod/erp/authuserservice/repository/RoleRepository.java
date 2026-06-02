package net.isicod.erp.authuserservice.repository;

import ma.erp.commons.repository.BaseRepository;
import net.isicod.erp.authuserservice.entity.Role;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends BaseRepository<Role> {

    boolean existsByCode(String code);

    Optional<Role> findByCode(String code);

    Optional<Role> findByKeycloakRoleId(String keycloakRoleId);
}