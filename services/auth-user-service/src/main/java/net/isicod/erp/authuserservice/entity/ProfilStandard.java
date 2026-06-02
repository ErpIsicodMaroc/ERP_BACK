package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import net.isicod.erp.authuserservice.entity.enums.CategorieProfil;

import java.util.HashSet;
import java.util.Set;

/**
 * Profil partagé, défini en référentiel et attribuable à plusieurs utilisateurs.
 * Correspond à une fonction métier réelle (Comptable fournisseur, Gestionnaire RH…).
 *
 * Table propre : "profils_standard" (JOINED sur "profils").
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "profils_standard")
public class ProfilStandard extends Profil {

    /**
     * DEPARTEMENTAL  → rôles d'un seul département, peut inclure des profils GLOBAL.
     * GLOBAL         → rôles du département transverse uniquement.
     * CROSS_DEPARTEMENT → rôles/profils de départements différents ; admin uniquement.
     */
    @Column(name = "keycloak_group_id", unique = true)
    private String keycloakGroupId;




    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategorieProfil categorie;

    @OneToMany(mappedBy = "profil", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Contenir> contenus = new HashSet<>();



    /**
     * Profils standards inclus dans CE profil (côté "parent").
     * La structure N:M d'inclusion est portée par l'entité ProfilInclusion.
     * On expose ici uniquement les inclusions sortantes pour faciliter
     * le calcul récursif des rôles effectifs.
     */
    @OneToMany(
            mappedBy = "profilParent",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private Set<ProfilInclusion> inclusions = new HashSet<>();

    /**
     * Affectations de ce profil standard à des utilisateurs.
     * Portées par l'entité Affectation (date début, date fin, statut).
     */
    @OneToMany(mappedBy = "profilStandard", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Affectation> affectations = new HashSet<>();

    // ── Helpers ──────────────────────────────────────────────────────────

    public void addRole(Role role) {
        this.contenus.add(
                Contenir.builder()
                        .profil(this)
                        .role(role)
                        .build()
        );
    }


    public void removeRole(Role role) {
        this.contenus.removeIf(c -> c.getRole().equals(role));
    }


    public boolean estVide() {
        return this.contenus.isEmpty();
    }

    public void addInclusion(ProfilStandard profilInclus) {
        this.inclusions.add(
                ProfilInclusion.builder()
                        .profilParent(this)
                        .profilInclus(profilInclus)
                        .build()
        );
    }
}
