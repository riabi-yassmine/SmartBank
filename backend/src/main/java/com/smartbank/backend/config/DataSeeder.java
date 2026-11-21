package com.smartbank.backend.config;

import com.smartbank.backend.entity.*;
import com.smartbank.backend.repository.*;
import com.smartbank.backend.service.CategorizationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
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
        user("Admin SmartBank", "admin@smartbank.tn", Role.ADMIN, true, "2026-09-01", "Admin123");
        User yassmine = user("Yassmine Riabi", "yassmine@test.tn", Role.USER, true, "2026-09-15", "User1234");
        User ameni = user("Ameni Oueslati", "ameni@test.tn", Role.USER, true, "2026-09-20", "User1234");
        user("Ahmed Ben Ali", "ahmed@test.tn", Role.USER, false, "2026-10-02", "User1234");
        user("Sarra Mansouri", "sarra@test.tn", Role.USER, true, "2026-10-10", "User1234");
        user("Mohamed Trabelsi", "mohamed@test.tn", Role.USER, true, "2026-10-18", "User1234");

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

        // ----- Transactions déjà disponibles -----
        tx(a1, TransactionType.REVENU, "1500.00", "2026-11-01", "Virement salaire novembre", true);
        tx(a1, TransactionType.DEPENSE, "85.40", "2026-11-02", "Carrefour Lac 2", true);
        tx(a1, TransactionType.DEPENSE, "20.00", "2026-10-30", "Taxi centre ville", true);
        tx(a2, TransactionType.REVENU, "300.00", "2026-10-28", "Versement épargne", true);
        tx(a1, TransactionType.DEPENSE, "60.00", "2026-10-25", "Cinéma Le Rio", true);

        tx(a4, TransactionType.REVENU, "900.00", "2026-11-01", "Virement salaire novembre", true);
        tx(a4, TransactionType.DEPENSE, "45.00", "2026-11-02", "Monoprix La Marsa", true);
        tx(a3, TransactionType.REVENU, "200.00", "2026-11-01", "Versement mensuel", true);
        tx(a3, TransactionType.DEPENSE, "35.00", "2026-10-27", "Pharmacie Centrale", true);
        tx(a4, TransactionType.DEPENSE, "120.00", "2026-10-29", "Facture STEG", true);

        tx(a5, TransactionType.REVENU, "1800.00", "2026-11-01", "Salaire novembre", true);
        tx(a5, TransactionType.DEPENSE, "95.60", "2026-11-03", "Carrefour Market", true);
        tx(a5, TransactionType.DEPENSE, "40.00", "2026-11-03", "Station essence Agil", true);
        tx(a5, TransactionType.DEPENSE, "65.00", "2026-10-28", "Facture Ooredoo", true);
        tx(a5, TransactionType.DEPENSE, "150.00", "2026-10-20", "Clinique Les Jasmins", true);

        tx(a6, TransactionType.REVENU, "700.00", "2026-11-01", "Virement salaire", true);
        tx(a6, TransactionType.DEPENSE, "30.00", "2026-11-04", "Netflix abonnement", true);
        tx(a6, TransactionType.DEPENSE, "220.00", "2026-10-31", "Inscription université", true);
        tx(a6, TransactionType.DEPENSE, "18.50", "2026-10-26", "Taxi Bolt", true);

        tx(a7, TransactionType.REVENU, "2500.00", "2026-11-01", "Salaire novembre", true);
        tx(a7, TransactionType.DEPENSE, "75.00", "2026-11-02", "Restaurant Dar El Jeld", true);
        tx(a7, TransactionType.DEPENSE, "110.00", "2026-10-30", "Facture SONEDE", true);
        tx(a7, TransactionType.DEPENSE, "55.00", "2026-10-22", "Librairie Al Kitab", true);

        tx(a8, TransactionType.REVENU, "500.00", "2026-10-30", "Versement épargne", true);
        tx(a8, TransactionType.REVENU, "1000.00", "2026-10-01", "Prime annuelle", true);

        // ----- Nouvelles transactions « côté banque » : récupérées à « Actualiser » (US08) -----
        tx(a1, TransactionType.DEPENSE, "42.30", "2026-11-04", "Pharmacie du Lac", false);
        tx(a1, TransactionType.REVENU, "120.00", "2026-11-05", "Virement reçu", false);
        tx(a4, TransactionType.DEPENSE, "80.00", "2026-11-05", "Facture Ooredoo", false);
        tx(a5, TransactionType.DEPENSE, "28.00", "2026-11-05", "Taxi Uber", false);
        tx(a6, TransactionType.DEPENSE, "60.00", "2026-11-05", "Monoprix Menzah", false);
        tx(a7, TransactionType.DEPENSE, "45.00", "2026-11-05", "Cinéma Pathé", false);
    }

    private User user(String name, String email, Role role, boolean active, String createdAt, String password) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setRole(role);
        u.setActive(active);
        u.setCreatedAt(LocalDate.parse(createdAt));
        u.setCguVersion("CGU-1.0");
        u.setCguAcceptedAt(LocalDate.parse(createdAt));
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

    private void tx(Account account, TransactionType type, String amount, String date,
                    String description, boolean synced) {
        Transaction t = new Transaction();
        t.setAccount(account);
        t.setType(type);
        t.setAmount(new BigDecimal(amount));
        t.setDate(LocalDate.parse(date));
        t.setDescription(description);
        t.setCategory(categorizationService.categorize(description)); // US09
        t.setSynced(synced);
        transactionRepository.save(t);
    }
}