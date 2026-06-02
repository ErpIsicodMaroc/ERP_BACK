package net.isicod.erp.projetservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.RefEntity;

@Getter
@Setter
@NoArgsConstructor
//@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "types_rapport")
public class TypeRapport extends RefEntity {
}