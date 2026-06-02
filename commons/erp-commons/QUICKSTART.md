# 🚀 Guide de Démarrage Rapide - ERP Commons

## Étape 1 : Build de la librairie

```bash
cd commons/erp-commons
mvnw.cmd clean install
```

Cette commande va :
- Compiler la librairie
- Exécuter les tests
- Installer la librairie dans votre repository Maven local (~/.m2/repository)

## Étape 2 : Utiliser dans un microservice

### Dans le pom.xml du microservice

```xml
<dependencies>
    <!-- ERP Commons Library -->
    <dependency>
        <groupId>ma.erp</groupId>
        <artifactId>erp-commons</artifactId>
        <version>1.0.0</version>
    </dependency>
    
    <!-- Autres dépendances... -->
</dependencies>
```

## Étape 3 : Exemple complet d'utilisation

### 1. Créer une entité

```java
package ma.erp.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ma.erp.commons.entity.BaseEntity;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User extends BaseEntity {
    
    @Column(nullable = false, unique = true)
    private String username;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
}
```

### 2. Créer un DTO

```java
package ma.erp.auth.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ma.erp.commons.dto.BaseDTO;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserDTO extends BaseDTO {
    private String username;
    private String email;
}
```

### 3. Créer un Repository

```java
package ma.erp.auth.repository;

import ma.erp.auth.entity.User;
import ma.erp.commons.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends BaseRepository<User> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}
```

### 4. Créer un Service

```java
package ma.erp.auth.service;

import lombok.extern.slf4j.Slf4j;
import ma.erp.auth.dto.UserDTO;
import ma.erp.auth.entity.User;
import ma.erp.auth.repository.UserRepository;
import ma.erp.commons.kafka.config.KafkaTopics;
import ma.erp.commons.kafka.event.DomainEvent;
import ma.erp.commons.kafka.producer.EventPublisher;
import ma.erp.commons.redis.CacheKeys;
import ma.erp.commons.redis.CacheService;
import ma.erp.commons.service.AbstractBaseService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class UserService extends AbstractBaseService<User, UserDTO, UserRepository> {
    
    private final EventPublisher eventPublisher;
    private final CacheService cacheService;

    public UserService(
            UserRepository repository,
            EventPublisher eventPublisher,
            CacheService cacheService) {
        super(repository);
        this.eventPublisher = eventPublisher;
        this.cacheService = cacheService;
    }

    @Override
    public UserDTO create(UserDTO dto) {
        // Créer l'utilisateur
        UserDTO created = super.create(dto);
        
        // Publier un événement Kafka
        DomainEvent<UserDTO> event = DomainEvent.created(
            "User", 
            created.getId().toString(), 
            created
        );
        event.initMetadata("USER_CREATED", "auth-user-service");
        eventPublisher.publish(KafkaTopics.USER_CREATED, event);
        
        // Mettre en cache
        cacheService.set(
            CacheKeys.userById(created.getId()), 
            created, 
            Duration.ofHours(1)
        );
        
        return created;
    }

    @Override
    public Optional<UserDTO> findById(UUID id) {
        // Vérifier le cache d'abord
        Optional<UserDTO> cached = cacheService.get(
            CacheKeys.userById(id), 
            UserDTO.class
        );
        
        if (cached.isPresent()) {
            log.debug("Utilisateur trouvé dans le cache: {}", id);
            return cached;
        }
        
        // Sinon, récupérer depuis la DB
        Optional<UserDTO> user = super.findById(id);
        
        // Mettre en cache si trouvé
        user.ifPresent(dto -> 
            cacheService.set(
                CacheKeys.userById(id), 
                dto, 
                Duration.ofHours(1)
            )
        );
        
        return user;
    }

    @Override
    protected User toEntity(UserDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        return user;
    }

    @Override
    protected UserDTO toDto(User entity) {
        UserDTO dto = new UserDTO();
        dto.setId(entity.getId());
        dto.setUsername(entity.getUsername());
        dto.setEmail(entity.getEmail());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    @Override
    protected String getEntityName() {
        return "User";
    }
}
```

### 5. Créer un Controller

```java
package ma.erp.auth.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import ma.erp.auth.dto.UserDTO;
import ma.erp.auth.service.UserService;
import ma.erp.commons.web.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Gestion des utilisateurs")
public class UserController extends BaseController<UserDTO, UserService> {

    public UserController(UserService service) {
        super(service);
    }

    @Override
    protected String getEntityName() {
        return "User";
    }

    // Tous les endpoints CRUD sont automatiquement disponibles :
    // POST   /api/users              - Créer un utilisateur
    // PUT    /api/users/{id}         - Mettre à jour
    // DELETE /api/users/{id}         - Supprimer (soft)
    // DELETE /api/users/{id}/hard    - Supprimer définitivement
    // PATCH  /api/users/{id}/restore - Restaurer
    // GET    /api/users/{id}         - Récupérer par ID
    // GET    /api/users              - Récupérer tous
    // GET    /api/users/page         - Récupérer avec pagination
    // GET    /api/users/count        - Compter
    // GET    /api/users/{id}/exists  - Vérifier existence
}
```

### 6. Consumer Kafka (optionnel)

```java
package ma.erp.comptabilite.consumer;

import lombok.extern.slf4j.Slf4j;
import ma.erp.auth.dto.UserDTO;
import ma.erp.commons.kafka.config.KafkaTopics;
import ma.erp.commons.kafka.consumer.AbstractEventConsumer;
import ma.erp.commons.kafka.event.DomainEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserEventConsumer extends AbstractEventConsumer<UserDTO> {

    @KafkaListener(
        topics = KafkaTopics.USER_CREATED,
        groupId = "comptabilite-service"
    )
    public void onUserCreated(
            ConsumerRecord<String, DomainEvent<UserDTO>> record,
            Acknowledgment ack) {
        processMessage(record, ack);
    }

    @Override
    protected void handleDomainEvent(DomainEvent<UserDTO> event) {
        UserDTO user = event.getAfter();
        log.info("Nouvel utilisateur créé: {} - {}", user.getUsername(), user.getEmail());
        
        // Créer un compte comptable pour cet utilisateur, etc.
    }

    @Override
    protected String getConsumerName() {
        return "UserEventConsumer";
    }
}
```

## 📊 Résultat Final

Avec cette configuration, vous avez automatiquement :

✅ **Endpoints REST complets** :
- `POST /api/users` - Créer
- `PUT /api/users/{id}` - Mettre à jour
- `DELETE /api/users/{id}` - Supprimer
- `GET /api/users/{id}` - Récupérer par ID
- `GET /api/users/page?page=0&size=10` - Pagination
- etc.

✅ **Fonctionnalités automatiques** :
- Soft delete
- Audit (createdBy, updatedBy)
- Timestamps
- Versioning optimiste
- Gestion d'erreurs standardisée
- Documentation Swagger

✅ **Intégrations** :
- Kafka (événements)
- Redis (cache)
- PostgreSQL (base de données)

✅ **Moins de code boilerplate** :
- ~80% de code en moins par entité
- Code standardisé et maintenable
- Abstractions réutilisables

## 🎯 Prochaines Étapes

1. **Build la librairie** : `mvnw clean install`
2. **Ajouter la dépendance** dans vos microservices
3. **Étendre les classes de base** selon vos besoins
4. **Profiter** des abstractions ! 🚀

## 💡 Astuces

- Utilisez `BaseEntity` pour toutes vos entités
- Utilisez `BaseRepository` pour tous vos repositories
- Utilisez `AbstractBaseService` pour tous vos services
- Utilisez `BaseController` pour tous vos controllers
- Utilisez `KafkaTopics` pour les noms de topics
- Utilisez `CacheKeys` pour les clés Redis

## 📞 Support

Pour toute question sur l'utilisation de cette librairie, consultez le [README.md](README.md) complet.
