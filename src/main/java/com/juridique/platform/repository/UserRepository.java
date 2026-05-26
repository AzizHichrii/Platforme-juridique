package com.juridique.platform.repository;

import com.juridique.platform.model.User;
import com.juridique.platform.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * ===================================================================
 * CHAPITRE 6 : SPRING DATA JPA (REPOSITORIES)
 * ===================================================================
 * Déclaré comme un composant d'accès aux données grâce à @Repository.
 * En étendant JpaRepository, Spring Data génère automatiquement 
 * toutes les opérations CRUD standard (save, findById, delete, findAll).
 * 
 * Les méthodes de recherche personnalisées (Query Methods) sont 
 * automatiquement traduites en requêtes SQL par Spring Data JPA 
 * en se basant sur le nom de la méthode.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Recherche un utilisateur par son email (très utile pour la connexion)
    Optional<User> findByEmail(String email);

    // Vérifie si un email existe déjà lors de l'inscription (Validation)
    boolean existsByEmail(String email);

    // Filtre les utilisateurs par rôle (ex: lister tous les avocats)
    List<User> findByRole(Role role);

    // Compte le nombre d'utilisateurs par rôle (utile pour les statistiques d'admin)
    long countByRole(Role role);
}
