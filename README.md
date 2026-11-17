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
- [Sprint 1 – Fonctionnalités réalisées](#sprint-1--fonctionnalités-réalisées)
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

| Composant                 | Technologies        |
| ------------------------- | ------------------- |
| Frontend Web              | Angular, TypeScript |
| Application mobile        | Kotlin              |
| Backend                   | Java, Spring Boot   |
| Base de données           | MySQL               |
| Intelligence artificielle | Python              |
| Visualisation des données | Power BI            |
| Conception UI/UX          | Figma               |
| Modélisation UML          | PlantUML, Draw.io   |
| Tests API                 | Postman             |
| Gestion de versions       | Git, GitHub         |

## Architecture du projet

Le projet est organisé en deux dossiers principaux :

```text
SmartBank/
│
├── web/                 # Application Frontend Angular
│
├── backend/             # Application Backend Spring Boot
│
├── README.md            # Documentation du projet
│
└── .gitignore           # Fichiers exclus de Git
```

L'application mobile Android et le module d'intelligence artificielle font partie du périmètre global du projet et seront intégrés selon le planning de développement.

## Fonctionnalités principales

### 1. Gestion des utilisateurs

- Inscription et authentification.
- Connexion et déconnexion.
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
- Génération d'alertes.
- Prévision du solde à l'aide de l'intelligence artificielle.
- Détection des transactions inhabituelles.

### 4. Administration

- Authentification sécurisée de l'administrateur.
- Consultation et recherche des utilisateurs.
- Activation et désactivation des comptes utilisateurs.

## Méthodologie de développement

Le projet est réalisé selon la méthodologie Agile Scrum et organisé en quatre sprints de deux semaines.

| Sprint   | Objectif principal                                                   |
| -------- | -------------------------------------------------------------------- |
| Sprint 1 | Authentification, gestion des utilisateurs, comptes et transactions  |
| Sprint 2 | Tableaux de bord, statistiques, budgets et alertes                   |
| Sprint 3 | Développement de l'application mobile Android et intégration Backend |
| Sprint 4 | Intégration de l'IA, tests et finalisation du projet                 |

## Sprint 1 – Fonctionnalités réalisées

Le premier sprint est consacré à la mise en place de l'authentification, de la gestion des accès, des comptes et des transactions.

Les User Stories traitées sont :

| Référence | Description                                          |
| --------- | ---------------------------------------------------- |
| US01      | Inscription d'un utilisateur                         |
| US02      | Connexion d'un utilisateur                           |
| US03      | Déconnexion d'un utilisateur                         |
| US04      | Connexion à un compte bancaire fictif                |
| US05      | Consultation des transactions                        |
| US07      | Consultation des détails d'une transaction           |
| US08      | Actualisation des données du compte                  |
| US09      | Catégorisation automatique des transactions          |
| US10      | Filtrage des transactions                            |
| US28      | Authentification sécurisée de l'administrateur       |
| US30      | Consultation et recherche des utilisateurs           |
| US31      | Activation et désactivation des comptes utilisateurs |

## Installation et exécution

### Prérequis

Avant de lancer le projet, les outils suivants doivent être installés :

- Node.js et npm.
- Angular CLI.
- Java JDK.
- Maven.
- MySQL.
- Git.

### 1. Cloner le dépôt GitHub

```bash
git clone URL_DU_DEPOT_GITHUB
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

Lancer ensuite l'application Spring Boot.

**Remarque :** Les paramètres de connexion à la base de données et les commandes exactes de lancement dépendent de la configuration actuelle du projet.

## Équipe de développement

Projet réalisé par :

- **Yassmine RIABI**
- **Ameni OUESLETI**

**Année universitaire : 2026–2027**

Projet d'intégration académique.
