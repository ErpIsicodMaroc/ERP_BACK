package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.AuditEntity;
import net.isicod.erp.authuserservice.entity.enums.StatutAffectation;

import java.time.LocalDate;

/**
 * Liaison entre un Utilisateur et un ProfilStandard.
 * Porte les attributs de la relation : date début, date fin, statut.
 *
 * Le statut EN_ATTENTE_VALIDATION est utilisé quand le profil contient
 * au moins un rôle sensible non encore validé par l'administrateur.
 * Les rôles non sensibles du même profil deviennent actifs immédiatement.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "affectations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_affectation_user_profil",
                columnNames = {"utilisateur_id", "profil_standard_id"}
        )
)
public class Affectation extends AuditEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profil_standard_id", nullable = false)
    private ProfilStandard profilStandard;

    /**
     * Date d'activation de l'affectation. Par défaut : date du jour.
     */
    @Column(name = "date_debut", nullable = false)
    @Builder.Default
    private LocalDate dateDebut = LocalDate.now();

    /**
     * Date d'expiration. Null = pas de limite.
     * À l'échéance, l'affectation passe automatiquement à EXPIRE.
     */
    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    @Builder.Default
    private StatutAffectation statut = StatutAffectation.ACTIF;

    // ── Helpers ──────────────────────────────────────────────────────────

    public boolean isActive() {
        return StatutAffectation.ACTIF.equals(this.statut);
    }

    public boolean isExpired() {
        return this.dateFin != null && LocalDate.now().isAfter(this.dateFin);
    }

    public void activer() {
        this.statut = StatutAffectation.ACTIF;
    }
}
