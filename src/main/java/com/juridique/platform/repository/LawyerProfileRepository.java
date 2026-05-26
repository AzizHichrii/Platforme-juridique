package com.juridique.platform.repository;

import com.juridique.platform.model.LawyerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 6 : SPRING DATA JPA (REPOSITORIES)
 * ===================================================================
 */
@Repository
public interface LawyerProfileRepository extends JpaRepository<LawyerProfile, Long> {

    // Recherche par spécialité (sans tenir compte de la casse)
    List<LawyerProfile> findBySpecialtyContainingIgnoreCase(String specialty);

    /**
     * Recherche un avocat par le nom complet de son compte utilisateur associé.
     * Cette méthode illustre la capacité de Spring Data à naviguer à travers 
     * les relations d'entités (de LawyerProfile vers son User associé).
     */
    List<LawyerProfile> findByUserFullNameContainingIgnoreCase(String name);

    /**
     * Exemple de requête JPQL personnalisée avec l'annotation @Query.
     * Permet de rechercher des avocats par spécialité OU par nom.
     */
    @Query("SELECT lp FROM LawyerProfile lp WHERE " +
           "LOWER(lp.specialty) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(lp.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<LawyerProfile> searchLawyers(@Param("keyword") String keyword);
}
