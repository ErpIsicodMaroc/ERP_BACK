package ma.erp.commons.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * Classe de base pour toutes les entités JPA.
 * Fournit le champs communs : code, label et label_ar
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@MappedSuperclass
public abstract class RefEntity extends BaseEntity {

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "label", nullable = false)
    private String label;

    @Column(name = "label_ar")
    private String labelAR;

    @Column(name = "systeme")
    private Boolean systeme = false;

    @Column(name = "tenant_id")
    private UUID tenantId;
}