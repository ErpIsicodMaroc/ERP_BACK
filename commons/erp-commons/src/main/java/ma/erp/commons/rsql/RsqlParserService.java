package ma.erp.commons.rsql;

import cz.jirutka.rsql.parser.RSQLParser;
import org.springframework.data.jpa.domain.Specification;

/**
 * Utilitaire pour transformer une requête RSQL (String) en Specification JPA.
 * Utilisé pour le filtrage dynamique dans les microservices ERP.
 * 
 * @author Baba Labair
 */
public class RsqlParserService {

    // Méthode désormais statique (sans le tag @Service) pour éviter les problèmes d'injection générique
    public static <T> Specification<T> parse(String query) {
        if (query == null || query.isBlank()) return null;
        return new RsqlSpecificationBuilder<T>().build(new RSQLParser().parse(query));
    }
}