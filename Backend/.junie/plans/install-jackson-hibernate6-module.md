---
sessionId: session-261023-200551-1v5f
---

# Requirements

### Overview & Goals
Mettre en place et intégrer la dépendance `jackson-datatype-hibernate6` dans le projet Spring Boot 3 afin de résoudre automatiquement les problèmes de sérialisation JSON liés aux proxies Hibernate (ByteBuddy) sans lever l'exception `InvalidDefinitionException`.

### Scope
- **In Scope :**
  - Conventions de déclaration de la dépendance Maven dans `pom.xml` avec gestion de version par Spring Boot Starter Parent.
  - Conventions de structure de packages Spring Boot pour les classes de configuration (`org.example.config`).
  - Déclaration du `@Bean Hibernate6Module` et son enregistrement automatique dans l'`ObjectMapper` de Spring Boot.
- **Out of Scope :**
  - Refactorisation complète de l'API vers des DTOs (Option 1).
  - Modification des annotations sur les entités JPA existantes (`@JsonIgnoreProperties`).

### Conventions & Best Practices
1. **Gestion de version Maven (Spring Boot BOM) :** 
   - Dans un projet Spring Boot héritant de `spring-boot-starter-parent`, les versions des modules Jackson sont gérées automatiquement dans le Dependency Management du parent.
   - **Convention :** Ne pas spécifier de balise `<version>` pour les dépendances gérées par Spring Boot.
2. **Organisation du code source (Packages) :**
   - Les configurations Spring doivent résider dans un sous-package dédié au même niveau ou sous le package principal contenant `@SpringBootApplication` (`org.example.config`).
3. **Configuration Jackson :**
   - Spring Boot configure automatiquement un `ObjectMapper` partagé. Il suffit d'exposer un `@Bean` de type `com.fasterxml.jackson.databind.Module` (ici `Hibernate6Module`) pour que Spring Boot le détecte et l'enregistre automatiquement sans avoir à recréer l'`ObjectMapper`.

### Acceptance Criteria
- La dépendance `jackson-datatype-hibernate6` est résolue sans conflit de version.
- La classe `JacksonConfig` enregistre `Hibernate6Module`.
- L'appel aux endpoints retournant des entités (`/api/matches`, etc.) retourne un JSON valide avec les proxies non chargés sérialisés en `null` ou ignorés, sans planter avec `ByteBuddyInterceptor`.

# Technical Design

### Current Implementation
- Le projet utilise Java 21, Spring Boot 3.2.5 et Hibernate 6 (`spring-boot-starter-data-jpa`).
- Le fichier `pom.xml` hérite de `spring-boot-starter-parent` version `3.2.5`.
- `Main.java` est situé dans `org.example` et démarre le contexte Spring Boot.
- Les contrôleurs (`MatchController`) retournent directement des entités (`Match`) contenant des relations `@ManyToOne(fetch = FetchType.LAZY)`.

### Key Decisions
- **Gestion de version déléguée au parent :** Omission de `<version>` dans `pom.xml` pour éviter les incohérences de versions avec Jackson 2.15.x géré par Spring Boot 3.2.5.
- **Enregistrement via Bean Spring :** Définition d'un `@Bean Hibernate6Module` dans `JacksonConfig` plutôt que de manipuler manuellement `ObjectMapper` ou `MappingJackson2HttpMessageConverter`.
- **Désactivation du Lazy-Loading Forcé :** `FORCE_LAZY_LOADING` est maintenu à `false` par défaut pour éviter le problème N+1 et le chargement intempestif de toute la base de données lors de la sérialisation JSON.

### File Structure
- `pom.xml` *(modifié si besoin)* : déclaration standard de la dépendance.
- `src/main/java/org/example/config/JacksonConfig.java` *(nouveau fichier)* : classe de configuration Spring.

### Data Models / Contracts

#### `JacksonConfig.java`
```java
package org.example.config;

import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @Bean
    public Hibernate6Module hibernate6Module() {
        Hibernate6Module module = new Hibernate6Module();
        // Empêche le chargement forcé des relations lazy non initialisées lors de la sérialisation
        module.configure(Hibernate6Module.Feature.FORCE_LAZY_LOADING, false);
        return module;
    }
}
```

#### Architecture Flow
```mermaid
graph LR
    Client[HTTP Client] --> Controller[MatchController]
    Controller --> Entity[Entity / Hibernate Proxy]
    Entity --> Jackson[ObjectMapper + Hibernate6Module]
    Jackson --> JSONResponse[JSON Response sans ByteBuddy error]
```

# Delivery Steps

###   Step 1: Déclaration et résolution Maven de jackson-datatype-hibernate6
La dépendance `jackson-datatype-hibernate6` est correctement déclarée dans `pom.xml` et résolue par Maven.

- Vérifier et aligner la déclaration du bloc `<dependency>` pour `com.fasterxml.jackson.datatype:jackson-datatype-hibernate6` dans `pom.xml`.
- Omettre la balise explicite `<version>` afin de respecter la convention Spring Boot (`spring-boot-starter-parent` 3.2.5 gère la version compatible via le BOM de dépendances Jackson 2.15.x).
- Recharger le projet Maven dans l'IDE ou exécuter `mvn compile` pour télécharger et indexer l'artefact.

###   Step 2: Création de la classe de configuration Spring JacksonConfig
Le module Hibernate6Module est configuré comme Spring Bean dans un package de configuration dédié et Jackson sérialise les entités sans erreur de proxy.

- Créer le package conventionnel `org.example.config` et la classe annotée `@Configuration` `JacksonConfig.java`.
- Déclarer la méthode `@Bean` retournant une instance de `Hibernate6Module` configurée avec `Feature.FORCE_LAZY_LOADING` à `false` (évite le chargement involontaire en cascade de relations non initialisées).
- Vérifier le fonctionnement en démarrant l'application et en testant les endpoints `MatchController` (`POST /api/matches`, `GET /api/matches`) pour s'assurer de l'absence d'exception `InvalidDefinitionException`.