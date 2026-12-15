# SmartBank – Application de gestion des finances personnelles

**SmartBank** est une application de gestion des finances personnelles, accessible à travers une plateforme Web et une application mobile.

Elle permet aux utilisateurs de gérer leurs comptes bancaires fictifs, de consulter leurs transactions et de suivre leurs dépenses. Le projet intègre également des fonctionnalités d'analyse financière et d'intelligence artificielle.

> **Remarque :** SmartBank est un projet académique utilisant exclusivement des données bancaires fictives. Il ne se connecte pas aux banques réelles et ne réalise aucune transaction financière réelle.

---

## Table des matières

- [Présentation du projet](#présentation-du-projet)
- [Objectifs](#objectifs)
- [Technologies utilisées](#technologies-utilisées)
- [Architecture du projet](#architecture-du-projet)
- [Fonctionnalités principales](#fonctionnalités-principales)
- [Méthodologie de développement](#méthodologie-de-développement)
- [Sprint 1 – Authentification et gestion financière](#sprint-1--authentification-et-gestion-financière)
- [Sprint 2 – Tableau de bord et gestion des budgets](#sprint-2--tableau-de-bord-et-gestion-des-budgets)
- [Installation et exécution](#installation-et-exécution)
- [Équipe de développement](#équipe-de-développement)

## Présentation du projet

SmartBank a pour objectif de proposer une solution centralisée permettant aux utilisateurs de suivre et de gérer leurs finances personnelles.

L'application offre une interface intuitive pour consulter les comptes, organiser les transactions, analyser les dépenses et suivre les budgets.

Le projet repose sur une architecture composée de plusieurs modules :

- Une application Web.
- Une application mobile Android.
- Un Backend fournissant des services REST.
- Une base de données relationnelle.
- Un module d'intelligence artificielle pour l'analyse financière.

## Objectifs

Les principaux objectifs de SmartBank sont :

- Faciliter la gestion des finances personnelles.
- Permettre la consultation et l'organisation des transactions.
- Assurer une authentification sécurisée des utilisateurs.
- Proposer des statistiques et un suivi des dépenses.
- Permettre la gestion des budgets et des alertes.
- Explorer l'utilisation de l'intelligence artificielle dans l'analyse financière.

## Technologies utilisées

| Composant | Technologies |
|---|---|
| Frontend Web | Angular, TypeScript |
| Application mobile | Kotlin |
| Backend | Java, Spring Boot |
| Base de données | MySQL |
| Intelligence artificielle | Python |
| Visualisation des données | Power BI |
| Conception UI/UX | Figma |
| Modélisation UML | PlantUML, Draw.io |
| Tests API | Postman |
| Gestion de versions | Git, GitHub |

## Architecture du projet

```text
SmartBank/
├── web/        # Frontend Angular (espace client et espace administrateur)
├── backend/    # API REST Spring Boot + MySQL
├── mobile/     # Application Android (Kotlin)
├── ai/         # Module IA Python : détection des transactions inhabituelles (FastAPI + scikit-learn)
├── postman/    # Collections de tests des API
├── powerbi/    # Vues SQL pour les tableaux de bord Power BI
└── docs/       # Diagrammes UML (draw.io), rapport et présentation
```

Le backend appelle le module IA Python sur `http://127.0.0.1:8000`. Si ce service est arrêté,
l'application continue de fonctionner : les dernières alertes connues restent affichées.

## Fonctionnalités principales

### 1. Gestion des utilisateurs

- Inscription et authentification.
- Connexion et déconnexion.
- Vérification de l'adresse e-mail.
- Réinitialisation du mot de passe.
- Gestion des rôles et des autorisations.
- Sécurisation des accès.

### 2. Gestion financière

- Gestion des comptes bancaires fictifs.
- Consultation des transactions.
- Consultation des détails d'une transaction.
- Actualisation des données des comptes.
- Catégorisation automatique des transactions.
- Filtrage des transactions.

### 3. Analyse financière

- Consultation de tableaux de bord.
- Visualisation des statistiques financières.
- Gestion des budgets.
- Suivi des dépenses par catégorie.
- Génération d'alertes budgétaires.
- Prévision du solde à l'aide de l'intelligence artificielle.
- Détection des transactions inhabituelles.

### 4. Administration

- Authentification sécurisée de l'administrateur.
- Consultation et recherche des utilisateurs.
- Activation et désactivation des comptes utilisateurs.
- Consultation des statistiques globales.
- Consultation des statistiques des transactions.
- Gestion du profil administrateur.

## Méthodologie de développement

Le projet est réalisé selon la méthodologie Agile Scrum et organisé en quatre sprints de deux semaines.

| Sprint | Objectif principal |
|---|---|
| Sprint 1 | Authentification, gestion des utilisateurs, comptes et transactions |
| Sprint 2 | Tableaux de bord, statistiques, budgets et alertes |
| Sprint 3 | Développement de l'application mobile Android et intégration Backend |
| Sprint 4 | Intégration de l'IA, tests et finalisation du projet |

## Sprint 1 – Authentification et gestion financière

Le premier sprint est consacré à la mise en place de l'authentification, de la gestion des accès, des comptes et des transactions.

### User Stories

| Référence | Description |
|---|---|
| US01 | Inscription d'un utilisateur |
| US02 | Connexion d'un utilisateur |
| US03 | Déconnexion d'un utilisateur |
| US04 | Connexion à un compte bancaire fictif |
| US05 | Consultation des transactions |
| US07 | Consultation des détails d'une transaction |
| US08 | Actualisation des données du compte |
| US09 | Catégorisation automatique des transactions |
| US10 | Filtrage des transactions |
| US28 | Authentification sécurisée de l'administrateur |
| US30 | Consultation et recherche des utilisateurs |
| US31 | Activation et désactivation des comptes utilisateurs |

## Sprint 2 – Tableau de bord et gestion des budgets

Le deuxième sprint est consacré à l'analyse financière, à la visualisation des données et à la gestion des budgets.

### 1. Tableau de bord financier

| Référence | Description |
|---|---|
| US11 | Consultation du solde total des comptes |
| US12 | Consultation des revenus et dépenses mensuels |
| US13 | Visualisation des dépenses par catégorie |

### 2. Gestion des budgets

| Référence | Description |
|---|---|
| US14 | Définition d'un budget mensuel par catégorie |
| US15 | Suivi du montant dépensé et du montant restant |
| US16 | Génération d'alertes lorsque 80 % et 100 % du budget sont atteints |

### 3. Administration

| Référence | Description |
|---|---|
| US29 | Consultation du tableau de bord administrateur |
| US32 | Consultation des statistiques des transactions |
| US34 | Consultation et modification du profil administrateur et du mot de passe |

### Objectif du Sprint 2

Ce sprint vise à fournir aux utilisateurs une meilleure visibilité sur leur situation financière et à les aider à contrôler leurs dépenses grâce aux budgets et aux alertes.

Les fonctionnalités sont soumises aux tests et à la validation de leurs critères d'acceptation.

## Sprint 4 – Intelligence artificielle et intégration finale

| User Story | Réalisation |
|---|---|
| US23 – Prévision du solde | `GET /api/forecast` : moyenne des flux nets mensuels (jusqu'à 6 mois), évaluée par backtesting avec MAE et RMSE. |
| US24 – Prévision sur le Web | Page « Prévisions et IA » : courbe et valeurs, mention « estimation indicative ». |
| US25 – Détection des transactions inhabituelles | Module Python : Isolation Forest (scikit-learn) + écart robuste par catégorie. Précision 88,1 %, rappel 99,6 % sur 31 635 transactions fictives (`python evaluate.py`). |
| US26 – Transactions suspectes sur le Web | Liste « À vérifier » avec la raison de chaque alerte, sans affirmation de fraude. |
| US27 – IA sur mobile | Écran « Alertes & IA » : prévision, transactions à vérifier, analyse des dépenses. |
| US33 – Suivi admin des alertes IA | Nombre et liste des transactions signalées, page « Transactions » filtrable par date, utilisateur et type. |
| CDC §6 – Habitudes et recommandations | `GET /api/ai/insights` : moyenne par catégorie, part, évolution, taux d'épargne et recommandations. |

Documentation de l'API : `http://localhost:8081/swagger-ui.html` (bouton « Authorize » avec le jeton JWT).

## Installation et exécution

### Prérequis

Avant de lancer le projet, les outils suivants doivent être installés :

- Node.js et npm.
- Angular CLI.
- Java JDK.
- Maven.
- MySQL.
- Python 3.11 ou plus récent (module IA).
- Android Studio (application mobile).
- Git.

### 1. Cloner le dépôt GitHub

```bash
git clone https://github.com/riabi-yassmine/SmartBank.git
cd SmartBank
```

### 2. Lancer le Frontend Web

Accéder au dossier Frontend :

```bash
cd web
```

Installer les dépendances :

```bash
npm install
```

Lancer l'application :

```bash
ng serve
```

L'application sera accessible à l'adresse :

`http://localhost:4200`

### 3. Lancer le Backend

Ouvrir le dossier `backend` dans un environnement de développement compatible avec Spring Boot.

Configurer la connexion à la base de données MySQL dans le fichier de configuration approprié.

Configurer les paramètres sensibles dans un fichier local non versionné.

Depuis le dossier `backend`, lancer :

```bash
.\mvnw.cmd spring-boot:run
```

**Remarque :** Les paramètres de connexion à la base de données et les secrets doivent être configurés localement avant le lancement.
Chaque membre ajoute son mot de passe MySQL dans `backend/secrets.properties` (non versionné) :

```properties
spring.datasource.password=votre_mot_de_passe
```

Pour charger les données de démonstration (12 mois d'historique, dates relatives à aujourd'hui),
lancer le backend avec le profil `dev` sur une base vide :

```bash
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

### 4. Lancer le module IA Python

```bash
cd ai
python -m venv .venv
.venv\Scripts\pip install -r requirements.txt
.venv\Scripts\uvicorn app:app --host 127.0.0.1 --port 8000
```

- Évaluer le détecteur (précision et rappel) : `.venv\Scripts\python evaluate.py`
- Lancer les tests : `.venv\Scripts\python -m pytest`

Lancer le module IA avant le backend pour que les données existantes soient analysées au démarrage.
Sinon, l'analyse se fait à la prochaine actualisation, ou avec le bouton « Relancer l'analyse IA » de l'espace administrateur.

### 5. Lancer l'application mobile

Ouvrir le dossier `mobile` dans Android Studio, puis lancer l'application.
L'adresse du backend est définie par `BASE_URL` dans `mobile/app/build.gradle.kts`
(`http://10.0.2.2:8081/api/` sur un émulateur, l'adresse IP du PC sur un téléphone du même réseau).

### 6. Tests et outils

- Tests du backend : `.\mvnw.cmd test` (les tests unitaires des services n'ont pas besoin de MySQL).
- Postman : importer `postman/SmartBank_Sprint4.postman_collection.json`, puis lancer la collection.
- Power BI : voir `powerbi/README.md`.

## Équipe de développement

- **Yassmine RIABI**
- **Ameni OUESLETI**

Projet académique – SmartBank