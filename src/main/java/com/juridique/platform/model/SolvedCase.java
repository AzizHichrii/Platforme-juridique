package com.juridique.platform.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "solved_cases")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolvedCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String outcome; // Ex: "GAGNÉ", "ACCORD À L'AMIABLE", "CLASSÉ"

    private LocalDate resolvedDate;

    // Côté propriétaire de la relation bidirectionnelle ManyToOne
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lawyer_profile_id", nullable = false)
    @JsonIgnore
    private LawyerProfile lawyerProfile;
}
