package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;

/**
 * Conteneur de rôles — entité mère abstraite.
 * Spécialisation exclusive et totale : toute instance est soit
 * un ProfilStandard, soit un ProfilPersonnel, jamais les deux.
 *
 * Stratégie JOINED : chaque sous-type a sa propre table,
 * liée à la table "profils" par FK sur la PK.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "profils")
public abstract class Profil extends SoftDeleteEntity {

    @Column(nullable = false)
    private String libelle;
}
