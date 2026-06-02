package net.isicod.erp.projetservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "rapports")
public class Rapport extends SoftDeleteEntity {

    @Column(name = "donnees", columnDefinition = "TEXT", nullable = false)
    private String donnees;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_rapport_id", nullable = false)
    private TypeRapport typeRapport;
}