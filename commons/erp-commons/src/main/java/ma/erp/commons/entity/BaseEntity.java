package ma.erp.commons.entity;

import java.io.Serializable;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.experimental.SuperBuilder;


import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Classe de base pour toutes les entités JPA.
 * Fournit le champs communs : ID
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@MappedSuperclass
public abstract class BaseEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid",name = "id", updatable = false, nullable = false)
    private UUID id;

    @Version
    @Column(name = "version",nullable = false)
    private Long version = 0L;

    /**
     * Vérifie si l'entité est nouvelle (pas encore persistée).
     */
    @Transient
    public boolean isNew() {
        return id == null;
    }
}
