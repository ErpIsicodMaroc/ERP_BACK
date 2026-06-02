package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;

/**
 * Conteneur technique d'exception, propre à un utilisateur.
 * Regroupe les rôles attribués hors profil standard.
 *
 * Règles structurelles :
 *  - Au plus un par utilisateur (userId UNIQUE).
 *  - Ne contient que des rôles directs (pas d'inclusions).
 *  - Ne peut pas être inclus dans un autre profil.
 *  - Tous ses rôles appartiennent au département de référence de l'utilisateur.
 *  - Créé automatiquement à la première dérogation, supprimé quand vide.
 *
 * Table propre : "profils_personnel" (JOINED sur "profils").
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "profils_personnel",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_profil_personnel_user",
                columnNames = {"utilisateur_id"}
        )
)
public class ProfilPersonnel extends Profil {

    /**
     * Propriétaire unique de ce profil personnel.
     * Cardinalité 0..1 côté Utilisateur garantie par la contrainte UNIQUE ci-dessus.
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    @OneToMany(mappedBy = "profil", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Contenir> contenus = new HashSet<>();

    // ── Helpers ──────────────────────────────────────────────────────────

    public void addRole(Role role, Justification justification) {
        this.contenus.add(
                Contenir.builder()
                        .profil(this)
                        .role(role)
                        .justification(justification)
                        .build()
        );
    }


    public void removeRole(Role role) {
        this.contenus.stream()
                .filter(c -> c.getRole().equals(role))
                .forEach(c -> {
                    if (c.getJustification() != null) {
                        c.getJustification().archiver();
                    }
                });
        this.contenus.removeIf(c -> c.getRole().equals(role));
    }


    public boolean estVide() {
        return this.contenus.isEmpty();
    }


}
