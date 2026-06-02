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
@Table(name = "worklogs")
public class Worklog extends SoftDeleteEntity {

    @Column(name = "date_travail", nullable = false)
    private LocalDate dateTravail;

    @Column(name = "duree_heures", nullable = false)
    private Float dureeHeures;

    @Column(name = "commentaire")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;
}