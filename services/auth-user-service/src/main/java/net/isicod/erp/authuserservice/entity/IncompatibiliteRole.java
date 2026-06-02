package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;
import net.isicod.erp.authuserservice.entity.enums.NiveauIncompatibilite;

/**
 * Incompatibilité (Segregation of Duties) déclarée entre deux rôles.
 *
 * La relation est symétrique : (A, B) == (B, A).
 * Pour garantir l'unicité en base, la contrainte applicative impose
 * que roleA.id < roleB.id à l'insertion (normalisé dans le service).
 *
 * BLOQUANT   → l'attribution est refusée si les deux rôles coexistent.
 * AVERTISSANT → l'attribution est autorisée après confirmation + justification.
 *
 * La vérification porte toujours sur l'union des rôles EFFECTIFS
 * de l'utilisateur (profils standards + inclusions récursives + profil personnel).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "incompatibilites_role",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_incompat_role_pair",
                columnNames = {"role_a_id", "role_b_id"}
        )
)
public class IncompatibiliteRole extends SoftDeleteEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_a_id", nullable = false)
    private Role roleA;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_b_id", nullable = false)
    private Role roleB;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private NiveauIncompatibilite niveau;
}
