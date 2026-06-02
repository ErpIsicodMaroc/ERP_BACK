package net.isicod.erp.projetservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "membres_equipe")
public class MembreEquipe extends SoftDeleteEntity {

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_projet_id", nullable = false)
    private RoleProjet roleProjet;
}