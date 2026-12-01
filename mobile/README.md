# SmartBank Mobile — Application Android native (Kotlin, MVVM)

Interface mobile du projet d'intégration **SmartBank** (gestion bancaire personnelle, comptes fictifs).
Backend attendu : Spring Boot + MySQL (API REST). Données 100 % fictives.

## Lancer le projet
1. Ouvrir le dossier `SmartBankMobile` avec **Android Studio** (Koala ou plus récent, JDK 17). Laisser Gradle se synchroniser.
2. Démarrer le backend Spring Boot (port 8080 par défaut).
3. Vérifier l'URL du backend dans `app/build.gradle.kts` (`BASE_URL`) :
   - émulateur Android : `http://10.0.2.2:8080/api/` (déjà configuré)
   - vrai téléphone : `http://IP_DU_PC:8080/api/`
4. Lancer l'application (Run ▶).

## Architecture (MVVM + modules)

```
app/src/main/java/com/smartbank/app
├── SmartBankApp.kt              Application : crée le conteneur d'injection
├── di/AppContainer.kt           Crée Room, Retrofit et les Repositories (1 seule fois)
├── data/
│   ├── model/                   Entités (Room) = modèles JSON : User, Account, BankTransaction, Budget...
│   ├── local/                   Room : AppDatabase + DAO (UserDao, AccountDao, ...)
│   ├── remote/                  Retrofit : ApiService, RetrofitClient, AuthInterceptor, dto/
│   └── repository/              AuthRepository | AccountRepository | TransactionRepository
│                                | BudgetRepository | AiRepository
├── domain/FinanceCalculator.kt  Logique métier avancée (calculs, filtres, alertes)
├── util/                        Resource, safeApiCall (gestion d'erreurs), Event, Validators, Formatters
└── ui/
    ├── MainActivity.kt          Observe la session et affiche l'écran adapté
    ├── common/                  BaseViewModel, ViewModelFactory, BaseFragment, extensions
    ├── auth/                    LoginFragment, RegisterFragment, AuthViewModel
    ├── dashboard/               Tableau de bord (solde, revenus/dépenses, catégories)
    ├── accounts/                Comptes (CRUD)
    ├── transactions/            Historique + filtres dynamiques + détail
    ├── budgets/                 Budgets (CRUD) + suivi dépensé/restant
    └── alerts/                  Alertes budget + prévision IA + transactions inhabituelles
```

Flux : **Fragment → ViewModel → Repository → (Retrofit API | Room)**.
Le Fragment n'appelle que le ViewModel et observe ses `LiveData`.
Le ViewModel lance ses coroutines avec `viewModelScope`. Seuls les Repositories touchent aux données.

## Correspondance avec la grille d'évaluation (ProjetMobile.pdf)

| Critère | Où dans le code |
|---|---|
| I.1 Séparation des couches | `ui/` (View + ViewModel) / `data/repository` / `data/local` + `data/remote` |
| I.2 ViewModel | `BaseViewModel` (viewModelScope), `ViewModelFactory`, un ViewModel par écran |
| I.3 Repository | `AuthRepository` séparé des repositories métier ; cache Room synchronisé avec l'API (`refresh()`) |
| I.4 Data | `ApiService` (suspend fun + @Body/@GET/@PUT/@DELETE), Room (`AppDatabase`, DAO) |
| II.1 Authentification | `AuthRepository.login/register` + `AuthViewModel` + écrans Login/Register |
| II.2 Session | Jeton stocké dans l'entité Room `User` ; `MainActivity` observe `authViewModel.authenticatedUser` ; `AuthInterceptor` ajoute le Bearer token |
| II.3 CRUD | Comptes : GET/POST/PUT/DELETE · Budgets : GET/POST/PUT/DELETE · Transactions : GET / GET{id} / PUT (catégorie) |
| II.4 Métier avancé | `FinanceCalculator` : filtres dynamiques, totaux mensuels, répartition par catégorie, dépensé/restant/%, alertes 80 % / 100 %, un seul budget par catégorie/mois, prévision IA, anomalies |
| II.5 Erreurs | `safeApiCall` : try/catch (réseau) + `response.isSuccessful` (4xx/5xx) + messages clairs |

> Remarque : le cahier des charges interdit la saisie manuelle de transactions par l'utilisateur,
> donc l'entité Transaction est en lecture + modification de catégorie. Si votre encadrante exige un CRUD
> complet partout, il suffit d'ajouter `@POST` / `@DELETE` dans `ApiService` puis `create()` / `delete()` dans
> `TransactionRepository` (même schéma que `BudgetRepository`).

## Contrat d'API attendu (à adapter à votre backend Spring Boot)

Base URL : `.../api/` — toutes les routes sauf `/auth/*` exigent `Authorization: Bearer <token>`.
Erreurs : réponse JSON `{"message": "texte à afficher"}` (sinon un message par défaut selon le code HTTP).

| Méthode | Route | Corps / réponse |
|---|---|---|
| POST | `auth/register` | `{nom, email, password, cguAccepted}` → `{token, id, nom, email, role}` |
| POST | `auth/login` | `{email, password}` → `{token, id, nom, email, role}` (403 si compte désactivé) |
| GET | `banks` | `[{id, nom}]` |
| GET | `accounts` | `[{id, bankName, accountNumber, alias, balance, currency}]` |
| POST | `accounts` | `{bankId, username, password}` → compte |
| PUT | `accounts/{id}` | `{alias}` → compte |
| DELETE | `accounts/{id}` | 204 |
| GET | `transactions` | `[{id, accountId, date("yyyy-MM-dd"), amount(>0), type("REVENU"\|"DEPENSE"), category, description}]` |
| GET | `transactions/{id}` | transaction |
| PUT | `transactions/{id}` | `{category}` → transaction |
| GET | `budgets` | `[{id, category, amount, month("yyyy-MM")}]` |
| POST | `budgets` | `{category, amount, month}` → budget |
| PUT | `budgets/{id}` | `{category, amount, month}` → budget |
| DELETE | `budgets/{id}` | 204 |
| GET | `ai/forecast` | `{currentBalance, points:[{date, predictedBalance}], recommendation}` |
| GET | `ai/anomalies` | `[{transactionId, date, amount, category, description, reason}]` |

Catégories utilisées : Santé, Alimentation, Loisirs, Transport, Éducation, Autres (`util/Constants.kt`).
Si vos routes ou noms de champs sont différents, modifiez seulement `ApiService.kt`, `dto/Requests.kt` et `data/model/`.

## Pistes d'amélioration
- Vrais graphiques (MPAndroidChart) à la place des barres de progression.
- Notifications Android réelles pour les alertes de budget.
- Hilt à la place de `AppContainer` / `ViewModelFactory`.


## Compatibilité backend (version alignée)

Cette version mobile est alignée sur les contrôleurs et DTO Java du backend fourni :
- URL émulateur : `http://10.0.2.2:8081/api/` (port backend 8081). Sur téléphone réel, remplacer `10.0.2.2` par l'adresse IP locale du PC dans `app/build.gradle.kts`.
- Authentification : `POST /auth/register` (création seule, puis connexion) et `POST /auth/login` (JWT + objet `user`).
- Banques/comptes : `GET /banks`, `GET /accounts`, `POST /accounts/connect` (`bankId`, `login`, `password`).
- Catégories : `GET /categories`; les budgets utilisent l'identifiant réel renvoyé par cette route.
- Transactions : `GET /transactions`, `GET /transactions/{id}`, `POST /transactions/refresh`. Le backend fourni n'expose pas de modification de catégorie ni de suppression/édition de transaction.
- Budgets : `GET /budgets`, `POST /budgets` (`categoryId`, `month`, `amount`), `PUT /budgets/{id}` (`amount`), `DELETE /budgets/{id}`.
- Dashboard : les indicateurs de l'écran sont calculés localement depuis les comptes et transactions. Alertes : calcul local des seuils 80 % et 100 %.

Les fonctions de renommage/suppression de comptes, modification des transactions et fonctions IA ont été retirées de l'interface mobile, car les routes correspondantes ne figurent pas dans le backend fourni ou l'utilisateur a demandé de retirer l'IA.

Ouvrir le dossier `SmartBankMobile` dans Android Studio, synchroniser Gradle, puis lancer le backend et l'émulateur. Cette archive a été corrigée à partir des sources, mais sa compilation et son exécution doivent encore être vérifiées dans Android Studio avec votre configuration SDK.
