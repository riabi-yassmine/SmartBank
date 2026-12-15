# SmartBank – Guide de démonstration (soutenance)

Toutes les données sont **fictives**. Elles sont créées automatiquement au premier
démarrage du backend (profil `dev`) sur une base **vide**. Les dates sont relatives
au jour du lancement : la démo est toujours « à jour ».

---

## 1. Repartir d'une base propre (à faire avant la soutenance)

1. Arrêter le backend s'il tourne (Ctrl+C dans son terminal).
2. Vider la base (efface **toutes** les données locales) :
   DROP DATABASE IF EXISTS smartbank;
   CREATE DATABASE smartbank;
3. Terminal 1 – service IA (doit tourner **avant** le backend) :
   ```powershell
   cd ai
   .venv\Scripts\uvicorn app:app --port 8000
   ```
4. Terminal 2 – backend :
   ```powershell
   cd backend
   .\mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
   ```
   Attendre ~15 s après « Started BackendApplication » : les données et les budgets
   sont créés, puis l'IA analyse les transactions.
5. Terminal 3 – Web : `cd web` puis `npx ng serve` → http://localhost:4200
6. Mobile : lancer l'application depuis Android Studio.
7. Dans le navigateur : se déconnecter / vider le cache si une ancienne session est ouverte.

> Si vous relancez seulement le backend sans vider la base, les données ne sont pas
> recréées (le seeder ne s'exécute que sur une base vide).

---

## 2. Comptes utilisateurs (connexion à SmartBank)

| Rôle | Nom | E-mail | Mot de passe | État | À quoi il sert |
|---|---|---|---|---|---|
| ADMIN | Admin SmartBank | admin@smartbank.tn | Admin123 | actif | Espace admin : stats, utilisateurs, transactions, alertes IA |
| USER | Yassmine Riabi | yassmine@test.tn | User1234 | actif | Parcours complet : 2 comptes, 12 mois d'historique, budgets, alertes, IA |
| USER | Ameni Oueslati | ameni@test.tn | User1234 | actif | 2ᵉ client avec historique et une alerte IA (taxi 260 TND) |
| USER | Ahmed Ben Ali | ahmed@test.tn | User1234 | **désactivé** | Montre le refus de connexion (403 « compte désactivé ») |
| USER | Sarra Mansouri | sarra@test.tn | User1234 | actif | Nouvel utilisateur **sans compte bancaire** : connexion d'un compte en direct |
| USER | Mohamed Trabelsi | mohamed@test.tn | User1234 | actif | 2ᵉ utilisateur sans compte (secours) |

Pour un **nouvel utilisateur créé devant l'enseignante** : utiliser la page
« Créer un compte » avec un e-mail jamais utilisé (ex. `prof@test.tn`) et un mot de
passe respectant les règles (au moins 8 caractères, une lettre et un chiffre), puis lui
connecter un des comptes bancaires libres ci-dessous.

---

## 3. Comptes bancaires fictifs (identifiants « banque » de test)

Ces identifiants se saisissent dans **Comptes → Connecter un compte** (US04).

### Déjà reliés à un utilisateur (ne pas réutiliser → erreur 409 « déjà connecté »)

| Banque | Compte | N° | Identifiant | Mot de passe | Propriétaire |
|---|---|---|---|---|---|
| Banque Atlas Démo | Compte courant | •••• 4521 | yassmine.atlas | Test1234 | Yassmine |
| Banque Atlas Démo | Compte épargne | •••• 7788 | yassmine.epargne | Test1234 | Yassmine |
| Banque Médina Démo | Compte épargne | •••• 1203 | ameni.medina | Test1234 | Ameni |
| Banque Médina Démo | Compte courant | •••• 9034 | ameni.courant | Test1234 | Ameni |

### Libres : à affecter pendant la démo (un compte = un seul utilisateur)

| Banque | Compte | N° | Identifiant | Mot de passe | Solde | Contenu |
|---|---|---|---|---|---|---|
| Banque Atlas Démo | Compte courant | •••• 3310 | atlas.demo1 | Demo1234 | 2 100,00 | salaire, courses, essence, santé, facture |
| Banque Médina Démo | Compte courant | •••• 5567 | medina.demo1 | Demo1234 | 540,25 | salaire, Netflix, université, taxi |
| Banque Sahel Démo | Compte courant | •••• 8842 | sahel.demo1 | Demo1234 | 3 200,00 | salaire, restaurant, SONEDE, librairie |
| Banque Sahel Démo | Compte épargne | •••• 1199 | sahel.demo2 | Demo1234 | 12 000,00 | versements d'épargne, prime |
| Banque Atlas Démo | Compte épargne | •••• 6620 | atlas.demo2 | Demo1234 | 4 300,00 | **réserve** – versements d'épargne |
| Banque Médina Démo | Compte courant | •••• 2048 | medina.demo2 | Demo1234 | 1 350,00 | **réserve** – salaire, courses, abonnements, STEG |

Conseil : utiliser `atlas.demo1` pour Sarra, garder `atlas.demo2` et `medina.demo2`
pour un utilisateur créé à la demande de l'enseignante.

---

## 4. Scénarios couverts (ordre conseillé pour la démo)

| # | Scénario | Avec qui | Ce qu'on montre / résultat attendu |
|---|---|---|---|
| 1 | Inscription | nouvel e-mail | Règles du mot de passe, CGU obligatoires, compte créé |
| 2 | Inscription avec e-mail existant | yassmine@test.tn | « Cet e-mail est déjà utilisé. » (409) |
| 3 | Connexion refusée | ahmed@test.tn | « Compte désactivé » (403) |
| 4 | Mauvais mot de passe | n'importe quel e-mail | « E-mail ou mot de passe incorrect. » |
| 5 | Tableau de bord | Yassmine | Solde total, revenus / dépenses du mois, courbe 6 mois, répartition |
| 6 | Alertes de budget | Yassmine | Alimentation à **85 %** (WARNING), Transport à **116 %** (DANGER), Loisirs 0 % |
| 7 | Filtres des transactions | Yassmine | Du / Au (la fin ne peut pas précéder le début), catégorie, type, réinitialiser |
| 8 | Actualiser (US08) | Yassmine | 3 nouvelles transactions : Pharmacie 42,30, Virement 120, **Carrefour 690** |
| 9 | Détection IA en direct | Yassmine après 8 | Carrefour 690 badge « À vérifier » + motif ; Alimentation passe en DANGER |
| 10 | Prévision du solde | Yassmine | 3 mois prévus, mention « estimation indicative » |
| 11 | Analyse des habitudes | Yassmine | Moyennes par catégorie, taux d'épargne, recommandations |
| 12 | Utilisateur sans compte | Sarra | États vides, puis connexion de `atlas.demo1` |
| 13 | Mauvais identifiants bancaires | Sarra | `atlas.demo1` + mauvais mot de passe → « Identifiants incorrects » (400) |
| 14 | Compte déjà relié | Sarra | `yassmine.atlas` / Test1234 → « déjà associé à un autre utilisateur » (409) |
| 15 | Historique insuffisant pour l'IA | Sarra après 12 | Prévision affichée, évaluation impossible (moins de 4 mois) |
| 16 | Admin : tableau de bord | admin | Nombre d'utilisateurs, comptes, transactions, **suspectes** |
| 17 | Admin : utilisateurs | admin | Recherche, activer / désactiver (ex. réactiver Ahmed puis se connecter) |
| 18 | Admin : transactions | admin | Filtres date / type / utilisateur, « Suspectes uniquement » (Mytek 1 450, Taxi 260, Carrefour 690 après 8) |
| 19 | Accès interdit | Yassmine | Ouvrir `/admin/...` → redirection vers l'espace client |
| 20 | Mobile | Yassmine | Mêmes soldes que le Web, filtres, « À vérifier », écran « Alertes & IA » |
| 21 | API | – | http://localhost:8081/swagger-ui.html |

Transactions signalées par l'IA dans les données :
- **Achat Mytek électroménager – 1 450 TND** (Yassmine, il y a 3 mois) : dès le démarrage.
- **Taxi aéroport Tunis-Carthage – 260 TND** (Ameni, il y a 2 mois) : dès le démarrage.
- **Carrefour Lac 2 – 690 TND** (Yassmine, ce mois) : apparaît seulement après « Actualiser ».

---

## 5. Comment les données sont reliées

```
Utilisateur (USER / ADMIN)
   └── 0..n Comptes bancaires fictifs ── appartient à ── 1 Banque de démo
          └── 0..n Transactions ── 1 Catégorie (attribuée automatiquement d'après le libellé)
                    └── résultat IA : suspecte (oui/non), score, motif « à vérifier »
   └── 0..n Budgets (1 catégorie, 1 mois, 1 montant)
          └── 0..n Alertes de budget (WARNING à 80 %, DANGER à 100 %)
```

- Un **compte bancaire** existe d'abord « côté banque » sans propriétaire. Il devient
  celui d'un utilisateur quand celui-ci saisit l'identifiant et le mot de passe de test
  (connexion US04). Un compte ne peut appartenir qu'à **un seul** utilisateur.
- Les **transactions** sont rattachées au compte, pas à l'utilisateur : en connectant un
  compte, l'utilisateur récupère tout son historique.
- Certaines transactions ne sont pas encore « synchronisées » : elles arrivent quand on
  clique sur **Actualiser**, comme une vraie banque qui envoie de nouvelles opérations.
- La **catégorie** est déduite du libellé (Carrefour → Alimentation, Taxi → Transport,
  STEG → Factures, Netflix → Loisirs, Pharmacie → Santé, Université → Éducation…).
- Un **budget** = (utilisateur, catégorie, mois, montant). Les dépenses de cette
  catégorie dans ce mois sont additionnées ; à 80 % une alerte WARNING est créée, à 100 %
  une alerte DANGER (une seule fois chacune).
- L'**IA** compare chaque dépense aux habitudes de l'utilisateur dans la même catégorie
  et marque « à vérifier » celles qui sont nettement plus élevées. Ce n'est jamais une
  confirmation de fraude.
- La **prévision** utilise la moyenne des flux nets mensuels (jusqu'à 6 mois) ; elle est
  évaluée (MAE / RMSE) seulement s'il y a au moins 4 mois d'historique.
