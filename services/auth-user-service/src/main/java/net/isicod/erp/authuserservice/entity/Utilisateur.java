package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;
import net.isicod.erp.authuserservice.entity.enums.StatutCompte;
import net.isicod.erp.authuserservice.entity.enums.TypeUtilisateur;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Compte d'accès à l'ERP.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "utilisateurs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_utilisateur_email_tenant", columnNames = {"email", "tenant_id"}),
                @UniqueConstraint(name = "uk_utilisateur_keycloak", columnNames = {"keycloak_id"})
        }
)
public class Utilisateur extends SoftDeleteEntity {

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TypeUtilisateur type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutCompte statut = StatutCompte.ACTIF;


    @Column(name = "actif", nullable = false)
    @Builder.Default
    private Boolean actif = true;

    @Column(name = "est_employe", nullable = false)
    @Builder.Default
    private Boolean estEmploye = false;

    /**
     * Démarré à la création si INTERNE.
     * Null si EXTERNE.
     */
    @Column(name = "date_debut_attente_rh")
    private LocalDateTime dateDebutAttenteRH;

    /**
     * ID Keycloak de cet utilisateur (sub du token JWT).
     */
    @Column(name = "keycloak_id", unique = true)
    private String keycloakId;

    @Column(name = "profile_picture_url")
    private String profilePictureUrl;

    /**
     * Tenant auquel appartient cet utilisateur.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departement_id")
    private Departement departement;

    // ── Champs spécifiques EXTERNE (Tomporaire pour interne, et si il devient isEmploye = True les 3 missions NULL) ─────────────────────

    @Column(name = "mission_libelle")
    private String missionLibelle;

    @Column(name = "mission_date_debut")
    private LocalDate missionDateDebut;

    @Column(name = "mission_date_fin")
    private LocalDate missionDateFin;

    // ── Relations ────────────────────────────────────────────────────────

    /**
     * Affectations aux profils standards (portent date début, date fin, statut).
     */
    @OneToMany(
            mappedBy = "utilisateur",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private Set<Affectation> affectations = new HashSet<>();

    /**
     * Profil personnel (0..1).
     * Géré automatiquement par le service — ne pas manipuler directement.
     */
    @OneToOne(
            mappedBy = "utilisateur",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private ProfilPersonnel profilPersonnel;

    // ── Helpers ──────────────────────────────────────────────────────────

    public boolean isExterne() {
        return TypeUtilisateur.EXTERNE.equals(this.type);
    }

    public boolean hasProfilPersonnel() {
        return this.profilPersonnel != null;
    }
}
