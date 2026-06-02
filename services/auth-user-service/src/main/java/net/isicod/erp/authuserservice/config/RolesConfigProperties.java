package net.isicod.erp.authuserservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import net.isicod.erp.authuserservice.entity.enums.Portee;

import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "roles")
public class RolesConfigProperties {

    private List<RoleConfig> roles;

    @Getter
    @Setter
    public static class RoleConfig {
        private String code;
        private String description;
        private Portee portee;
        private String departement; // "TRANSVERSE" ou libellé département
        private boolean sensible;
        private boolean administration;
    }
}