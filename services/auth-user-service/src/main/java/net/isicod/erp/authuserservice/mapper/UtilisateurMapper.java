package net.isicod.erp.authuserservice.mapper;

import net.isicod.erp.authuserservice.dto.request.CreateUtilisateurInterneRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUtilisateurAdminRequest;
import net.isicod.erp.authuserservice.dto.request.UpdateUtilisateurSelfRequest;
import net.isicod.erp.authuserservice.dto.response.UtilisateurResponse;
import net.isicod.erp.authuserservice.entity.Utilisateur;
import net.isicod.erp.authuserservice.entity.enums.StatutAffectation;
import org.mapstruct.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface UtilisateurMapper {

    // ── toResponse ────────────────────────────────────────────────────────

    @Mapping(target = "departementId", source = "departement.id")
    @Mapping(target = "departementLibelle", source = "departement.libelle")
    @Mapping(target = "profilsNames", expression = "java(mapProfilsNames(utilisateur))")
    @Mapping(target = "profilsIds", expression = "java(mapProfilsIds(utilisateur))")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "createdBy", source = "createdBy")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "updatedBy", source = "updatedBy")
    UtilisateurResponse toResponse(Utilisateur utilisateur);

    // ── toEntity (création INTERNE) ───────────────────────────────────────

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nom", expression = "java(request.getNom() != null ? request.getNom().trim() : null)")
    @Mapping(target = "prenom", expression = "java(request.getPrenom() != null ? request.getPrenom().trim() : null)")
    @Mapping(target = "email", expression = "java(request.getEmail() != null ? request.getEmail().toLowerCase().trim() : null)")
    Utilisateur toEntity(CreateUtilisateurInterneRequest request);

    // ── updateEntity par admin/manager ────────────────────────────────────
    /**
     * Met à jour : nom, prenom, profilePictureUrl, statut
     * departement → géré dans le service (récupération entité nécessaire)
     */
    @BeanMapping(
            ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "nom", expression = "java(request.getNom() != null ? request.getNom().trim() : null)")
    @Mapping(target = "prenom", expression = "java(request.getPrenom() != null ? request.getPrenom().trim() : null)")
    @Mapping(target = "profilePictureUrl", source = "profilePictureUrl")
    @Mapping(target = "statut", source = "statut")
    void updateEntityByAdmin(
            UpdateUtilisateurAdminRequest request,
            @MappingTarget Utilisateur utilisateur
    );

    // ── updateEntity par user lui-même ────────────────────────────────────
    /**
     * Met à jour : nom, prenom, profilePictureUrl, actif
     */
    @BeanMapping(
            ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "nom", expression = "java(request.getNom() != null ? request.getNom().trim() : null)")
    @Mapping(target = "prenom", expression = "java(request.getPrenom() != null ? request.getPrenom().trim() : null)")
    @Mapping(target = "profilePictureUrl", source = "profilePictureUrl")
    @Mapping(target = "actif", source = "actif")
    void updateEntityBySelf(
            UpdateUtilisateurSelfRequest request,
            @MappingTarget Utilisateur utilisateur
    );


    // ── Helpers profils ───────────────────────────────────────────────────

    /**
     * Extrait les noms des profils standards (affectations ACTIVES)
     * + profil personnel si présent
     */
    default Set<String> mapProfilsNames(Utilisateur utilisateur) {
        if (utilisateur == null) return new HashSet<>();
        Set<String> names = new HashSet<>();

        if (utilisateur.getAffectations() != null) {
            utilisateur.getAffectations().stream()
                    .filter(a -> StatutAffectation.ACTIF.equals(a.getStatut()))
                    .forEach(a -> {
                        if (a.getProfilStandard() != null) {
                            names.add(a.getProfilStandard().getLibelle());
                        }
                    });
        }

        if (utilisateur.getProfilPersonnel() != null) {
            names.add(utilisateur.getProfilPersonnel().getLibelle());
        }

        return names;
    }

    /**
     * Extrait les IDs des profils standards (affectations ACTIVES)
     * + profil personnel si présent
     */
    default Set<UUID> mapProfilsIds(Utilisateur utilisateur) {
        if (utilisateur == null) return new HashSet<>();
        Set<UUID> ids = new HashSet<>();

        if (utilisateur.getAffectations() != null) {
            utilisateur.getAffectations().stream()
                    .filter(a -> StatutAffectation.ACTIF.equals(a.getStatut()))
                    .forEach(a -> {
                        if (a.getProfilStandard() != null) {
                            ids.add(a.getProfilStandard().getId());
                        }
                    });
        }

        if (utilisateur.getProfilPersonnel() != null) {
            ids.add(utilisateur.getProfilPersonnel().getId());
        }

        return ids;
    }
}