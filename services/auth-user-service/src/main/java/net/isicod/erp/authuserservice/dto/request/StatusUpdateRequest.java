package net.isicod.erp.authuserservice.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;
import net.isicod.erp.authuserservice.entity.enums.StatutCompte;

@Data
public class StatusUpdateRequest {

    @JsonAlias({"status", "statut"})
    private StatutCompte statut;
}
