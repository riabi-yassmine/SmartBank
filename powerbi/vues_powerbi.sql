-- SmartBank : vues d'analyse pour Power BI (CDC §2 Technologies : Power BI)
-- Exécuter une fois dans la base smartbank :  mysql -u root -p smartbank < powerbi/vues_powerbi.sql
-- Confidentialité (CDC §7.2) : aucune donnée sensible exposée (ni e-mail, ni identifiants
-- bancaires, ni hachés) ; les utilisateurs sont identifiés par un numéro.

CREATE OR REPLACE VIEW pbi_transactions AS
SELECT
    t.id                         AS transaction_id,
    t.tx_date                    AS date_transaction,
    YEAR(t.tx_date)              AS annee,
    DATE_FORMAT(t.tx_date, '%Y-%m') AS mois,
    t.type                       AS type_transaction,
    t.amount                     AS montant,
    CASE WHEN t.type = 'REVENU' THEN t.amount ELSE -t.amount END AS flux_net,
    c.name                       AS categorie,
    b.name                       AS banque,
    a.type                       AS type_compte,
    a.user_id                    AS utilisateur_id,
    t.synced                     AS recuperee,
    t.suspicious                 AS signalee_ia,
    t.anomaly_score              AS score_anomalie
FROM transactions t
JOIN accounts a   ON a.id = t.account_id
JOIN banks b      ON b.id = a.bank_id
JOIN categories c ON c.id = t.category_id;

CREATE OR REPLACE VIEW pbi_budgets AS
SELECT
    bu.id            AS budget_id,
    bu.user_id       AS utilisateur_id,
    bu.budget_month  AS mois,
    c.name           AS categorie,
    bu.amount        AS montant_budget,
    COALESCE((
        SELECT SUM(t.amount)
        FROM transactions t
        JOIN accounts a ON a.id = t.account_id
        WHERE a.user_id = bu.user_id
          AND t.category_id = bu.category_id
          AND t.type = 'DEPENSE'
          AND t.synced = TRUE
          AND DATE_FORMAT(t.tx_date, '%Y-%m') = bu.budget_month
    ), 0)            AS montant_depense
FROM budgets bu
JOIN categories c ON c.id = bu.category_id;

CREATE OR REPLACE VIEW pbi_utilisateurs AS
SELECT
    u.id          AS utilisateur_id,
    u.role        AS role,
    u.active      AS actif,
    u.created_at  AS date_inscription,
    (SELECT COUNT(*) FROM accounts a WHERE a.user_id = u.id) AS nb_comptes
FROM users u;

CREATE OR REPLACE VIEW pbi_alertes_budget AS
SELECT
    ba.id             AS alerte_id,
    ba.user_id        AS utilisateur_id,
    ba.budget_month   AS mois,
    ba.category_name  AS categorie,
    ba.level          AS niveau,
    ba.percent        AS pourcentage,
    ba.created_at     AS date_alerte
FROM budget_alerts ba;
