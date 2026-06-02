package net.isicod.erp.projetservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;
import net.isicod.erp.projetservice.entity.enums.Methodologie;
import net.isicod.erp.projetservice.entity.StatutProjet;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "projets")
public class Projet extends SoftDeleteEntity {

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "cle_unique", nullable = false, unique = true)
    private String cleUnique;

    @Column(name = "description")
    private String description;

    @Column(name = "budget_estime")
    private Float budgetEstime;

    @Column(name = "budget_reel")
    private Float budgetReel;

    @Enumerated(EnumType.STRING)
    @Column(name = "methodologie", nullable = false)
    private Methodologie methodologie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "statut_id", nullable = false)
    private StatutProjet statut ;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin_prevue", nullable = false)
    private LocalDate dateFinPrevue;

    @Column(name = "date_fin_reelle")
    private LocalDate dateFinReelle;

    @OneToMany(mappedBy = "projet", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Iteration> iterations = new HashSet<>();

    @OneToMany(mappedBy = "projet", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private Set<MembreEquipe> membresEquipe = new HashSet<>();

    @OneToMany(mappedBy = "projet", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Ticket> tickets = new HashSet<>();

    @OneToMany(mappedBy = "projet", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private Set<Rapport> rapports = new HashSet<>();
}