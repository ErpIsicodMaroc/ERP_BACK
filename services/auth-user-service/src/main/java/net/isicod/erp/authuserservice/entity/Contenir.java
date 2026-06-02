package net.isicod.erp.authuserservice.entity;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.AuditEntity;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table( name = "contenir", uniqueConstraints = @UniqueConstraint( name = "uk_contenir_profil_role", columnNames = {"profil_id", "role_id"} ) )


public class Contenir extends AuditEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "profil_id", nullable = false)
    private Profil profil;


    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "role_id", nullable = false)
    private Role role;


    /**
     * Justification optionnelle.
     * Null si ProfilStandard.
     * Obligatoire si ProfilPersonnel.
     */


    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true) @JoinColumn(name = "justification_id") private Justification justification;


}
