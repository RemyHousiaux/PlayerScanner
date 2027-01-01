# Analyse de sécurité

## 1. Ce qu'il faut protéger

| Donnée | Risque |
|---|---|
| Comptes des coachs (email, mot de passe) | vol de compte |
| Équipes, matchs et notes | modification par une autre personne que le coach |
| Accès à la base et à l'hébergement | vol ou perte de toutes les données |
| Noms des joueurs | données personnelles, parfois de mineurs |

## 2. Les protections en place

### Mots de passe
- Ils sont hachés avec **BCrypt** : même avec une copie de la base, on ne peut pas les lire directement.
- Ils doivent contenir entre 8 et 72 caractères (BCrypt ignore ce qui dépasse 72 octets).
- Le mot de passe haché n'est jamais renvoyé par l'API.

*Code : `SecurityConfig`, `RegisterRequest`.*

### Essais de mots de passe en série
- Après **5 échecs**, un email est bloqué pendant **15 minutes** (réponse `429`), même si le bon mot de passe est donné ensuite.
- Un email inconnu et un mauvais mot de passe donnent la même réponse (`401`) : un essai isolé ne révèle pas qui a un compte.

*Code : `LoginAttemptService`, `AppUserDetailsService`.*

### Droits d'accès
- Lire est public. Toute modification demande d'être connecté, sauf l'inscription.
- Être connecté ne suffit pas : le backend vérifie que l'utilisateur est bien **le coach de l'équipe concernée**, et répond `403` sinon.
- Cacher un bouton dans la page n'est qu'un confort. La vraie vérification est toujours faite dans le backend, car une requête peut être envoyée sans passer par le site.
- Le visiteur ne choisit pas son rôle à l'inscription : c'est le backend qui le décide.

*Code : `Team.isCoachedBy`, appelé par les services avant chaque modification d'une équipe ou d'un match.*

### Session et attaque CSRF
- Le navigateur reçoit un cookie de session. Il est illisible en JavaScript (`HttpOnly`), et expire après 4 heures sans activité.
- **CSRF** : un site malveillant pourrait faire envoyer une requête par le navigateur d'un coach connecté. Chaque modification doit donc contenir un jeton que seul notre site peut lire.
- **CORS** : seules les adresses du site sont autorisées à appeler l'API depuis un navigateur.

*Code : `SecurityConfig`, `CorsConfig`, `fetchWithCsrf` dans `api.ts`.*

### Données reçues
- **Injection SQL** : toutes les requêtes passent par JPA avec des paramètres. Aucune n'est construite en collant du texte.
- **XSS** : React affiche les noms comme du texte, jamais comme du HTML.
- Les données sont validées à l'entrée (champs obligatoires, longueurs, format de l'email).
- Les entités de la base ne sont jamais remplies directement par une requête : chaque route accepte seulement les champs prévus par son DTO.

### Transport
- Le site et les deux services sont servis en **HTTPS**.
- Spring Security ajoute aux réponses de l'API des en-têtes de protection : `Strict-Transport-Security`, `X-Content-Type-Options` et `X-Frame-Options`.

### Secrets
- Aucun mot de passe de production n'est dans le code ni dans l'historique Git. Ils sont dans les variables d'environnement de Render et dans les secrets de GitHub.
- Le mot de passe `postgres` visible dans `docker-compose.yml` ne sert qu'à la base locale de développement.
- Dans la publication automatique (`release.yml`), chaque job ne reçoit que les droits dont il a besoin.

## 3. Le service de notes

`RatingService` est accessible publiquement et n'a pas d'authentification. C'est un choix : il n'enregistre rien, n'a pas accès à la base, et ne reçoit que des numéros de joueurs et des points, **sans aucun nom**. Une personne qui l'appellerait ne pourrait ni lire ni modifier une donnée.

Le risque restant est qu'on le surcharge. Les matchs s'afficheraient alors sans les notes, mais le reste du site fonctionnerait.

## 4. Les limites connues

| Limite | Conséquence | Amélioration possible |
|---|---|---|
| L'inscription indique qu'un email est déjà utilisé | on peut tester si une personne a un compte | répondre toujours pareil et confirmer par email |
| L'email n'est pas vérifié, et il n'y a pas de « mot de passe oublié » | on peut s'inscrire avec l'email d'un autre ; un mot de passe perdu l'est définitivement | envoi d'emails |
| Seul un email existant finit par être bloqué (`429`) | en essayant 6 fois, on peut deviner qu'un compte existe | bloquer aussi les emails inconnus |
| Le blocage se fait par email | quelqu'un peut bloquer volontairement un coach pendant 15 minutes | limiter aussi par adresse IP |
| Les échecs et les sessions sont gardés en mémoire | un redémarrage déconnecte tout le monde et remet les compteurs à zéro | les enregistrer en base ou dans Redis |
| Les noms des joueurs sont publics | problème possible pour des mineurs (RGPD) | demander leur accord, ou n'afficher que le prénom et l'initiale |
| Tout coach peut créer une équipe dans n'importe quel club | quelqu'un peut se faire passer pour un club | faire valider l'équipe par un responsable du club |
| Pas de limite sur le nombre d'inscriptions ni de requêtes | création de comptes en masse, surcharge | limitation du nombre de requêtes |
| Spring Boot 3.2 n'est plus une version récente | des failles découvertes plus tard pourraient ne pas y être corrigées | mettre à jour, et activer Dependabot sur GitHub |
| Les conteneurs tournent avec l'utilisateur `root` | une faille aurait plus d'effet dans le conteneur | ajouter un utilisateur limité dans les `Dockerfile` |

## 5. Les vérifications faites

- Les tests unitaires vérifient qu'un coach ne peut pas modifier l'équipe d'un autre, et que le blocage de connexion fonctionne.
- La suppression d'équipe et la limite de connexion ont aussi été essayées par de vraies requêtes HTTP sur une base de test, avec un autre compte et sans compte.
- L'historique Git a été contrôlé avant de rendre le dépôt public.
