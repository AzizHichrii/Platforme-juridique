package com.juridique.platform.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * ===================================================================
 * CHAPITRE 8 : RELATION MANY-TO-ONE
 * ===================================================================
 * Sauvegarde l'historique des analyses prédictives effectuées par les avocats.
 * 
 * Relations JPA démontrées ici :
 * - @ManyToOne(fetch = FetchType.LAZY) : Associe l'évaluation à l'avocat qui l'a lancée.
 *   - Clé étrangère 'lawyer_id' pointant vers 'users.id'.
 */
@Entity
@Table(name = "contract_evaluations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String contractTitle;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String contractText;

    @Column(nullable = false)
    private boolean isClassifiedValid; // true = VALIDE, false = FRAUDULEUX/HIGH_RISK

    private double riskScore; // Ex: 85.5 (Pourcentage de risque de fraude)

    @Column(columnDefinition = "TEXT")
    private String detectedRisks; // Liste des expressions à risque détectées, séparées par virgule ou formattées

    @Column(columnDefinition = "TEXT")
    private String recommendations; // Suggestions de corrections

    @Column(nullable = false)
    private LocalDateTime evaluatedAt;

    // Côté propriétaire de la relation avec l'utilisateur Avocat (Chapitre 8)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lawyer_id", nullable = false)
    @JsonIgnore
    private User lawyer;
}
