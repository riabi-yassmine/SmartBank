package com.smartbank.backend.config;

import com.smartbank.backend.entity.*;
import com.smartbank.backend.repository.*;
import com.smartbank.backend.service.CategorizationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.core.annotation.Order;

@Order(1)
@Profile("dev")
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BankRepository bankRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategorizationService categorizationService;

    public DataSeeder(UserRepository userRepository,
                      CategoryRepository categoryRepository,
                      BankRepository bankRepository,
                      AccountRepository accountRepository,
                      TransactionRepository transactionRepository,
                      PasswordEncoder passwordEncoder,
                      CategorizationService categorizationService) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.bankRepository = bankRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
        this.categorizationService = categorizationService;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // déjà initialisé
        }

        // ----- Catégories -----
        categoryRepository.saveAll(List.of(
                new Category("Salaire"), new Category("Alimentation"), new Category("Transport"),
                new Category("Loisirs"), new Category("Santé"), new Category("Factures"),
                new Category("Éducation"), new Category("Autres")));

        // ----- Banques de démonstration -----
        Bank atlas = bankRepository.save(new Bank("Banque Atlas Démo", "Banque fictive pour les tests"));
        Bank medina = bankRepository.save(new Bank("Banque Médina Démo", "Banque fictive pour les tests"));
        Bank sahel = bankRepository.save(new Bank("Banque Sahel Démo", "Banque fictive pour les tests"));

        // ----- Utilisateurs -----
        // Les dates sont relatives à aujourd'hui : la démo reste à jour quel que soit le jour du lancement.
        user("Admin SmartBank", "admin@smartbank.tn", Role.ADMIN, true, day(14, 1), "Admin123");
        User yassmine = user("Yassmine Riabi", "yassmine@test.tn", Role.USER, true, day(13, 15), "User1234");
        User ameni = user("Ameni Oueslati", "ameni@test.tn", Role.USER, true, day(13, 20), "User1234");
        user("Ahmed Ben Ali", "ahmed@test.tn", Role.USER, false, day(2, 2), "User1234");
        user("Sarra Mansouri", "sarra@test.tn", Role.USER, true, day(1, 10), "User1234");
        user("Mohamed Trabelsi", "mohamed@test.tn", Role.USER, true, day(1, 18), "User1234");

        // ----- Comptes de démonstration -----
        // Déjà connectés à un utilisateur
        Account a1 = account(yassmine, atlas, "Compte courant", AccountType.COURANT, "•••• 4521", "1250.50", "yassmine.atlas", "Test1234");
        Account a2 = account(yassmine, atlas, "Compte épargne", AccountType.EPARGNE, "•••• 7788", "8400.00", "yassmine.epargne", "Test1234");
        Account a3 = account(ameni, medina, "Compte épargne", AccountType.EPARGNE, "•••• 1203", "620.75", "ameni.medina", "Test1234");
        Account a4 = account(ameni, medina, "Compte courant", AccountType.COURANT, "•••• 9034", "855.00", "ameni.courant", "Test1234");
        // Disponibles pour la connexion (US04)
        Account a5 = account(null, atlas, "Compte courant", AccountType.COURANT, "•••• 3310", "2100.00", "atlas.demo1", "Demo1234");
        Account a6 = account(null, medina, "Compte courant", AccountType.COURANT, "•••• 5567", "540.25", "medina.demo1", "Demo1234");
        Account a7 = account(null, sahel, "Compte courant", AccountType.COURANT, "•••• 8842", "3200.00", "sahel.demo1", "Demo1234");
        Account a8 = account(null, sahel, "Compte épargne", AccountType.EPARGNE, "•••• 1199", "12000.00", "sahel.demo2", "Demo1234");
        // Réserve : pour un utilisateur créé en direct pendant la soutenance
        Account a9 = account(null, atlas, "Compte épargne", AccountType.EPARGNE, "•••• 6620", "4300.00", "atlas.demo2", "Demo1234");
        Account a10 = account(null, medina, "Compte courant", AccountType.COURANT, "•••• 2048", "1350.00", "medina.demo2", "Demo1234");

        // ----- Historique de 12 mois clôturés (tableau de bord, budgets et prévision IA) -----
        // m = nombre de mois avant le mois en cours ; v fait varier légèrement les montants.
        for (int m = 1; m <= 12; m++) {
            int v = (m * 7) % 5;

            tx(a1, TransactionType.REVENU, "1500.00", day(m, 1), "Virement salaire", true);
            tx(a1, TransactionType.DEPENSE, money(310 + v * 12.5), day(m, 6), "Carrefour Lac 2", true);
            tx(a1, TransactionType.DEPENSE, money(45 + v * 5), day(m, 12), "Taxi Bolt", true);
            tx(a1, TransactionType.DEPENSE, money(95 + v * 8), day(m, 18), "Facture STEG", true);
            tx(a1, TransactionType.DEPENSE, money(60 + v * 10), day(m, 24), "Cinéma Le Rio", true);
            tx(a2, TransactionType.REVENU, "300.00", day(m, 28), "Versement épargne", true);

            tx(a4, TransactionType.REVENU, "900.00", day(m, 1), "Virement salaire", true);
            tx(a4, TransactionType.DEPENSE, money(220 + v * 10), day(m, 5), "Monoprix La Marsa", true);
            tx(a4, TransactionType.DEPENSE, money(70 + v * 3), day(m, 15), "Facture Ooredoo", true);
            tx(a4, TransactionType.DEPENSE, money(30 + v * 4), day(m, 20), "Taxi centre ville", true);
            tx(a3, TransactionType.REVENU, "200.00", day(m, 2), "Versement mensuel", true);
            tx(a3, TransactionType.DEPENSE, money(25 + v * 3), day(m, 22), "Pharmacie Centrale", true);
        }

        // ----- Transactions inhabituelles (démonstration de l'IA, US25) -----
        tx(a1, TransactionType.DEPENSE, "1450.00", day(3, 9), "Achat Mytek électroménager", true);
        tx(a4, TransactionType.DEPENSE, "260.00", day(2, 14), "Taxi aéroport Tunis-Carthage", true);

        // ----- Mois en cours : transactions déjà disponibles -----
        tx(a1, TransactionType.REVENU, "1500.00", day(0, 1), "Virement salaire", true);
        tx(a1, TransactionType.DEPENSE, "85.40", day(0, 2), "Carrefour Lac 2", true);
        // Budget Transport (50 TND) déjà dépassé : alerte DANGER visible dès la connexion
        tx(a1, TransactionType.DEPENSE, "58.00", day(0, 3), "Taxi Bolt", true);
        // Autres dépenses du mois : un graphique « Répartition des dépenses » plus parlant
        tx(a1, TransactionType.DEPENSE, "112.00", day(0, 3), "Facture STEG", true);
        tx(a1, TransactionType.DEPENSE, "30.00", day(0, 4), "Cinéma Le Rio", true);
        tx(a1, TransactionType.DEPENSE, "38.00", day(0, 4), "Librairie Al Kitab", true);

        tx(a4, TransactionType.REVENU, "900.00", day(0, 1), "Virement salaire", true);
        tx(a4, TransactionType.DEPENSE, "45.00", day(0, 2), "Monoprix La Marsa", true);
        tx(a4, TransactionType.DEPENSE, "24.00", day(0, 3), "Taxi centre ville", true);
        tx(a4, TransactionType.DEPENSE, "19.90", day(0, 4), "Netflix abonnement", true);
        tx(a3, TransactionType.REVENU, "200.00", day(0, 1), "Versement mensuel", true);

        // ----- Comptes à connecter : mois précédent et mois en cours -----
        tx(a5, TransactionType.REVENU, "1800.00", day(0, 1), "Salaire du mois", true);
        tx(a5, TransactionType.DEPENSE, "95.60", day(0, 3), "Carrefour Market", true);
        tx(a5, TransactionType.DEPENSE, "40.00", day(0, 3), "Station essence Agil", true);
        tx(a5, TransactionType.DEPENSE, "65.00", day(1, 28), "Facture Ooredoo", true);
        tx(a5, TransactionType.DEPENSE, "150.00", day(1, 20), "Clinique Les Jasmins", true);

        tx(a6, TransactionType.REVENU, "700.00", day(0, 1), "Virement salaire", true);
        tx(a6, TransactionType.DEPENSE, "30.00", day(0, 4), "Netflix abonnement", true);
        tx(a6, TransactionType.DEPENSE, "220.00", day(1, 30), "Inscription université", true);
        tx(a6, TransactionType.DEPENSE, "18.50", day(1, 26), "Taxi Bolt", true);

        tx(a7, TransactionType.REVENU, "2500.00", day(0, 1), "Salaire du mois", true);
        tx(a7, TransactionType.DEPENSE, "75.00", day(0, 2), "Restaurant Dar El Jeld", true);
        tx(a7, TransactionType.DEPENSE, "110.00", day(1, 30), "Facture SONEDE", true);
        tx(a7, TransactionType.DEPENSE, "55.00", day(1, 22), "Librairie Al Kitab", true);

        tx(a8, TransactionType.REVENU, "500.00", day(1, 30), "Versement épargne", true);
        tx(a8, TransactionType.REVENU, "1000.00", day(2, 1), "Prime annuelle", true);

        tx(a9, TransactionType.REVENU, "400.00", day(1, 28), "Versement épargne", true);
        tx(a9, TransactionType.REVENU, "400.00", day(0, 1), "Versement épargne", true);

        tx(a10, TransactionType.REVENU, "1100.00", day(0, 1), "Virement salaire", true);
        tx(a10, TransactionType.DEPENSE, "64.20", day(0, 2), "Monoprix Ennasr", true);
        tx(a10, TransactionType.DEPENSE, "35.00", day(1, 25), "Spotify et Netflix", true);
        tx(a10, TransactionType.DEPENSE, "88.00", day(1, 18), "Facture STEG", true);

        // ----- Nouvelles transactions « côté banque » : récupérées à « Actualiser » (US08) -----
        tx(a1, TransactionType.DEPENSE, "42.30", day(0, 4), "Pharmacie du Lac", false);
        tx(a1, TransactionType.REVENU, "120.00", day(0, 5), "Virement reçu", false);
        // Dépense inhabituelle révélée par « Actualiser » : signalée par l'IA
        tx(a1, TransactionType.DEPENSE, "690.00", day(0, 5), "Carrefour Lac 2", false);
        tx(a4, TransactionType.DEPENSE, "80.00", day(0, 5), "Facture Ooredoo", false);
        tx(a5, TransactionType.DEPENSE, "28.00", day(0, 5), "Taxi Uber", false);
        tx(a6, TransactionType.DEPENSE, "60.00", day(0, 5), "Monoprix Menzah", false);
        tx(a7, TransactionType.DEPENSE, "45.00", day(0, 5), "Cinéma Pathé", false);
    }

    // Jour « day » du mois situé « monthsAgo » mois avant le mois en cours, jamais dans le futur
    private static LocalDate day(int monthsAgo, int day) {
        LocalDate today = LocalDate.now();
        YearMonth month = YearMonth.from(today).minusMonths(monthsAgo);
        int d = Math.min(day, month.lengthOfMonth());
        if (monthsAgo == 0) {
            d = Math.min(d, today.getDayOfMonth());
        }
        return month.atDay(d);
    }

    private static String money(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private User user(String name, String email, Role role, boolean active, LocalDate createdAt, String password) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setRole(role);
        u.setActive(active);
        u.setCreatedAt(createdAt);
        u.setCguVersion("CGU-1.0");
        u.setCguAcceptedAt(createdAt);
        return userRepository.save(u);
    }

    private Account account(User owner, Bank bank, String name, AccountType type, String maskedNumber,
                            String balance, String login, String password) {
        Account a = new Account();
        a.setUser(owner);
        a.setBank(bank);
        a.setName(name);
        a.setType(type);
        a.setMaskedNumber(maskedNumber);
        a.setBalance(new BigDecimal(balance));
        a.setBankLogin(login);
        a.setBankPasswordHash(passwordEncoder.encode(password));
        return accountRepository.save(a);
    }

    private void tx(Account account, TransactionType type, String amount, LocalDate date,
                    String description, boolean synced) {
        Transaction t = new Transaction();
        t.setAccount(account);
        t.setType(type);
        t.setAmount(new BigDecimal(amount));
        t.setDate(date);
        t.setDescription(description);
        t.setCategory(categorizationService.categorize(description)); // US09
        t.setSynced(synced);
        transactionRepository.save(t);
    }
}