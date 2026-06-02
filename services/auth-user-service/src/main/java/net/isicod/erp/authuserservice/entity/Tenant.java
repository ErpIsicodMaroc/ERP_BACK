package net.isicod.erp.authuserservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.SoftDeleteEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "tenants")
public class Tenant extends SoftDeleteEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "ice", length = 15)
    private String ice;

    @Column(name = "if_fiscal", length = 10)
    private String ifFiscal;

    @Column(length = 20)
    private String patente;

    @Column(length = 20)
    private String rc;

    @Column(length = 20)
    private String cnss;

    private String address;
    private String city;
    private String phone;
    private String email;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}