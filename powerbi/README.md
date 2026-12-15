# Tableaux de bord Power BI

Le fichier `vues_powerbi.sql` crée quatre vues d'analyse dans la base MySQL `smartbank`.
Elles n'exposent aucune donnée sensible (ni e-mail, ni identifiant bancaire, ni mot de passe haché).

| Vue | Contenu |
|---|---|
| `pbi_transactions` | Une ligne par transaction : date, mois, type, montant, flux net, catégorie, banque, alerte IA |
| `pbi_budgets` | Budget de chaque mois et montant réellement dépensé dans la catégorie |
| `pbi_utilisateurs` | Rôle, statut actif / désactivé, date d'inscription, nombre de comptes |
| `pbi_alertes_budget` | Alertes de budget (80 % et 100 %) |

## Mise en place

1. Créer les vues (une seule fois) :
   ```bash
   mysql -u root -p smartbank < powerbi/vues_powerbi.sql
   ```
2. Dans Power BI Desktop : **Obtenir les données → Base de données MySQL**.
   Serveur `localhost`, base `smartbank`. Le connecteur MySQL de Power BI demande d'installer
   MySQL Connector/NET s'il est absent.
3. Cocher les quatre vues `pbi_*`, puis **Charger**.

## Visuels proposés

- Courbe : `flux_net` par `mois` (évolution de la situation financière).
- Histogramme empilé : `montant` par `mois` et `type_transaction` (revenus et dépenses).
- Anneau : `montant` des dépenses par `categorie`.
- Carte : nombre de transactions où `signalee_ia` = 1 (alertes IA à vérifier).
- Barres groupées : `montant_budget` et `montant_depense` par `categorie` (vue `pbi_budgets`).
- Carte : utilisateurs actifs et désactivés (vue `pbi_utilisateurs`).
