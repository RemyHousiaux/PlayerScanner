# ⚽ PlayerScanner

**PlayerScanner** permet à un coach de football d'encoder les actions de ses joueurs au bord du terrain. Le score et la note de chaque joueur sont calculés automatiquement, et tout le monde peut suivre le match en direct.

**🔗 Le site : https://player-scanner.vercel.app**

> Le site utilise un hébergement gratuit qui s'endort sans visite : le premier chargement peut prendre environ une minute.

*Projet réalisé pour le cours « Projet d'intégration de développement » (2026-2027).*

---

## Fonctionnalités

**Sans compte**
- chercher un club, voir ses équipes et leurs matchs
- suivre un match en direct : composition, score et notes

**Avec un compte coach**
- créer des clubs, des équipes et des joueurs
- créer un match, même contre un adversaire qui n'utilise pas le site
- composer son équipe et faire des remplacements
- encoder les actions, qui font évoluer la note de chaque joueur entre 0 et 10

## Documentation

| Document | Contenu |
|---|---|
| [Cahier des charges](Docs/cahier_des_charges.md) | besoins, règles, plan de réalisation, évolutions |
| [Choix techniques](Docs/technical_choices.md) | architecture, schéma de la base, justifications |
| [Analyse de sécurité](Docs/security.md) | protections en place et limites connues |
| [Changelog](CHANGELOG.md) | nouveautés de chaque version |

## Architecture

| Dossier | Rôle | Technologie |
|---|---|---|
| `Frontend` | interface | React, TypeScript, Vite |
| `Backend` | comptes, clubs, équipes, matchs | Java 21, Spring Boot |
| `RatingService` | calcul des notes | Java 21, Spring Boot |

Le backend appelle le service de notes en HTTP. Si ce service est en panne, le site continue de fonctionner, sans les notes.

## Lancer le projet en local

**Il faut** : Java 21, Maven, Node.js 22 ou plus récent, et Docker.

Chaque commande se lance depuis la racine du projet, dans son propre terminal.

```bash
# 1. La base de données (port 5432)
docker compose up -d

# 2. Le service de notes (port 8081)
cd RatingService
mvn spring-boot:run

# 3. Le backend (port 8080)
cd Backend
mvn spring-boot:run

# 4. Le site (port 5173)
cd Frontend
npm install
npm run dev
```

Ouvre ensuite http://localhost:5173 et crée un compte coach. Les tables et quelques données d'exemple sont créées au premier démarrage : cherche par exemple le club « RFC Bioul ».

### Configuration

Aucune variable n'est nécessaire en local. En ligne, elles remplacent les valeurs par défaut :

| Variable | Service | Rôle |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Backend | accès à la base |
| `RATING_SERVICE_URL` | Backend | adresse du service de notes |
| `CORS_ALLOWED_ORIGINS` | Backend | sites autorisés à appeler l'API |
| `SHOW_SQL` | Backend | affiche les requêtes SQL dans les logs |
| `PORT` | les deux services | port d'écoute |

## Tests

```bash
cd Backend
mvn test

cd RatingService
mvn test
```

Ils sont aussi lancés par GitHub Actions à chaque Pull Request.

## Images Docker

Elles sont publiées à chaque version :

- `ghcr.io/remyhousiaux/playerscanner-backend`
- `ghcr.io/remyhousiaux/playerscanner-rating-service`

## Licence

[MIT](LICENSE)
