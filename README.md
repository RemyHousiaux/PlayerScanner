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
  * Attribution de notes aux joueurs pour assister le coach dans son évaluation.
  * Consultation des matchs passés et des statistiques associées.
* **Gamification / Incentive** :
  * Mise en place d'un système de récompense pour encourager et valoriser les bonnes évaluations faites par le public.

---

### 📊 3. Partie Évaluation & Système de Points
Les évaluations du coach et celles des spectateurs restent **séparées**. Les notes du public sont cumulées par joueur afin de calculer une moyenne.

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
* **Goal concédé** : `-X points`
* **Bonne relance** : `+X points`
* **Mauvaise relance** : `-X points`

---

## 💡 Problématiques & Solutions Techniques

### ❓ Questions & Défis identifiés
1. **Accès Spectateurs** : Doivent-ils obligatoirement créer un compte/se connecter ?
2. **Accessibilité au stade** : Comment empêcher une personne à distance d'évaluer le match ?
  * *Idée* : Proposer un **QR Code à scanner sur place** pour rejoindre la session du match.
3. **Consensus & Anti-Spam (Ex: 10 spectateurs notent la même perte de balle)** : Comment éviter le surdoublonnage des statistiques pour une même action ?

### 🛠️ Solution retenue pour la validation des statistiques spectateurs
Pour valider les différentes statistiques de manière fiable, le système attend la fin du match ou analyse le flux chronologique afin de **reconstruire la ligne du temps (timeline)**.

* **Fenêtre temporelle & Seuil minimal** :
  * Pour qu'une action soit validée (ex. un but du joueur n°10), elle doit être signalée par un **nombre minimal d'utilisateurs** (ex. *minimum 5 personnes*).
  * Si un signalement identique survient dans un intervalle de **moins d'une minute**, il est considéré comme faisant partie de la **même action** (les points ne sont attribués qu'une seule fois).
  * Si un second signalement a lieu après un temps supérieur à **1 minute**, il est validé comme une **action distincte** (ex. un 2ème but marqué par le même joueur).

---

## 🗄️ Schéma de la Base de Données
![Schéma DB](docs/playerscanner-schema.png)