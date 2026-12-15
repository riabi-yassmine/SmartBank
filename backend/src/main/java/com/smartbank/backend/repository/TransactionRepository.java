package com.smartbank.backend.repository;

import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // US05 + US10 : transactions déjà récupérées de l'utilisateur, filtres optionnels
    @Query("""
            select t from Transaction t
            where t.account.user.id = :userId
              and t.synced = true
              and (:from is null or t.date >= :from)
              and (:to is null or t.date <= :to)
              and (:categoryId is null or t.category.id = :categoryId)
              and (:type is null or t.type = :type)
            order by t.date desc, t.id desc
            """)
    List<Transaction> search(@Param("userId") Long userId,
                             @Param("from") LocalDate from,
                             @Param("to") LocalDate to,
                             @Param("categoryId") Long categoryId,
                             @Param("type") TransactionType type);

    // US08 : transactions pas encore récupérées
    List<Transaction> findByAccountUserIdAndSyncedFalse(Long userId);
    // Dépenses du mois par catégorie (pour les budgets)
    @Query("""
            select t.category.id, sum(t.amount)
            from Transaction t
            where t.account.user.id = :userId
              and t.synced = true
              and t.type = :type
              and t.date >= :start and t.date <= :end
            group by t.category.id
            """)
    List<Object[]> expensesByCategory(@Param("userId") Long userId,
                                      @Param("type") TransactionType type,
                                      @Param("start") LocalDate start,
                                      @Param("end") LocalDate end);

    // US25 : transactions récupérées de l'utilisateur (entrée du modèle IA)
    List<Transaction> findByAccountUserIdAndSyncedTrue(Long userId);

    // US26 : transactions signalées à vérifier
    @Query("""
            select t from Transaction t
            where t.account.user.id = :userId
              and t.synced = true
              and t.suspicious = true
            order by t.date desc, t.id desc
            """)
    List<Transaction> findSuspiciousByUser(@Param("userId") Long userId);

    // US33 : nombre de transactions signalées sur la plateforme
    long countBySuspiciousTrue();

    // §A.10 : suivi des transactions par l'administrateur (filtres optionnels)
    @Query(value = """
            select t from Transaction t
              join fetch t.account a
              join fetch a.bank
              left join fetch a.user u
              join fetch t.category
            where (:from is null or t.date >= :from)
              and (:to is null or t.date <= :to)
              and (:type is null or t.type = :type)
              and (:suspicious is null or t.suspicious = :suspicious)
              and (:user is null
                   or lower(u.name) like lower(concat('%', :user, '%'))
                   or lower(u.email) like lower(concat('%', :user, '%')))
            """,
            countQuery = """
            select count(t) from Transaction t
              join t.account a
              left join a.user u
            where (:from is null or t.date >= :from)
              and (:to is null or t.date <= :to)
              and (:type is null or t.type = :type)
              and (:suspicious is null or t.suspicious = :suspicious)
              and (:user is null
                   or lower(u.name) like lower(concat('%', :user, '%'))
                   or lower(u.email) like lower(concat('%', :user, '%')))
            """)
    Page<Transaction> adminSearch(@Param("from") LocalDate from,
                                  @Param("to") LocalDate to,
                                  @Param("type") TransactionType type,
                                  @Param("suspicious") Boolean suspicious,
                                  @Param("user") String user,
                                  Pageable pageable);
}
