package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "departements",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_departement_libelle_tenant",
                columnNames = {"libelle", "tenant_id"}
        )
)
public class Departement extends SoftDeleteEntity {

    @Column(nullable = false)
    private String libelle;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    /**
     * Distingue un vrai département métier (RH, Finance, Achat...)
     * d'un département technique transverse.
     * true  = vrai département métier
     * false = département transverse (rôles globaux applicables à tout l'organisme)
     * Un seul département avec isDepartement=false par tenant — contrainte applicative.
     */
    @Column(name = "is_departement", nullable = false)
    @Builder.Default
    private Boolean isDepartement = true;
}