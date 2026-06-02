package net.isicod.erp.projetservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.erp.commons.entity.FileEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "documents")
public class Document extends FileEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commentaire_id")
    private Commentaire commentaire;
}