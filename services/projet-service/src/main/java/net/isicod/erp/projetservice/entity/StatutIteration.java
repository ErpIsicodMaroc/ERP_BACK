package net.isicod.erp.projetservice.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.RefEntity;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "statuts_iteration")
public class StatutIteration extends RefEntity {
}
