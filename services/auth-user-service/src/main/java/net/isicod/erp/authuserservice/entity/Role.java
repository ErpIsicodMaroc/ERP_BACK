package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.RefEntity;
import net.isicod.erp.authuserservice.entity.enums.Portee;

/**
 * Autorisation unitaire et indivisible : une action précise qu'un utilisateur
 * est autorisé à effectuer sur le système.
 *
 * Hérite de RefEntity → possède : code (unique), label, labelAR.
 * Le libellé (label) suit la convention : "Consulter factures (GLOBALE)" etc.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "roles")
public class Role extends RefEntity {

    /**
     * Département auquel appartient ce rôle. Obligatoire.
     * Les rôles transverses appartiennent au département transverse.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "departement_id", nullable = false)
    private Departement departement;

    /**
     * Identifiant du rôle côté Keycloak (realm role name ou ID).
     */
    @Column(name = "keycloak_role_id", unique = true)
    private String keycloakRoleId;

    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Portée intrinsèque du rôle : GLOBALE, DEPARTEMENTALE ou PERSONNELLE.
     * Attribut figé — toute fonctionnalité exposée à plusieurs portées
     * donne lieu à autant de rôles distincts dans le référentiel.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Portee portee;

    /**
     * Si true, toute attribution de ce rôle nécessite une validation
     * de l'administrateur avant prise d'effet.
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean sensible = false;

    /**
     * Si true, ce rôle confère un pouvoir d'administration sur son département
     * (création, attribution et retrait de droits dans ce périmètre).
     * Permet de qualifier dynamiquement les utilisateurs "managers".
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean administration = false;
}
