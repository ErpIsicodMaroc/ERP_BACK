package net.isicod.erp.projetservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentaireResponse {

    private UUID id;
    private String contenu;
    private UUID ticketId;
    private UUID membreEquipeId;
    private UUID auteurUtilisateurId;
    private String auteurNom;
    private String auteurPrenom;
    private String auteurEmail;
    private UUID auteurRoleProjetId;
    private String auteurRoleProjetLabel;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private LocalDateTime modifiedAt;
    private Boolean modified;
    private String modifiedLabel;
    private Boolean canUpdate;
    private Boolean canDelete;
    private Set<String> mentions;

}
