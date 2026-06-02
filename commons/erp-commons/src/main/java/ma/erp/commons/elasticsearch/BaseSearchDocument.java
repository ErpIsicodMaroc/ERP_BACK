package ma.erp.commons.elasticsearch;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Document de base pour Elasticsearch.
 * Contient les champs communs pour l'indexation et la recherche.
 */
@Data
@SuperBuilder
@NoArgsConstructor
public abstract class BaseSearchDocument implements Serializable {

    @Id
    private String id;

    @Field(type = FieldType.Keyword)
    private UUID entityId;

    @Field(type = FieldType.Keyword)
    private String entityType;

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second_millis)
    private LocalDateTime indexedAt;

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second_millis)
    private LocalDateTime createdAt;

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second_millis)
    private LocalDateTime updatedAt;

    @Field(type = FieldType.Keyword)
    private String createdBy;

    @Field(type = FieldType.Keyword)
    private String updatedBy;

    @Field(type = FieldType.Boolean)
    private Boolean deleted;

    @Field(type = FieldType.Keyword)
    private String serviceName;

    /**
     * Initialise les métadonnées d'indexation.
     */
    public void initIndexMetadata() {
        if (this.indexedAt == null) {
            this.indexedAt = LocalDateTime.now();
        }
        if (this.id == null && this.entityId != null) {
            this.id = this.entityId.toString();
        }
    }
}
