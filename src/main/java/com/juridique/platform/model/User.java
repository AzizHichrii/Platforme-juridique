package com.juridique.platform.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String fullName;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Navigation logique bidirectionnelle vers le profil avocat
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private LawyerProfile lawyerProfile;

    // Helper method pour lier les deux côtés de la relation bidirectionnelle 1-1
    public void setLawyerProfile(LawyerProfile profile) {
        if (profile == null) {
            if (this.lawyerProfile != null) {
                this.lawyerProfile.setUser(null);
            }
        } else {
            profile.setUser(this);
        }
        this.lawyerProfile = profile;
    }
}
