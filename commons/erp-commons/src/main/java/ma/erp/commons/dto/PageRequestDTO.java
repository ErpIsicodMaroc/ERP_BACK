package ma.erp.commons.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * DTO pour les requêtes de pagination.
 * Encapsule les paramètres de pagination standardisés.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageRequestDTO implements Serializable {

    @Min(value = 0, message = "Le numéro de page doit être >= 0")
    @Builder.Default
    private Integer page = 0;

    @Min(value = 1, message = "La taille de la page doit être >= 1")
    @Max(value = 100, message = "La taille de la page doit être <= 100")
    @Builder.Default
    private Integer size = 10;

    @Builder.Default
    private String sortBy = "createdAt";

    @Builder.Default
    private String sortDirection = "DESC";

    /**
     * Convertit en objet Spring Data Pageable.
     */
    public org.springframework.data.domain.PageRequest toPageable() {
        org.springframework.data.domain.Sort.Direction direction = 
            "ASC".equalsIgnoreCase(sortDirection) 
                ? org.springframework.data.domain.Sort.Direction.ASC 
                : org.springframework.data.domain.Sort.Direction.DESC;

        return org.springframework.data.domain.PageRequest.of(
            page, 
            size, 
            org.springframework.data.domain.Sort.by(direction, sortBy)
        );
    }
}
