# Choix techniques

## Vue d'ensemble

```mermaid
flowchart LR
    V[Navigateur] --> F[Frontend React<br/>Vercel]
    F -- "/api" --> B[Backend Spring Boot<br/>Render]
    B -- "POST /api/ratings" --> R[RatingService Spring Boot<br/>Render]
    B --> D[(PostgreSQL)]
```

| Partie | Technologie | Hébergement |
|---|---|---|
| Interface | React 19, TypeScript, Vite | Vercel |
| Service principal | Java 21, Spring Boot 3 | Render |
| Service de notes | Java 21, Spring Boot 3 | Render |
| Base de données | PostgreSQL, Flyway | Neon |

## Spring Boot

- Java est le langage que je maîtrise le mieux, et Spring Boot est très utilisé en entreprise.
- Il fournit ce dont le projet a besoin : routes REST, accès à la base (Spring Data JPA), sécurité (Spring Security) et validation des données reçues.
- Le code est rangé en couches : les `Controller` reçoivent les requêtes, les `Service` appliquent les règles, les `Repository` parlent à la base. Les règles peuvent ainsi être testées sans serveur ni base.
- L'API ne renvoie jamais directement les entités de la base, mais des **DTO**. On choisit donc exactement ce qui sort : le mot de passe haché, par exemple, ne quitte jamais le backend.

## Deux services

Le calcul des notes est séparé du reste, dans `RatingService`.

**Pourquoi ce morceau ?** Il a une seule responsabilité, n'a besoin d'aucune donnée enregistrée, et sa règle peut évoluer sans toucher aux matchs ni aux équipes.

**Comment communiquent-ils ?** En HTTP, avec du JSON. Le backend envoie les points de tous les joueurs d'un match et reçoit leurs notes :

```
POST /api/ratings
envoyé : { "5": [1, 1, -0.5], "6": [] }
reçu   : { "5": 7.5, "6": 6 }
```

- Il y a **un seul appel par match**, et non un par joueur, pour rester rapide.
- L'appel a une limite de temps (1 seconde pour se connecter, 2 pour répondre). Si le service est en panne, le match s'affiche quand même, sans les notes.

**L'inconvénient** : deux services demandent plus de configuration qu'un seul, et un appel réseau est plus lent qu'un appel de méthode. Pour une application de cette taille, un seul service aurait suffi. Le découpage montre comment séparer une responsabilité et gérer la panne d'un service.

## PostgreSQL

- Les données sont très liées entre elles : un club a des équipes, une équipe a des joueurs, un match a deux équipes. Une base **relationnelle** convient mieux qu'une base de documents.
- Les clés étrangères garantissent l'**intégrité** : impossible, par exemple, d'enregistrer une action pour un joueur qui n'existe pas.
- PostgreSQL est libre, gratuit, et bien pris en charge par Spring, Flyway et les hébergeurs.

### Peut-on changer de base de données ?

- **Changer de serveur PostgreSQL** : oui, sans toucher au code. L'adresse et les identifiants viennent des variables `DB_URL`, `DB_USERNAME` et `DB_PASSWORD`. C'est ce qui permet d'utiliser une base locale en développement et une autre en ligne.
- **Passer à un autre système** (MySQL, par exemple) : le code Java ne changerait presque pas, car il passe par JPA et ne contient aucune requête SQL native. Il faudrait remplacer le pilote et adapter les scripts de migration, qui sont écrits pour PostgreSQL.

## Flyway

La structure de la base est décrite par des fichiers numérotés (`V1__…`, `V2__…`), exécutés dans l'ordre au démarrage. Un fichier déjà exécuté n'est plus jamais modifié : tout changement passe par un nouveau fichier. La base locale et celle en ligne ont donc toujours la même structure.

Hibernate est réglé sur `validate` : il vérifie que les entités correspondent à la base, mais ne la modifie jamais.

### Le schéma

```mermaid
erDiagram
    clubs |o--o{ teams : possede
    users |o--o{ teams : entraine
    teams |o--o{ players : compose
    teams ||--o{ matches : "domicile / exterieur"
    matches ||--o{ match_players : composition
    players ||--o{ match_players : participe
    matches ||--o{ player_stats : actions
    players ||--o{ player_stats : realise
    users |o--o{ player_stats : encode

    users {
        bigint id PK
        varchar username
        varchar email UK
        varchar password_hash
        varchar role
    }
    clubs {
        bigint id PK
        varchar name
    }
    teams {
        bigint id PK
        varchar name
        bigint club_id FK "vide = adversaire exterieur"
        bigint coach_id FK
    }
    players {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar preferred_position
        bigint team_id FK
    }
    matches {
        bigint id PK
        bigint home_team_id FK
        bigint away_team_id FK
        timestamp match_date
        varchar status
    }
    match_players {
        bigint id PK
        bigint match_id FK
        bigint player_id FK
        varchar role_in_match
        int lineup_slot "1 a 11, vide = pas sur le terrain"
    }
    player_stats {
        bigint id PK
        bigint match_id FK
        bigint player_id FK
        bigint submitted_by_user_id FK
        varchar action_type
        numeric points_impact
    }
```

La base contient aussi une table `ratings`, prévue au départ pour enregistrer les notes. Elle n'est plus utilisée : la note est **calculée à chaque lecture** à partir des actions. Elle ne peut donc jamais être en désaccord avec elles.

## React et TypeScript

- La page d'un match est faite de morceaux qui reviennent souvent (terrain, joueur, fenêtre de choix) : les **composants** React conviennent bien.
- Quand une action est ajoutée, React met à jour la note et le score sans recharger la page.
- TypeScript signale les erreurs avant l'exécution. Quand la note est devenue facultative (service en panne), il a montré tous les endroits à corriger.
- Vite démarre vite et demande peu de configuration.

### Suivi en direct : interroger plutôt que WebSocket

La page redemande le match toutes les 5 secondes, et seulement si l'onglet est visible. Un WebSocket serait instantané, mais bien plus complexe. Pour un match de football, quelques secondes de retard ne gênent pas.

## Docker et hébergement

- Chaque service a son `Dockerfile`, en deux étapes : Maven construit l'application, puis l'image finale ne contient que Java et le `.jar`. Elle est plus légère et n'embarque pas le code source.
- **Render** exécute les images Docker, et **Vercel** est spécialisé dans les sites React. Les deux ont une offre gratuite.
- Vercel transmet les appels `/api` au backend. Pour le navigateur, tout vient de la même adresse, ce qui simplifie les cookies.

**La limite** : en gratuit, Render endort un service après 15 minutes sans visite. Le premier affichage peut alors prendre environ une minute.

## CI/CD

| Moment | Ce qui se passe |
|---|---|
| Pull Request | tests des deux services, types, lint et build du frontend |
| Fusion dans `main` | **release-please** prépare une PR de version, d'après les messages de commit |
| Fusion de la PR de version | les deux images sont publiées avec leur numéro de version, puis Render est prévenu |

Les versions suivent la règle `majeure.mineure.correction`. Un commit `feat:` augmente la version mineure, un commit `fix:` la correction. Le [CHANGELOG](../CHANGELOG.md) est rempli automatiquement.
