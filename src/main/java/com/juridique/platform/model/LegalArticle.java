package com.juridique.platform.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "legal_articles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LegalArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(nullable = false)
    private LocalDateTime publishedAt;

    // Côté propriétaire de la relation bidirectionnelle ManyToOne
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lawyer_profile_id", nullable = false)
    @JsonIgnore
    private LawyerProfile lawyerProfile;
}
