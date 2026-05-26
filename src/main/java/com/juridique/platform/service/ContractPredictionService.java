package com.juridique.platform.service;

import com.juridique.platform.model.ContractEvaluation;
import com.juridique.platform.model.User;
import com.juridique.platform.repository.ContractEvaluationRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 2 : INJECTION DE DEPENDANCES (SERVICES)
 * ===================================================================
 * Déclaré avec @Service pour être injecté par constructeur dans les contrôleurs.
 * 
 * Ce service constitue notre "Moteur Prédictif d'Analyse de Contrats".
 * Il analyse de manière experte le texte d'un contrat pour y déceler 
 * des indicateurs de fraude ou de validité juridique, puis calcule 
 * un score de risque et génère des recommandations adaptées.
 */
@Service
public class ContractPredictionService {

    private final ContractEvaluationRepository evaluationRepository;

    // Injection par constructeur (Chapitre 2)
    public ContractPredictionService(ContractEvaluationRepository evaluationRepository) {
        this.evaluationRepository = evaluationRepository;
    }

    /**
     * Analyse un contrat textuel et évalue s'il est valide ou frauduleux.
     * Cette méthode applique des règles expertes de détection textuelle.
     */
    public ContractEvaluation evaluateContract(String title, String text, User lawyer) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Le texte du contrat ne peut pas être vide.");
        }

        List<String> fraudIndicators = new ArrayList<>();
        List<String> validityIndicators = new ArrayList<>();

        String lowerText = text.toLowerCase();

        // 1. Détection des indicateurs de fraude ou de risques majeurs
        checkIndicator(lowerText, "rendement garanti", "Promesse de rendement garanti (souvent associé aux fraudes financières)", fraudIndicators);
        checkIndicator(lowerText, "garanti 100%", "Garantie irréaliste de 100% de réussite ou de gains", fraudIndicators);
        checkIndicator(lowerText, "compte offshore", "Mention de compte dans un paradis fiscal ou offshore", fraudIndicators);
        checkIndicator(lowerText, "aucune responsabilité", "Clause abusive déclinant toute responsabilité légale", fraudIndicators);
        checkIndicator(lowerText, "pas de facture", "Proposition de transaction sans facture (fraude fiscale)", fraudIndicators);
        checkIndicator(lowerText, "secret absolu", "Demande de confidentialité abusive ou secret de transaction inhabituel", fraudIndicators);
        checkIndicator(lowerText, "immédiatement l'intégralité", "Demande de paiement immédiat de l'intégralité des fonds avant service", fraudIndicators);
        checkIndicator(lowerText, "sans contrat écrit", "Proposition de bypasser les procédures contractuelles écrites", fraudIndicators);
        checkIndicator(lowerText, "tribunal offshore", "Juridiction d'arbitrage située dans un paradis fiscal", fraudIndicators);
        checkIndicator(lowerText, "exclure la loi", "Tentative d'exclusion de l'application des lois locales en vigueur", fraudIndicators);

        // 2. Détection des indicateurs de validité et de clauses standard
        checkIndicator(lowerText, "loi applicable", "Présence de la clause essentielle de désignation de la loi applicable", validityIndicators);
        checkIndicator(lowerText, "règlement des litiges", "Présence de la clause de résolution des litiges ou d'arbitrage", validityIndicators);
        checkIndicator(lowerText, "force majeure", "Présence d'une clause de force majeure pour protéger les parties", validityIndicators);
        checkIndicator(lowerText, "d'une part", "Structure standard identifiant clairement la première partie", validityIndicators);
        checkIndicator(lowerText, "d'autre part", "Structure standard identifiant clairement la seconde partie", validityIndicators);
        checkIndicator(lowerText, "confidentialité", "Présence d'une clause de confidentialité légitime", validityIndicators);
        checkIndicator(lowerText, "signatures", "Section finale réservée aux signatures des parties", validityIndicators);
        checkIndicator(lowerText, "fait à", "Mention obligatoire du lieu de rédaction", validityIndicators);
        checkIndicator(lowerText, "en double exemplaire", "Mention de la remise des exemplaires originaux aux parties", validityIndicators);

        // 3. Calcul du score de risque
        int totalFraudPoints = fraudIndicators.size();
        int totalValidityPoints = validityIndicators.size();

        double riskScore = 0.0;
        if (totalFraudPoints > 0) {
            // S'il y a des indicateurs de fraude, le risque grimpe rapidement
            riskScore = Math.min(100.0, (totalFraudPoints * 25.0) - (totalValidityPoints * 5.0));
            riskScore = Math.max(15.0, riskScore); // Risque minimum s'il y a au moins un signal suspect
        } else if (totalValidityPoints > 0) {
            // S'il n'y a aucun signal suspect et plusieurs clauses de validité
            riskScore = Math.max(0.0, 10.0 - (totalValidityPoints * 2.0));
        } else {
            // Pas d'indicateurs de fraude, mais aucune clause de validité (contrat vide ou mal rédigé)
            riskScore = 40.0; // Risque modéré par manque de structure
        }

        // 4. Classification
        boolean isClassifiedValid = riskScore < 50.0;

        // 5. Génération de recommandations personnalisées
        StringBuilder recommendations = new StringBuilder();
        if (totalFraudPoints > 0) {
            recommendations.append("⚠️ ATTENTION : Ce contrat présente de hauts risques de fraude ou des clauses abusives. \n");
            recommendations.append("- ÉVITEZ de signer en l'état.\n");
            recommendations.append("- Exigez la suppression ou la modification des clauses suivantes : ")
                           .append(String.join(", ", fraudIndicators)).append(".\n");
        } else {
            recommendations.append("✅ Structure globale acceptable. \n");
        }

        if (totalValidityPoints < 4) {
            recommendations.append("- Il manque des clauses juridiques fondamentales pour sécuriser ce contrat.\n");
            if (!lowerText.contains("loi applicable")) {
                recommendations.append("  -> AJOUTEZ une clause de 'Loi Applicable' (ex: 'Le présent contrat est régi par le droit tunisien').\n");
            }
            if (!lowerText.contains("règlement des litiges")) {
                recommendations.append("  -> AJOUTEZ une clause de 'Règlement des litiges' pour désigner les tribunaux compétents.\n");
            }
            if (!lowerText.contains("force majeure")) {
                recommendations.append("  -> AJOUTEZ une clause de 'Force Majeure' pour vous protéger des événements imprévisibles.\n");
            }
        } else {
            recommendations.append("- Le contrat intègre les clauses standards de protection recommandées.\n");
        }

        recommendations.append("- Recommandation générale : Faites toujours relire la version finale par un confrère spécialisé.");

        // 6. Création et sauvegarde de l'évaluation
        ContractEvaluation evaluation = ContractEvaluation.builder()
                .contractTitle(title)
                .contractText(text)
                .isClassifiedValid(isClassifiedValid)
                .riskScore(riskScore)
                .detectedRisks(fraudIndicators.isEmpty() ? "Aucun risque majeur détecté" : String.join(", ", fraudIndicators))
                .recommendations(recommendations.toString())
                .evaluatedAt(LocalDateTime.now())
                .lawyer(lawyer)
                .build();

        return evaluationRepository.save(evaluation);
    }

    /**
     * Recherche dans l'historique d'un avocat spécifique
     */
    public List<ContractEvaluation> getEvaluationsByLawyer(Long lawyerId) {
        return evaluationRepository.findByLawyerIdOrderByEvaluatedAtDesc(lawyerId);
    }

    private void checkIndicator(String text, String keyword, String description, List<String> list) {
        if (text.contains(keyword)) {
            list.add(description);
        }
    }
}
