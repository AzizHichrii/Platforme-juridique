package com.juridique.platform.service;

import com.juridique.platform.exception.ResourceNotFoundException;
import com.juridique.platform.model.LawyerProfile;
import com.juridique.platform.model.LegalArticle;
import com.juridique.platform.model.SolvedCase;
import com.juridique.platform.model.User;
import com.juridique.platform.repository.LawyerProfileRepository;
import com.juridique.platform.repository.LegalArticleRepository;
import com.juridique.platform.repository.SolvedCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 2 & 8 : LOGIQUE METIER ET OPERATIONS SUR RELATION JPA
 * ===================================================================
 * Gère les profils des avocats, la publication des cas résolus et des articles.
 */
@Service
@Transactional
public class LawyerService {

    private final LawyerProfileRepository profileRepository;
    private final SolvedCaseRepository caseRepository;
    private final LegalArticleRepository articleRepository;

    // Injection par constructeur (Chapitre 2)
    public LawyerService(LawyerProfileRepository profileRepository,
                         SolvedCaseRepository caseRepository,
                         LegalArticleRepository articleRepository) {
        this.profileRepository = profileRepository;
        this.caseRepository = caseRepository;
        this.articleRepository = articleRepository;
    }

    /**
     * Liste tous les profils d'avocats ou filtre par mot-clé (spécialité ou nom).
     */
    public List<LawyerProfile> searchLawyers(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return profileRepository.searchLawyers(keyword);
        }
        return profileRepository.findAll();
    }

    /**
     * Récupère un profil d'avocat spécifique par son identifiant unique.
     */
    public LawyerProfile getProfileById(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profil avocat introuvable avec l'id : " + id));
    }

    /**
     * Récupère le profil associé à un compte utilisateur.
     */
    public LawyerProfile getProfileByUser(User user) {
        if (user.getLawyerProfile() == null) {
            throw new ResourceNotFoundException("Aucun profil associé à ce compte avocat.");
        }
        return user.getLawyerProfile();
    }

    /**
     * Publie un nouveau cas résolu sur le profil d'un avocat.
     * Cette méthode illustre la synchronisation bidirectionnelle OneToMany/ManyToOne (Chapitre 8).
     */
    public SolvedCase publishSolvedCase(User lawyerUser, SolvedCase solvedCase) {
        LawyerProfile profile = getProfileByUser(lawyerUser);
        
        // Ajout bidirectionnel via la helper method (Chapitre 8)
        profile.addSolvedCase(solvedCase);
        
        // Sauvegarde de l'enfant (SolvedCase est le côté propriétaire avec le @JoinColumn)
        return caseRepository.save(solvedCase);
    }

    /**
     * Publie un nouvel article juridique rédigé par un avocat.
     * Cette méthode illustre également la relation bidirectionnelle JPA.
     */
    public LegalArticle publishArticle(User lawyerUser, LegalArticle article) {
        LawyerProfile profile = getProfileByUser(lawyerUser);
        
        article.setPublishedAt(LocalDateTime.now());
        // Ajout bidirectionnel
        profile.addArticle(article);
        
        return articleRepository.save(article);
    }

    /**
     * Récupère la liste de tous les articles du plus récent au plus ancien (ex: pour le flux d'actualité).
     */
    public List<LegalArticle> getAllArticles() {
        return articleRepository.findAllByOrderByPublishedAtDesc();
    }
}
