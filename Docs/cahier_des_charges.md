# Cahier des charges

## 1. Le besoin

Dans les petits clubs de football, le coach note sur papier, ou de mémoire, ce que font ses joueurs pendant un match. Ces informations se perdent, et les joueurs comme les supporters n'y ont pas accès.

**PlayerScanner** permet au coach d'encoder les actions de ses joueurs au bord du terrain. Le site calcule aussitôt le score et la note de chaque joueur, et tout le monde peut suivre le match en direct.

## 2. Les utilisateurs

| Utilisateur | Compte | Ce qu'il peut faire |
|---|---|---|
| **Visiteur** (joueur, supporter) | non | chercher un club, consulter ses équipes et suivre ses matchs |
| **Coach** | oui | tout ce que fait le visiteur, plus créer et gérer **ses** équipes et leurs matchs |

Un visiteur n'a pas besoin de compte : rien ne doit freiner quelqu'un qui veut seulement regarder un match.

## 3. Les fonctionnalités

### Comptes
- S'inscrire comme coach, avec un nom, un email et un mot de passe.
- Se connecter avec son email, se déconnecter.

### Clubs et équipes
- Chercher un club par son nom et voir ses équipes.
- Créer un club s'il n'existe pas encore.
- Créer une équipe dans un club : son créateur en devient le coach. Un coach peut avoir des équipes dans plusieurs clubs.
- Ajouter des joueurs à son équipe.
- Supprimer son équipe, après confirmation.

### Matchs
- Créer un match, à domicile ou à l'extérieur, contre une équipe de PlayerScanner ou contre un adversaire extérieur au site.
- Relier plus tard cet adversaire extérieur à une vraie équipe, si elle rejoint PlayerScanner.
- Composer son équipe sur un terrain en 4-4-2.
- Démarrer le match, le mettre à la mi-temps, le reprendre, le terminer.
- Remplacer un joueur pendant le match.

### Actions, notes et score
- Ajouter une action à un joueur, ou la supprimer en cas d'erreur.
- Voir la note de chaque joueur et le score, calculés automatiquement.
- Suivre le match sans recharger la page : elle se met à jour toutes les 5 secondes.

## 4. Les règles de gestion

### La note d'un joueur

Chaque joueur commence à **6**. Chaque action ajoute ou retire des points. La note reste toujours entre **0 et 10**.

| Action | Points |
|---|---|
| But | +1 |
| Passe décisive | +0,5 |
| Arrêt | +0,5 |
| Bonne relance | +0,25 |
| Mauvaise relance | −0,25 |
| Goal concédé (gardien seulement) | −0,5 |
| Carton jaune | −0,5 |
| Erreur décisive | −1 |
| Carton rouge | −10 |

Exemple : deux buts et un carton jaune donnent 6 + 1 + 1 − 0,5 = **7,5**.

### Le score
- Les buts d'une équipe sont les buts marqués par ses joueurs.
- Un adversaire extérieur au site n'a pas de joueurs : ses buts sont les goals concédés par notre gardien.

### Les matchs
- Un match est partagé par les deux équipes : chaque coach ne modifie que les joueurs de **son** équipe.
- Les actions ne peuvent être ajoutées qu'une fois le match commencé.
- Deux équipes de PlayerScanner ne peuvent pas avoir deux matchs le même jour. Cela évite que les deux coachs créent chacun le même match.
- Un joueur placé avant le coup d'envoi est titulaire, sinon il est remplaçant. Un joueur sorti garde sa note et ses actions.

### La suppression d'une équipe
- Seul le coach de l'équipe peut la supprimer. Ses joueurs, leurs notes et leurs actions sont supprimés aussi.
- Ses matchs contre un adversaire extérieur sont supprimés.
- Ses matchs contre une autre équipe du site sont **gardés** : l'équipe supprimée n'y apparaît plus que par son nom. L'autre coach ne perd donc pas son match.
- Un club disparaît avec sa dernière équipe.

## 5. Les exigences techniques

| Exigence | Réponse |
|---|---|
| Site accessible en ligne | frontend sur Vercel, services sur Render |
| Au moins deux services indépendants | `Backend` et `RatingService` |
| Un service en panne ne bloque pas le site | sans le service de notes, le match s'affiche avec un tiret à la place des notes |
| Changements de schéma suivis | migrations Flyway |
| Images Docker versionnées | publiées à chaque version sur GitHub Container Registry |
| Utilisable au bord du terrain | pages adaptées au téléphone |

Les choix techniques sont justifiés dans [technical_choices.md](technical_choices.md), et la sécurité est analysée dans [security.md](security.md).

## 6. La méthode et le plan de réalisation

Le projet avance par **petites étapes livrables**. Chaque fonctionnalité a sa branche et sa Pull Request. Elle est testée automatiquement, fusionnée, puis mise en ligne avant de passer à la suivante. L'ordre suit une règle simple : ce qui est indispensable d'abord, le confort ensuite.

| Étape | Période | Contenu |
|---|---|---|
| 1 | octobre 2026 | structure du projet, base de données, premières entités |
| 2 | 17 – 18 décembre | connexion, inscription des coachs, création de clubs et d'équipes, adversaire extérieur |
| 3 | 21 – 26 décembre | domicile ou extérieur, en-tête commun, messages quand le serveur est arrêté |
| 4 | 28 – 29 décembre | actions et notes, déroulement du match, score, remplacements |
| 5 | 30 – 31 décembre | matchs en double, liaison d'un adversaire, suivi en direct, limite de connexion, suppression d'équipe |
| 6 | 1er janvier 2027 | deuxième service, images Docker, publication automatique des versions |

Le plan a changé en cours de route. Par exemple, la première règle de suppression interdisait de supprimer une équipe qui avait déjà un match. Un club n'aurait alors jamais pu quitter le site : la règle a été remplacée avant d'être codée.

## 7. Les évolutions prévues

- **Timeline du match** : afficher la minute de chaque action.
- **Statistiques d'un joueur** sur plusieurs matchs : buts, matchs joués, note moyenne.
- **But contre son camp.**
- **« Mes équipes »** : un accès direct à ses équipes après la connexion.
- **Une adresse par page**, pour partager le lien d'un match.
