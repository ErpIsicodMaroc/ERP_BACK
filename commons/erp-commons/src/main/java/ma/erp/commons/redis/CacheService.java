package ma.erp.commons.redis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Service générique pour la gestion du cache Redis.
 * Fournit des méthodes simplifiées pour les opérations de cache courantes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Sauvegarde une valeur dans le cache.
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("Valeur mise en cache avec la clé: {}", key);
        } catch (Exception ex) {
            log.error("Erreur lors de la mise en cache de {}: {}", key, ex.getMessage(), ex);
        }
    }

    /**
     * Sauvegarde une valeur dans le cache avec expiration.
     */
    public void set(String key, Object value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
            log.debug("Valeur mise en cache avec la clé: {} (TTL: {})", key, ttl);
        } catch (Exception ex) {
            log.error("Erreur lors de la mise en cache de {}: {}", key, ex.getMessage(), ex);
        }
    }

    /**
     * Sauvegarde une valeur avec expiration en secondes.
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
            log.debug("Valeur mise en cache avec la clé: {} (timeout: {} {})", 
                key, timeout, unit);
        } catch (Exception ex) {
            log.error("Erreur lors de la mise en cache de {}: {}", key, ex.getMessage(), ex);
        }
    }

    /**
     * Récupère une valeur du cache.
     */
    public Optional<Object> get(String key) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                log.debug("Valeur récupérée du cache pour la clé: {}", key);
            } else {
                log.debug("Aucune valeur trouvée dans le cache pour la clé: {}", key);
            }
            return Optional.ofNullable(value);
        } catch (Exception ex) {
            log.error("Erreur lors de la récupération du cache pour {}: {}", 
                key, ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    /**
     * Récupère une valeur typée du cache.
     */
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value == null) {
                log.debug("Aucune valeur trouvée dans le cache pour la clé: {}", key);
                return Optional.empty();
            }
            
            // Si la valeur est déjà du bon type
            if (clazz.isInstance(value)) {
                log.debug("Valeur récupérée du cache pour la clé: {}", key);
                return Optional.of((T) value);
            }
            
            // Sinon, tenter une conversion via Jackson
            T converted = objectMapper.convertValue(value, clazz);
            log.debug("Valeur convertie et récupérée du cache pour la clé: {}", key);
            return Optional.of(converted);
            
        } catch (Exception ex) {
            log.error("Erreur lors de la récupération typée du cache pour {}: {}", 
                key, ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    /**
     * Récupère une valeur avec type générique complexe.
     */
    public <T> Optional<T> get(String key, TypeReference<T> typeReference) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value == null) {
                log.debug("Aucune valeur trouvée dans le cache pour la clé: {}", key);
                return Optional.empty();
            }
            
            T converted = objectMapper.convertValue(value, typeReference);
            log.debug("Valeur convertie et récupérée du cache pour la clé: {}", key);
            return Optional.of(converted);
            
        } catch (Exception ex) {
            log.error("Erreur lors de la récupération avec TypeReference pour {}: {}", 
                key, ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    /**
     * Supprime une valeur du cache.
     */
    public boolean delete(String key) {
        try {
            Boolean deleted = redisTemplate.delete(key);
            if (Boolean.TRUE.equals(deleted)) {
                log.debug("Clé supprimée du cache: {}", key);
                return true;
            }
            log.debug("Clé non trouvée dans le cache: {}", key);
            return false;
        } catch (Exception ex) {
            log.error("Erreur lors de la suppression du cache pour {}: {}", 
                key, ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Supprime plusieurs clés du cache.
     */
    public long delete(Set<String> keys) {
        try {
            Long deleted = redisTemplate.delete(keys);
            log.debug("{} clés supprimées du cache", deleted);
            return deleted != null ? deleted : 0;
        } catch (Exception ex) {
            log.error("Erreur lors de la suppression multiple du cache: {}", 
                ex.getMessage(), ex);
            return 0;
        }
    }

    /**
     * Vérifie si une clé existe dans le cache.
     */
    public boolean exists(String key) {
        try {
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception ex) {
            log.error("Erreur lors de la vérification d'existence pour {}: {}", 
                key, ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Définit l'expiration d'une clé existante.
     */
    public boolean expire(String key, Duration ttl) {
        try {
            Boolean result = redisTemplate.expire(key, ttl);
            if (Boolean.TRUE.equals(result)) {
                log.debug("Expiration définie pour la clé {} : {}", key, ttl);
                return true;
            }
            return false;
        } catch (Exception ex) {
            log.error("Erreur lors de la définition de l'expiration pour {}: {}", 
                key, ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Récupère le temps restant avant expiration (en secondes).
     */
    public long getExpire(String key) {
        try {
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            return ttl != null ? ttl : -1;
        } catch (Exception ex) {
            log.error("Erreur lors de la récupération du TTL pour {}: {}", 
                key, ex.getMessage(), ex);
            return -1;
        }
    }

    /**
     * Incrémente une valeur numérique dans le cache.
     */
    public long increment(String key) {
        try {
            Long result = redisTemplate.opsForValue().increment(key);
            log.debug("Valeur incrémentée pour la clé {}: {}", key, result);
            return result != null ? result : 0;
        } catch (Exception ex) {
            log.error("Erreur lors de l'incrémentation pour {}: {}", 
                key, ex.getMessage(), ex);
            return 0;
        }
    }

    /**
     * Incrémente une valeur avec un delta spécifique.
     */
    public long increment(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            log.debug("Valeur incrémentée de {} pour la clé {}: {}", delta, key, result);
            return result != null ? result : 0;
        } catch (Exception ex) {
            log.error("Erreur lors de l'incrémentation avec delta pour {}: {}", 
                key, ex.getMessage(), ex);
            return 0;
        }
    }

    /**
     * Décrémente une valeur numérique dans le cache.
     */
    public long decrement(String key) {
        try {
            Long result = redisTemplate.opsForValue().decrement(key);
            log.debug("Valeur décrémentée pour la clé {}: {}", key, result);
            return result != null ? result : 0;
        } catch (Exception ex) {
            log.error("Erreur lors de la décrémentation pour {}: {}", 
                key, ex.getMessage(), ex);
            return 0;
        }
    }

    /**
     * Vide tout le cache (ATTENTION : à utiliser avec précaution).
     */
    public void flushAll() {
        try {
            redisTemplate.getConnectionFactory()
                .getConnection()
                .serverCommands()
                .flushAll();
            log.warn("FLUSH ALL: Tout le cache Redis a été vidé");
        } catch (Exception ex) {
            log.error("Erreur lors du flush du cache: {}", ex.getMessage(), ex);
        }
    }

    /**
     * Récupère toutes les clés correspondant à un pattern.
     */
    public Set<String> keys(String pattern) {
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            log.debug("Récupération des clés avec le pattern {}: {} clés trouvées", 
                pattern, keys != null ? keys.size() : 0);
            return keys;
        } catch (Exception ex) {
            log.error("Erreur lors de la récupération des clés pour le pattern {}: {}", 
                pattern, ex.getMessage(), ex);
            return Set.of();
        }
    }
}
