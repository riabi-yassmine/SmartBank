package com.smartbank.backend.service;

import com.smartbank.backend.entity.*;

import java.math.BigDecimal;
import java.time.LocalDate;

// Objets de test construits sans base de données
final class TestData {

    private TestData() {
    }

    static final Bank BANK = new Bank("Banque Test", "Banque fictive");

    static User user(long id) {
        User u = new User();
        u.setId(id);
        u.setName("Utilisateur " + id);
        u.setEmail("user" + id + "@test.tn");
        u.setRole(Role.USER);
        u.setActive(true);
        return u;
    }

    static Account account(User owner, String balance) {
        Account a = new Account();
        a.setId(10L);
        a.setUser(owner);
        a.setBank(BANK);
        a.setName("Compte courant");
        a.setType(AccountType.COURANT);
        a.setMaskedNumber("•••• 0001");
        a.setBalance(new BigDecimal(balance));
        return a;
    }

    static Category category(long id, String name) {
        Category c = new Category(name);
        c.setId(id);
        return c;
    }

    static Transaction tx(long id, Account account, TransactionType type, String amount,
                          LocalDate date, Category category) {
        Transaction t = new Transaction();
        t.setId(id);
        t.setAccount(account);
        t.setType(type);
        t.setAmount(new BigDecimal(amount));
        t.setDate(date);
        t.setDescription(category.getName());
        t.setCategory(category);
        t.setSynced(true);
        return t;
    }
}
