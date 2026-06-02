package net.isicod.erp.authuserservice.repository;

import ma.erp.commons.repository.BaseRepository;
import net.isicod.erp.authuserservice.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TenantRepository extends BaseRepository<Tenant> {
}
