package com.smartbank.backend.repository;

import com.smartbank.backend.entity.Role;
import com.smartbank.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    // US30 : recherche par nom ou e-mail (q en minuscules ; q vide = tous)
    @Query("""
            select u from User u
            where lower(u.name) like concat('%', :q, '%')
               or lower(u.email) like concat('%', :q, '%')
            order by u.id
            """)
    List<User> search(@Param("q") String q);

    // US29 : statistiques
    long countByActive(boolean active);

    long countByRole(Role role);

    List<User> findTop5ByOrderByCreatedAtDescIdDesc();
}