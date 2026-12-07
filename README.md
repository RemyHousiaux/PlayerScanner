# ⚽ PlayerScanner

**PlayerScanner** est une application de suivi et de gestion des performances des joueurs lors de matchs de football, destinée aux coachs et aux spectateurs.

---

## 📋 Règles du Projet & Fonctionnalités

### 🧢 1. Partie Coach
* **Gestion des équipes** :
  * Un coach doit créer une équipe (ex. *Réserve Bioul*).
  * Il peut créer des équipes dans différents clubs (ex. *Réserve Bioul*, *P2 Lustin*, etc.).
  * Une fois connecté à son profil, le coach peut sélectionner ses différentes équipes.
* **Gestion des matchs & statistiques** :
  * Création de matchs (ex. *Réserve Bioul – Réserve Lustin*).
  * Attribution des rôles aux différents joueurs.
  * Saisie et attribution des statistiques aux joueurs.
  * Consultation de l'historique des matchs passés et des statistiques encodées.

---

### 👥 2. Partie Spectateur
* **Connexion & Participation** :
  * Possibilité de se connecter à un match créé par un coach via une recherche.
  * Consultation des matchs passés et des statistiques associées.

---

### 📊 3. Partie Évaluation & Système de Points
Seul le coach pourra évaluer les joueurs.

* **Barème de notation** : Note globale comprise entre **0 et 10**.
* **Mise à jour dynamique** : Les statistiques sont mises à jour à chaque itération/action du joueur.

#### ⚽ Actions des joueurs de champ :
* **But** : `+X points`
* **Passe décisive** : `+X points`
* **Erreur Décisive** : `-X points`
* **Carton jaune** : `-X points`
* **Carton rouge** : `-10 points`

#### 🧤 Actions spécifiques au gardien :
* **Arrêt** : `+X points`
* **But** : `+X points`
* **Passe décisive** : `+X points`
* **Goal concédé** : `-X points`
* **Bonne relance** : `+X points`
* **Mauvaise relance** : `-X points`
* **Carton jaune** : `-X points`
* **Carton rouge** : `-10 points`

---


## 🗄️ Schéma de la Base de Données
![Schéma DB](docs/playerscanner-schema.png)