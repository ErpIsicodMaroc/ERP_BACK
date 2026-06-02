# ERP Commons Library

Librairie partagée pour tous les microservices ERP. Fournit des abstractions, utilitaires et classes de base pour standardiser le développement.

## 📦 Installation

Ajoutez cette dépendance dans le `pom.xml` de votre microservice :

```xml
<dependency>
    <groupId>ma.erp</groupId>
    <artifactId>erp-commons</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 🏗️ Build de la librairie

```bash
cd commons/erp-commons
mvnw clean install
```

## 📚 Composants Principaux

### 1. Entités et DTOs de Base

#### BaseEntity
Classe abstraite pour toutes les entités JPA avec :
- ID (UUID)
- Timestamps (createdAt, updatedAt)
- Audit (createdBy, updatedBy)
- Soft delete (deleted, deletedAt, deletedBy)
- Versioning optimiste

```java
@Entity
public class User extends BaseEntity {
    private String username;
    private String email;
}
```

#### BaseDTO
DTO de base avec les champs d'audit.

```java
@Data
@EqualsAndHashCode(callSuper = true)
public class UserDTO extends BaseDTO {
    private String username;
    private String email;
}
```

#### PageRequestDTO & PageResponseDTO
Gestion standardisée de la pagination.

```java
PageRequestDTO request = PageRequestDTO.builder()
    .page(0)
    .size(10)
    .sortBy("createdAt")
    .sortDirection("DESC")
    .build();

PageResponseDTO<UserDTO> response = userService.findAll(request);
```

#### ApiResponse
Wrapper standardisé pour toutes les réponses API.

```java
ApiResponse.success(data);
ApiResponse.error("Message d'erreur", "ERROR_CODE");
```

### 2. Repository Générique

```java
public interface UserRepository extends BaseRepository<User> {
    // Hérite automatiquement de :
    // - findAllActive()
    // - findByIdActive(UUID id)
    // - countActive()
    // etc.
}
```

### 3. Service Générique

```java
@Service
public class UserService extends AbstractBaseService<User, UserDTO, UserRepository> {
    
    public UserService(UserRepository repository) {
        super(repository);
    }

    @Override
    protected User toEntity(UserDTO dto) {
        // Mapper DTO → Entity
    }

    @Override
    protected UserDTO toDto(User entity) {
        // Mapper Entity → DTO
    }

    @Override
    protected String getEntityName() {
        return "User";
    }
}
```

### 4. Controller Générique

```java
@RestController
@RequestMapping("/api/users")
public class UserController extends BaseController<UserDTO, UserService> {
    
    public UserController(UserService service) {
        super(service);
    }

    @Override
    protected String getEntityName() {
        return "User";
    }

    // Hérite automatiquement des endpoints :
    // POST   /api/users
    // PUT    /api/users/{id}
    // DELETE /api/users/{id}
    // GET    /api/users/{id}
    // GET    /api/users
    // GET    /api/users/page
}
```

### 5. Kafka - Événements

#### Publication d'événements

```java
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final EventPublisher eventPublisher;

    public void createUser(User user) {
        // Logique métier...
        
        // Publier un événement
        DomainEvent<UserDTO> event = DomainEvent.created(
            "User", 
            user.getId().toString(), 
            userDTO
        );
        event.initMetadata("USER_CREATED", "auth-service");
        
        eventPublisher.publish(KafkaTopics.USER_CREATED, event);
    }
}
```

#### Consommation d'événements

```java
@Component
public class UserEventConsumer extends AbstractEventConsumer<UserDTO> {
    
    @KafkaListener(topics = KafkaTopics.USER_CREATED, groupId = "my-service")
    public void onUserCreated(
        ConsumerRecord<String, DomainEvent<UserDTO>> record,
        Acknowledgment ack) {
        
        processMessage(record, ack);
    }

    @Override
    protected void handleDomainEvent(DomainEvent<UserDTO> event) {
        // Traiter l'événement
        UserDTO user = event.getAfter();
        log.info("Utilisateur créé: {}", user);
    }

    @Override
    protected String getConsumerName() {
        return "UserEventConsumer";
    }
}
```

### 6. Redis - Cache

```java
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final CacheService cacheService;

    public UserDTO findById(UUID id) {
        // Vérifier le cache
        Optional<UserDTO> cached = cacheService.get(
            CacheKeys.userById(id), 
            UserDTO.class
        );
        
        if (cached.isPresent()) {
            return cached.get();
        }
        
        // Récupérer depuis la DB
        UserDTO user = // ...
        
        // Mettre en cache (TTL 1 heure)
        cacheService.set(
            CacheKeys.userById(id), 
            user, 
            Duration.ofHours(1)
        );
        
        return user;
    }
}
```

### 7. Elasticsearch - Recherche

```java
@Document(indexName = "users")
@Data
@EqualsAndHashCode(callSuper = true)
public class UserSearchDocument extends BaseSearchDocument {
    
    @Field(type = FieldType.Text)
    private String username;
    
    @Field(type = FieldType.Keyword)
    private String email;
}

@Service
public class UserSearchService extends AbstractSearchService<UserSearchDocument, UserSearchRepository> {
    
    public UserSearchService(
        UserSearchRepository repository,
        ElasticsearchOperations operations) {
        super(repository, operations);
    }

    @Override
    protected String getDocumentType() {
        return "User";
    }

    @Override
    protected Class<UserSearchDocument> getDocumentClass() {
        return UserSearchDocument.class;
    }
}
```

### 8. MinIO - Stockage de fichiers

```java
@Service
@RequiredArgsConstructor
public class DocumentService {
    
    private final FileStorageService fileStorageService;

    public String uploadDocument(MultipartFile file) {
        // Upload avec nom généré
        String filename = fileStorageService.uploadFileWithGeneratedName(
            "documents", 
            file
        );
        
        return filename;
    }

    public byte[] downloadDocument(String filename) {
        return fileStorageService.downloadFile("documents", filename);
    }

    public String getDownloadUrl(String filename) {
        // URL valide pendant 15 minutes
        return fileStorageService.getPresignedUrl(
            "documents", 
            filename, 
            15
        );
    }
}
```

### 9. Exceptions

```java
// Ressource non trouvée
throw new ResourceNotFoundException("User", userId);

// Erreur métier
throw new BusinessException("Email déjà utilisé", "EMAIL_ALREADY_EXISTS");
```

Le `GlobalExceptionHandler` intercepte automatiquement toutes les exceptions et retourne des réponses standardisées.

### 10. Utilitaires

```java
// CommonUtils
String uuid = CommonUtils.generateUUID().toString();
String json = CommonUtils.toJson(object);
String masked = CommonUtils.maskString("password123", 2); // "pa**********"

// SecurityUtils
Optional<String> currentUser = SecurityUtils.getCurrentUser();
boolean isAuth = SecurityUtils.isAuthenticated();
boolean isAdmin = SecurityUtils.hasRole("ADMIN");
```

## 🎯 Topics Kafka Prédéfinis

Utilisez la classe `KafkaTopics` pour accéder aux noms de topics :

```java
KafkaTopics.USER_CREATED
KafkaTopics.ORDER_CREATED
KafkaTopics.INVOICE_PAID
// etc.
```

## 🔑 Clés Redis Standardisées

Utilisez la classe `CacheKeys` pour générer des clés cohérentes :

```java
CacheKeys.userById(userId)
CacheKeys.ordersByCustomer(customerId)
CacheKeys.sessionToken(token)
// etc.
```

## ⚙️ Configuration dans les Microservices

Ajoutez dans votre `application.yml` :

```yaml
spring:
  jpa:
    properties:
      hibernate:
        enable_lazy_load_no_trans: true
  data:
    jpa:
      repositories:
        enabled: true
```

## 📝 Notes Importantes

1. **Soft Delete** : Par défaut, toutes les suppressions sont des soft deletes. Utilisez `hardDelete()` uniquement si nécessaire.

2. **Audit** : L'audit est automatique grâce à `@CreatedBy`, `@LastModifiedBy`, etc. Assurez-vous que Spring Security est configuré.

3. **Versioning** : Le `@Version` gère automatiquement le versioning optimiste pour éviter les conflits de mise à jour.

4. **Cache** : Pensez à invalider le cache lors des mises à jour/suppressions.

5. **Kafka** : Tous les événements doivent appeler `initMetadata()` avant publication.

## 🚀 Prochaines Étapes

Après avoir installé cette librairie :

1. Ajoutez la dépendance dans chaque microservice
2. Étendez les classes de base (BaseEntity, BaseController, etc.)
3. Utilisez les abstractions Kafka, Redis, Elasticsearch selon vos besoins
4. Suivez les conventions de nommage pour les topics et clés de cache

## 📄 Licence

Propriétaire - ERP Maroc © 2026
