package com.smartbank.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "budget_alerts",
        uniqueConstraints = @UniqueConstraint(columnNames = {"budget_id", "level"})
)
@Getter
@Setter
@NoArgsConstructor
public class BudgetAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    // Pas de clé étrangère : l'historique reste même si le budget est supprimé
    @Column(name = "budget_id", nullable = false)
    private Long budgetId;

    @Column(name = "category_name", nullable = false, length = 50)
    private String categoryName;

    @Column(name = "budget_month", nullable = false, length = 7)
    private String month;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private BudgetLevel level; // WARNING (80 %) ou DANGER (100 %)

    @Column(nullable = false)
    private int percent;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}