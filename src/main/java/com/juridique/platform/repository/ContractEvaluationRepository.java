package com.juridique.platform.repository;

import com.juridique.platform.model.ContractEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 6 : SPRING DATA JPA (REPOSITORIES)
 * ===================================================================
 */
@Repository
public interface ContractEvaluationRepository extends JpaRepository<ContractEvaluation, Long> {

    // Récupère l'historique des évaluations de contrats faites par un avocat spécifique
    List<ContractEvaluation> findByLawyerIdOrderByEvaluatedAtDesc(Long lawyerId);
}
