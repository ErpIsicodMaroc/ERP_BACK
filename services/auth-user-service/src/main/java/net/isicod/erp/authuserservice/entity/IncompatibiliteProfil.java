package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;
import net.isicod.erp.authuserservice.entity.enums.NiveauIncompatibilite;

/**
 * Incompatibilité (Segregation of Duties) déclarée entre deux profils standards.
 *
 * Sémantique de déclenchement (voir spec §6) :
 *   Soient Excl(A,B) = rôles de A absents de B, et Excl(B,A) = rôles de B absents de A.
 *   L'incompatibilité est déclenchée si et seulement si les rôles effectifs
 *   de l'utilisateur contiennent ≥1 rôle de Excl(A,B) ET ≥1 rôle de Excl(B,A).
 *   Les rôles communs aux deux profils ne suffisent jamais à déclencher l'alerte.
 *
 * Contrainte applicative : les deux profils doivent être des ProfilStandard.
 * Un ProfilPersonnel ne peut jamais être membre d'une incompatibilité déclarée.
 *
 * La relation est symétrique — normalisée à l'insertion (profilA.id < profilB.id).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "incompatibilites_profil",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_incompat_profil_pair",
                columnNames = {"profil_a_id", "profil_b_id"}
        )
)
public class IncompatibiliteProfil extends SoftDeleteEntity {

    /**
     * Type Profil (entité mère) pour permettre le polymorphisme JPA,
     * mais la contrainte applicative impose que les deux soient ProfilStandard.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profil_a_id", nullable = false)
    private Profil profilA;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profil_b_id", nullable = false)
    private Profil profilB;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private NiveauIncompatibilite niveau;

}
