package com.juridique.platform.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * ===================================================================
 * CHAPITRE 8 : RELATIONS MANY-TO-ONE DE DIRECTION COMMUNE
 * ===================================================================
 * Représente un rendez-vous (rendez-vous) entre un utilisateur client 
 * et un utilisateur avocat.
 * 
 * Relations JPA démontrées ici :
 * - Double @ManyToOne(fetch = FetchType.EAGER) :
 *   - Associe un rendez-vous à un client (User) via la FK 'client_id'.
 *   - Associe également un rendez-vous à un avocat (User) via la FK 'lawyer_id'.
 *   - L'utilisation de FetchType.EAGER (Chargement immédiat - Slide 25-29) est 
 *     adaptée car chaque fois qu'on consulte un rendez-vous, on souhaite 
 *     toujours avoir instantanément les informations d'identité du client 
 *     et de l'avocat associés.
 */
@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime appointmentDate;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String status; // Ex: "PENDING", "CONFIRMED", "CANCELLED"

    // Côté propriétaire de la relation avec l'utilisateur Client
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    // Côté propriétaire de la relation avec l'utilisateur Avocat
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lawyer_id", nullable = false)
    private User lawyer;
}
