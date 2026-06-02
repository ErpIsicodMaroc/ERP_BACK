package ma.erp.commons.elasticsearch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service de base pour la recherche Elasticsearch.
 * Fournit des méthodes communes pour la recherche et l'indexation.
 *
 * @param <D> Type du document
 * @param <R> Type du repository
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractSearchService<D extends BaseSearchDocument, R extends ElasticsearchRepository<D, String>> {

    protected final R repository;
    protected final ElasticsearchOperations elasticsearchOperations;

    /**
     * Retourne le nom du type de document pour les logs.
     */
    protected abstract String getDocumentType();

    /**
     * Indexe un document.
     */
    public D index(D document) {
        log.debug("Indexation du document {} avec ID: {}", getDocumentType(), document.getEntityId());
        document.initIndexMetadata();
        D indexed = repository.save(document);
        log.info("Document {} indexé avec ID: {}", getDocumentType(), indexed.getEntityId());
        return indexed;
    }

    /**
     * Indexe plusieurs documents en batch.
     */
    public List<D> indexAll(List<D> documents) {
        log.debug("Indexation de {} documents {}", documents.size(), getDocumentType());
        documents.forEach(BaseSearchDocument::initIndexMetadata);
        List<D> indexed = (List<D>) repository.saveAll(documents);
        log.info("{} documents {} indexés", indexed.size(), getDocumentType());
        return indexed;
    }

    /**
     * Supprime un document de l'index.
     */
    public void deleteFromIndex(String id) {
        log.debug("Suppression du document {} avec ID: {}", getDocumentType(), id);
        repository.deleteById(id);
        log.info("Document {} supprimé avec ID: {}", getDocumentType(), id);
    }

    /**
     * Supprime un document par entity ID.
     */
    public void deleteByEntityId(UUID entityId) {
        log.debug("Suppression du document {} avec entityId: {}", getDocumentType(), entityId);
        repository.deleteById(entityId.toString());
        log.info("Document {} supprimé avec entityId: {}", getDocumentType(), entityId);
    }

    /**
     * Recherche un document par son ID.
     */
    public Optional<D> findById(String id) {
        log.debug("Recherche du document {} avec ID: {}", getDocumentType(), id);
        return repository.findById(id);
    }

    /**
     * Recherche par entity ID.
     */
    public Optional<D> findByEntityId(UUID entityId) {
        log.debug("Recherche du document {} avec entityId: {}", getDocumentType(), entityId);
        return repository.findById(entityId.toString());
    }

    /**
     * Recherche tous les documents.
     */
    public List<D> findAll() {
        log.debug("Récupération de tous les documents {}", getDocumentType());
        return (List<D>) repository.findAll();
    }

    /**
     * Recherche avec pagination.
     */
    public Page<D> findAll(Pageable pageable) {
        log.debug("Recherche paginée de documents {} - page: {}, size: {}", 
            getDocumentType(), pageable.getPageNumber(), pageable.getPageSize());
        return repository.findAll(pageable);
    }

    /**
     * Recherche par texte libre.
     */
    public List<D> search(String searchText) {
        log.debug("Recherche de documents {} avec le texte: {}", getDocumentType(), searchText);
        
        // À implémenter selon les besoins spécifiques de chaque document
        // Exemple de recherche basique:
        Criteria criteria = new Criteria().expression(searchText);
        Query query = new CriteriaQuery(criteria);
        
        SearchHits<D> searchHits = elasticsearchOperations.search(
            query, 
            (Class<D>) getDocumentClass()
        );
        
        List<D> results = searchHits.stream()
            .map(SearchHit::getContent)
            .collect(Collectors.toList());
        
        log.info("Recherche de '{}' : {} résultats trouvés", searchText, results.size());
        return results;
    }

    /**
     * Compte le nombre total de documents.
     */
    public long count() {
        return repository.count();
    }

    /**
     * Vérifie si un document existe.
     */
    public boolean exists(String id) {
        return repository.existsById(id);
    }

    /**
     * Supprime tous les documents (ATTENTION : à utiliser avec précaution).
     */
    public void deleteAll() {
        log.warn("Suppression de TOUS les documents {}", getDocumentType());
        repository.deleteAll();
    }

    /**
     * Retourne la classe du document pour les opérations Elasticsearch.
     * À implémenter dans les classes filles.
     */
    protected abstract Class<D> getDocumentClass();
}
