package net.isicod.erp.authuserservice.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.isicod.erp.authuserservice.entity.enums.CategorieProfil;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfilResponse {

    private UUID id;
    private String libelle;
    private String keycloakGroupId;
    private CategorieProfil categorie;
    private Set<String> roleNames;
    
    // Vues allégées pour les relations techniques (peuplées par le Service)
    private List<UUID> incompatibleProfilsIds;
    private List<String> incompatibleProfilsLibelles;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}