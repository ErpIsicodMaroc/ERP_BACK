package net.isicod.erp.projetservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;
import net.isicod.erp.projetservice.entity.StatutTicket;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "tickets")
public class Ticket extends SoftDeleteEntity {

    @Column(name = "titre", nullable = false)
    private String titre;

    @Column(name = "description")
    private String description;

    @Column(name = "story_points")
    private Float storyPoints;

    @Column(name = "reste_a_faire")
    private Float resteAFaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "statut_id", nullable = false)
    private StatutTicket statut ;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_parent_id")
    private Ticket ticketParent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "iteration_id")
    private Iteration iteration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membre_equipe_id")
    private MembreEquipe membreEquipe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_ticket_id")
    private TypeTicket typeTicket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "priorite_id")
    private Priorite priorite;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "ticket_labels",
            joinColumns = @JoinColumn(name = "ticket_id"),
            inverseJoinColumns = @JoinColumn(name = "label_id")
    )
    @Builder.Default
    private Set<Label> labels = new HashSet<>();

    @OneToMany(mappedBy = "ticket", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Commentaire> commentaires = new HashSet<>();

    @OneToMany(mappedBy = "ticket", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Worklog> worklogs = new HashSet<>();

    @OneToMany(mappedBy = "ticket", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private Set<HistoriqueModification> historiquesModification = new HashSet<>();

    @OneToMany(mappedBy = "ticketParent", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Ticket> sousTickets = new HashSet<>();
}