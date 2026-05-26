package com.juridique.platform.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lawyer_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LawyerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String specialty;

    @Column(columnDefinition = "TEXT")
    private String bio;

    private String officeAddress;

    private int experienceYears;

    // Côté propriétaire de la relation bidirectionnelle OneToOne
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore // Évite les boucles infinies de sérialisation JSON
    private User user;

    // Relation bidirectionnelle OneToMany
    @OneToMany(mappedBy = "lawyerProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SolvedCase> solvedCases = new ArrayList<>();

    // Relation bidirectionnelle OneToMany
    @OneToMany(mappedBy = "lawyerProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LegalArticle> articles = new ArrayList<>();

    // Helper methods pour synchroniser les deux côtés des relations bidirectionnelles OneToMany
    public void addSolvedCase(SolvedCase solvedCase) {
        solvedCases.add(solvedCase);
        solvedCase.setLawyerProfile(this);
    }

    public void removeSolvedCase(SolvedCase solvedCase) {
        solvedCases.remove(solvedCase);
        solvedCase.setLawyerProfile(null);
    }

    public void addArticle(LegalArticle article) {
        articles.add(article);
        article.setLawyerProfile(this);
    }

    public void removeArticle(LegalArticle article) {
        articles.remove(article);
        article.setLawyerProfile(null);
    }
}
