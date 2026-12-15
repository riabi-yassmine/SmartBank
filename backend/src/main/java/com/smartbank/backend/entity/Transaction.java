package com.smartbank.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id")
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionType type;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "tx_date", nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String description;

    // Catégorie attribuée automatiquement (US09)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    // false = transaction « côté banque » pas encore récupérée (US08 : Actualiser)
    @Column(nullable = false)
    private boolean synced = true;

    // US25 : résultat de l'analyse IA (alerte « à vérifier », jamais une confirmation de fraude)
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean suspicious = false;

    @Column(name = "anomaly_score")
    private Double anomalyScore;

    @Column(name = "anomaly_reason")
    private String anomalyReason;
}