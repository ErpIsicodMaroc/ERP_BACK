package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;
import net.isicod.erp.authuserservice.entity.enums.StatutJustification;

import java.time.LocalDateTime;

/**
 * Justification d'un rôle d'exception dans un ProfilPersonnel.
 *
 * Une instance est créée automatiquement par le système à chaque ajout
 * de rôle dans un profil personnel. Elle est archivée (statut = ARCHIVEE)
 * à la révocation du rôle, et conservée à des fins d'audit.
 *
 * Aucune justification ne peut exister sans motif renseigné (RS21).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "justifications")
public class Justification extends SoftDeleteEntity {


    /**
     * Raison métier de l'exception. Texte libre obligatoire (RS21).
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String motif;

    /**
     * Horodatage automatique à la création — non modifiable.
     */
    @Column(name = "date_creation", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime dateCreation = LocalDateTime.now();

    /**
     * ACTIVE tant que le rôle est présent dans le profil personnel.
     * ARCHIVEE à la révocation du rôle (conservation pour audit).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private StatutJustification statut = StatutJustification.ACTIVE;

    @Column(name = "date_archivage")
    private LocalDateTime dateArchivage;

    // ── Helper ───────────────────────────────────────────────────────────

    /**
     * Bascule la justification en état archivé.
     * Appelé automatiquement lors du retrait du rôle associé.
     */
    public void archiver() {
        this.statut = StatutJustification.ARCHIVEE;
        this.dateArchivage = LocalDateTime.now();
    }
}
