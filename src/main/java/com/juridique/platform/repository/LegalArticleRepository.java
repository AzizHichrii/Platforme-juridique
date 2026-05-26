package com.juridique.platform.repository;

import com.juridique.platform.model.LegalArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 6 : SPRING DATA JPA (REPOSITORIES)
 * ===================================================================
 */
@Repository
public interface LegalArticleRepository extends JpaRepository<LegalArticle, Long> {

    // Liste tous les articles rédigés par un avocat spécifique
    List<LegalArticle> findByLawyerProfileId(Long lawyerProfileId);

    // Récupère tous les articles triés du plus récent au plus ancien (ex: flux d'actualité)
    List<LegalArticle> findAllByOrderByPublishedAtDesc();
}
