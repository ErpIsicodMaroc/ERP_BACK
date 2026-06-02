package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.AuditEntity;

/**
 * Représente l'inclusion d'un ProfilStandard dans un autre.
 * La relation N:M réflexive est modélisée par une entité dédiée
 * pour permettre des requêtes simples ("qui inclut X ?") et
 * l'ajout futur d'attributs (ex. dateAjout) sans migration.
 *
 * Contraintes applicatives (vérifiées dans le service layer) :
 *  - anti-cycle
 *  - profondeur max configurable (défaut : 5)
 *  - un DEPARTEMENTAL/GLOBAL ne peut inclure que des profils GLOBAL
 *  - un CROSS_DEPARTEMENT peut inclure toute catégorie
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "profil_inclusions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_profil_inclusion",
                columnNames = {"profil_parent_id", "profil_inclus_id"}
        )
)
public class ProfilInclusion extends AuditEntity {

    /**
     * Le profil qui inclut (le conteneur).
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profil_parent_id", nullable = false)
    private ProfilStandard profilParent;

    /**
     * Le profil inclus (la source de rôles hérités).
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profil_inclus_id", nullable = false)
    private ProfilStandard profilInclus;
}
