package com.juridique.platform.repository;

import com.juridique.platform.model.SolvedCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 6 : SPRING DATA JPA (REPOSITORIES)
 * ===================================================================
 */
@Repository
public interface SolvedCaseRepository extends JpaRepository<SolvedCase, Long> {

    // Liste les cas résolus associés à un profil d'avocat spécifique
    List<SolvedCase> findByLawyerProfileId(Long lawyerProfileId);
}
