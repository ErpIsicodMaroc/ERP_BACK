# Developer Toolkit Service

Service de génération automatique de code pour l'écosystème ERP ISICOD.

## Vue d'ensemble

Le Developer Toolkit Service est un microservice d'infrastructure qui automatise la génération de code CRUD complet.
Il génère en quelques secondes les fichiers Entity, DTO, Repository, Service, Controller, Mapper, Tests et Liquibase
pour n'importe quel microservice du répertoire `services/`.

**Package cible** : `net.isicod.erp.*` — le même préfixe que tous les microservices existants.

## Architecture dans le projet

```
erp_isicod/
├── commons/erp-commons/         # Librairie partagée (BaseEntity, BaseService, ApiResponse...)
├── infrastructure/
│   ├── developer-toolkit-service/   # <-- CE SERVICE (port 8096)
│   ├── api-gateway/                 # (port 8080)
│   ├── config-server/               # (port 8888)
│   └── eureka-server/               # (port 8761)
└── services/
    ├── auth-user-service/           # Authentification & utilisateurs
    ├── comptabilite-service/        # Comptabilité & facturation
    ├── projet-service/              # Gestion de projets
    ├── rh-paie-service/             # RH & paie
    └── vente-service/               # Gestion des ventes
```

## Fonctionnalités

| Endpoint | Méthode | Description |
|----------|---------|-------------|
| `/api/v1/toolkit/generate/entity` | POST | Génère le code CRUD complet |
| `/api/v1/toolkit/validate` | POST | Valide du code Java/SQL/YAML |
| `/api/v1/toolkit/test-data/generate` | POST | Génère des données de test |
| `/api/v1/toolkit/diagnostic` | GET | Diagnostic système |
| `/api/v1/toolkit/health` | GET | État du service |
| `/api/v1/toolkit/capabilities` | GET | Liste des capacités |

### Fichiers générés par endpoint `/generate/entity`

- `Entity.java` — Entité JPA avec annotations complètes
- `CreateEntityDTO.java` / `UpdateEntityDTO.java` / `EntityResponseDTO.java` — DTOs
- `EntityRepository.java` — Spring Data JPA Repository
- `EntityService.java` + `EntityServiceImpl.java` — Couche service
- `EntityController.java` — REST Controller avec Swagger
- `EntityMapper.java` — MapStruct Mapper
- `EntityTest.java` — Tests unitaires
- `changelog-entity.xml` — Script Liquibase

## Démarrage rapide

### Prérequis

- Java 21
- Maven 3.8+
- erp-commons installé (`cd commons/erp-commons && mvn clean install`)

### Compilation et démarrage

```bash
cd infrastructure/developer-toolkit-service
mvn clean package -DskipTests
java -jar target/developer-toolkit-service-0.0.1-SNAPSHOT.jar
```

Le service démarre sur le port **8096**.

---

## Guide d'utilisation depuis les microservices

Ce guide montre comment utiliser le toolkit pour générer du code CRUD dans chaque microservice du répertoire `services/`.

### Workflow complet

```
1. Démarrer le developer-toolkit-service (port 8096)
2. Envoyer une requête POST avec la description de l'entité
3. Récupérer les fichiers générés dans la réponse JSON
4. Copier chaque fichier dans l'arborescence du microservice cible
5. Ajouter les dépendances manquantes dans le pom.xml du service
6. Compiler et tester : mvn clean compile
```

---

### Exemple 1 : Générer une entité Facture pour `comptabilite-service`

#### Requête curl

```bash
curl -X POST http://localhost:8096/api/v1/toolkit/generate/entity \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "comptabilite-service",
    "entityName": "Facture",
    "description": "Entité représentant une facture comptable",
    "fields": [
      {
        "name": "numero",
        "type": "String",
        "description": "Numéro unique de facture",
        "required": true,
        "unique": true,
        "maxLength": 20
      },
      {
        "name": "dateEmission",
        "type": "LocalDate",
        "description": "Date émission de la facture",
        "required": true
      },
      {
        "name": "montantHT",
        "type": "BigDecimal",
        "description": "Montant hors taxes",
        "required": true
      },
      {
        "name": "tauxTVA",
        "type": "BigDecimal",
        "description": "Taux de TVA appliqué"
      },
      {
        "name": "montantTTC",
        "type": "BigDecimal",
        "description": "Montant TTC",
        "required": true
      },
      {
        "name": "clientId",
        "type": "UUID",
        "description": "Identifiant du client",
        "required": true
      },
      {
        "name": "statut",
        "type": "String",
        "description": "Statut : BROUILLON, VALIDEE, PAYEE, ANNULEE",
        "required": true,
        "maxLength": 20
      },
      {
        "name": "notes",
        "type": "String",
        "description": "Notes ou observations",
        "maxLength": 500
      }
    ],
    "options": {
      "generateEntity": true,
      "generateDTOs": true,
      "generateRepository": true,
      "generateService": true,
      "generateController": true,
      "generateMapper": true,
      "generateLiquibase": true,
      "generateTests": true,
      "extendBaseClasses": true,
      "enableAudit": true,
      "enableVersioning": true,
      "softDelete": true,
      "enableValidation": true
    }
  }'
```

#### Package généré automatiquement

Le `serviceName: "comptabilite-service"` produit automatiquement le package :
```
net.isicod.erp.comptabiliteservice
```

#### Où copier les fichiers dans comptabilite-service

```
services/comptabilite-service/src/main/java/net/isicod/erp/comptabiliteservice/
├── entity/
│   └── Facture.java
├── dto/
│   ├── CreateFactureDTO.java
│   ├── UpdateFactureDTO.java
│   └── FactureResponseDTO.java
├── repository/
│   └── FactureRepository.java
├── service/
│   ├── FactureService.java
│   └── FactureServiceImpl.java
├── controller/
│   └── FactureController.java
└── mapper/
    └── FactureMapper.java

services/comptabilite-service/src/test/java/net/isicod/erp/comptabiliteservice/
└── FactureTest.java

services/comptabilite-service/src/main/resources/db/changelog/
└── changelog-facture.xml
```

#### Dépendances à ajouter dans le pom.xml du service cible

Si le service cible n'a pas encore ces dépendances, ajoutez-les :

```xml
<!-- erp-commons (BaseEntity, BaseService, ApiResponse...) -->
<dependency>
    <groupId>ma.erp</groupId>
    <artifactId>erp-commons</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- MapStruct (pour les Mappers) -->
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>1.5.5.Final</version>
</dependency>
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct-processor</artifactId>
    <version>1.5.5.Final</version>
    <scope>provided</scope>
</dependency>

<!-- Liquibase (pour les scripts de migration) -->
<dependency>
    <groupId>org.liquibase</groupId>
    <artifactId>liquibase-core</artifactId>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>

<!-- Spring Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- Validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

---

### Exemple 2 : Générer une entité Employe pour `rh-paie-service`

```bash
curl -X POST http://localhost:8096/api/v1/toolkit/generate/entity \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "rh-paie-service",
    "entityName": "Employe",
    "description": "Employé de l'\''entreprise",
    "fields": [
      { "name": "matricule", "type": "String", "required": true, "unique": true, "maxLength": 10 },
      { "name": "nom", "type": "String", "required": true, "maxLength": 100 },
      { "name": "prenom", "type": "String", "required": true, "maxLength": 100 },
      { "name": "cin", "type": "String", "unique": true, "maxLength": 20 },
      { "name": "dateNaissance", "type": "LocalDate" },
      { "name": "dateEmbauche", "type": "LocalDate", "required": true },
      { "name": "salaireBrut", "type": "BigDecimal", "required": true },
      { "name": "departement", "type": "String", "maxLength": 50 },
      { "name": "poste", "type": "String", "maxLength": 100 },
      { "name": "email", "type": "String", "maxLength": 150 },
      { "name": "telephone", "type": "String", "maxLength": 20 },
      { "name": "actif", "type": "Boolean" }
    ],
    "options": {
      "generateEntity": true,
      "generateDTOs": true,
      "generateRepository": true,
      "generateService": true,
      "generateController": true,
      "generateMapper": true,
      "generateLiquibase": true,
      "generateTests": true,
      "extendBaseClasses": true,
      "enableAudit": true,
      "softDelete": true,
      "enableValidation": true
    }
  }'
```

**Package généré** : `net.isicod.erp.rhpaieservice`

**Arborescence cible** :
```
services/rh-paie-service/src/main/java/net/isicod/erp/rhpaieservice/
├── entity/Employe.java
├── dto/{CreateEmployeDTO, UpdateEmployeDTO, EmployeResponseDTO}.java
├── repository/EmployeRepository.java
├── service/{EmployeService, EmployeServiceImpl}.java
├── controller/EmployeController.java
└── mapper/EmployeMapper.java
```

---

### Exemple 3 : Générer une entité Produit pour `vente-service`

```bash
curl -X POST http://localhost:8096/api/v1/toolkit/generate/entity \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "vente-service",
    "entityName": "Produit",
    "description": "Produit en vente",
    "fields": [
      { "name": "reference", "type": "String", "required": true, "unique": true, "maxLength": 30 },
      { "name": "designation", "type": "String", "required": true, "maxLength": 200 },
      { "name": "prixUnitaire", "type": "BigDecimal", "required": true },
      { "name": "quantiteStock", "type": "Integer" },
      { "name": "categorie", "type": "String", "maxLength": 50 },
      { "name": "description", "type": "String", "maxLength": 1000 },
      { "name": "actif", "type": "Boolean" }
    ],
    "options": {
      "generateEntity": true,
      "generateDTOs": true,
      "generateRepository": true,
      "generateService": true,
      "generateController": true,
      "generateMapper": true,
      "generateLiquibase": true,
      "extendBaseClasses": true,
      "enableValidation": true
    }
  }'
```

**Package généré** : `net.isicod.erp.venteservice`

---

### Exemple 4 : Générer une entité Projet pour `projet-service`

```bash
curl -X POST http://localhost:8096/api/v1/toolkit/generate/entity \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "projet-service",
    "entityName": "Projet",
    "description": "Projet géré par l'\''entreprise",
    "fields": [
      { "name": "code", "type": "String", "required": true, "unique": true, "maxLength": 20 },
      { "name": "nom", "type": "String", "required": true, "maxLength": 200 },
      { "name": "description", "type": "String", "maxLength": 2000 },
      { "name": "dateDebut", "type": "LocalDate", "required": true },
      { "name": "dateFin", "type": "LocalDate" },
      { "name": "budget", "type": "BigDecimal" },
      { "name": "statut", "type": "String", "required": true, "maxLength": 30 },
      { "name": "responsableId", "type": "UUID" },
      { "name": "clientId", "type": "UUID" }
    ],
    "options": {
      "generateEntity": true,
      "generateDTOs": true,
      "generateRepository": true,
      "generateService": true,
      "generateController": true,
      "generateMapper": true,
      "generateLiquibase": true,
      "generateTests": true,
      "extendBaseClasses": true,
      "enableAudit": true,
      "softDelete": true
    }
  }'
```

**Package généré** : `net.isicod.erp.projetservice`

---

### Utilisation programmatique avec RestTemplate (depuis un autre microservice)

Si un microservice doit appeler le toolkit **au runtime** (cas avancé) :

```java
package net.isicod.erp.comptabiliteservice.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

@Component
public class ToolkitClient {

    private final RestTemplate restTemplate;
    private static final String TOOLKIT_URL = "http://developer-toolkit-service/api/v1/toolkit";

    public ToolkitClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Exemple : appeler le diagnostic du toolkit
     */
    public String getDiagnostic() {
        ResponseEntity<String> response = restTemplate.getForEntity(
            TOOLKIT_URL + "/diagnostic", String.class
        );
        return response.getBody();
    }

    /**
     * Exemple : valider du code
     */
    public String validateCode(String code, String language) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = String.format(
            "{\"code\": \"%s\", \"language\": \"%s\", \"strictMode\": false}",
            code.replace("\"", "\\\""), language
        );

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
            TOOLKIT_URL + "/validate", request, String.class
        );
        return response.getBody();
    }
}
```

> **Note** : L'utilisation principale du toolkit est via `curl` ou Swagger UI pendant le développement.
> L'appel programmatique n'est nécessaire que dans des cas avancés (ex: portail développeur).

---

### Utilisation via Swagger UI

1. Démarrer le service : `java -jar target/developer-toolkit-service-0.0.1-SNAPSHOT.jar`
2. Ouvrir dans le navigateur : **http://localhost:8096/swagger-ui.html**
3. Naviguer vers `POST /api/v1/toolkit/generate/entity`
4. Cliquer sur "Try it out", coller un JSON d'exemple, cliquer "Execute"
5. Copier les fichiers depuis la réponse JSON

---

### Script d'automatisation PowerShell

Ce script appelle le toolkit et crée automatiquement les fichiers dans le microservice cible :

```powershell
# generate-entity.ps1
# Usage: .\generate-entity.ps1 -RequestFile facture-request.json -TargetService comptabilite-service

param(
    [Parameter(Mandatory=$true)]
    [string]$RequestFile,

    [Parameter(Mandatory=$true)]
    [string]$TargetService
)

$toolkitUrl = "http://localhost:8096/api/v1/toolkit/generate/entity"
$servicesDir = "services/$TargetService"

# Appeler le toolkit
$requestBody = Get-Content $RequestFile -Raw
$response = Invoke-RestMethod -Uri $toolkitUrl -Method POST -Body $requestBody `
    -ContentType "application/json"

if ($response.success) {
    Write-Host "Code genere avec succes : $($response.data.statistics.totalFiles) fichiers"

    foreach ($file in $response.data.files) {
        $targetPath = Join-Path $servicesDir $file.filePath
        $targetDir = Split-Path $targetPath -Parent

        if (!(Test-Path $targetDir)) {
            New-Item -ItemType Directory -Path $targetDir -Force | Out-Null
        }

        Set-Content -Path $targetPath -Value $file.content -Encoding UTF8
        Write-Host "  Cree : $targetPath"
    }

    Write-Host "`nFichiers generes dans $servicesDir"
    Write-Host "Prochaine etape : cd $servicesDir && mvn clean compile"
} else {
    Write-Host "Erreur : $($response.message)" -ForegroundColor Red
}
```

**Utilisation** :
```powershell
# Sauvegarder la requête JSON dans un fichier
# Puis lancer :
.\generate-entity.ps1 -RequestFile facture-request.json -TargetService comptabilite-service
```

---

### Endpoint : Valider du code

```bash
curl -X POST http://localhost:8096/api/v1/toolkit/validate \
  -H "Content-Type: application/json" \
  -d '{
    "code": "package net.isicod.erp.test;\n\npublic class Test {\n    public static void main(String[] args) {\n        System.out.println(\"hello\");\n    }\n}",
    "language": "java",
    "strictMode": true
  }'
```

### Endpoint : Générer des données de test

```bash
curl -X POST http://localhost:8096/api/v1/toolkit/test-data/generate \
  -H "Content-Type: application/json" \
  -d '{
    "entityName": "Client",
    "fields": [
      { "name": "nom", "type": "String" },
      { "name": "email", "type": "String" },
      { "name": "telephone", "type": "String" },
      { "name": "ville", "type": "String" },
      { "name": "montant", "type": "BigDecimal" },
      { "name": "actif", "type": "Boolean" }
    ],
    "count": 5,
    "format": "JSON"
  }'
```

### Endpoint : Diagnostic système

```bash
curl http://localhost:8096/api/v1/toolkit/diagnostic
```

---

## Types de champs supportés

| Type dans la requête | Type Java généré | Type SQL (Liquibase) |
|----------------------|------------------|----------------------|
| `String` | `String` | `VARCHAR` |
| `Integer` / `int` | `Integer` | `INT` |
| `Long` / `long` | `Long` | `BIGINT` |
| `Double` / `double` | `Double` | `DOUBLE` |
| `BigDecimal` | `BigDecimal` | `DECIMAL(19,4)` |
| `Boolean` / `boolean` | `Boolean` | `BOOLEAN` |
| `LocalDate` | `LocalDate` | `DATE` |
| `LocalDateTime` | `LocalDateTime` | `TIMESTAMP` |
| `UUID` | `UUID` | `UUID` / `VARCHAR(36)` |

## Configuration

Fichier `application.yml` :

```yaml
toolkit:
  code-generation:
    default-package-base: net.isicod.erp    # Préfixe de package par défaut
    enable-lombok: true                      # Utiliser Lombok (@Data, @Builder...)
    java-version: 21                         # Version Java cible
    enable-custom-templates: false           # Templates Freemarker personnalisés
```

## Docker

```bash
docker build -t erp-developer-toolkit:latest .
docker run -p 8096:8096 erp-developer-toolkit:latest
```

## Monitoring

| URL | Description |
|-----|-------------|
| http://localhost:8096/actuator/health | Health check |
| http://localhost:8096/actuator/metrics | Métriques |
| http://localhost:8096/swagger-ui.html | Documentation API interactive |

## License

Copyright ERP ISICOD. Tous droits réservés.
