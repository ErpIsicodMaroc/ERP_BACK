package net.isicod.erp.authuserservice.dto.response;

import lombok.*;
import net.isicod.erp.authuserservice.entity.enums.StatutCompte;
import net.isicod.erp.authuserservice.entity.enums.TypeUtilisateur;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UtilisateurResponse {

    private UUID id;
    private String nom;
    private String prenom;
    private String email;
    private TypeUtilisateur type;
    private StatutCompte statut;
    private Boolean estEmploye;
    private LocalDate dateDebutAttenteRH;
    private String keycloakId;

    // Département
    private UUID departementId;
    private String departementLibelle;

    // Profils (depuis affectations actives)
    private Set<UUID> profilsIds;
    private Set<String> profilsNames;

    // Audit
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}