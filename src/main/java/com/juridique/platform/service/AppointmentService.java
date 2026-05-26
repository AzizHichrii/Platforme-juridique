package com.juridique.platform.service;

import com.juridique.platform.dto.AppointmentRequest;
import com.juridique.platform.exception.ResourceNotFoundException;
import com.juridique.platform.exception.UnauthorizedException;
import com.juridique.platform.model.Appointment;
import com.juridique.platform.model.Role;
import com.juridique.platform.model.User;
import com.juridique.platform.repository.AppointmentRepository;
import com.juridique.platform.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 2 & 8 : LOGIQUE METIER ET VALIDATION DES RELATIONS EN DB
 * ===================================================================
 * Gère le cycle de vie des rendez-vous (prise de rendez-vous, confirmation, annulation).
 */
@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    // Injection par constructeur (Chapitre 2)
    public AppointmentService(AppointmentRepository appointmentRepository, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    /**
     * Crée un nouveau rendez-vous demandé par un client.
     */
    public Appointment createAppointment(User clientUser, AppointmentRequest request) {
        // Recherche l'avocat désigné
        User lawyerUser = userRepository.findById(request.getLawyerId())
                .orElseThrow(() -> new ResourceNotFoundException("Avocat introuvable avec l'id : " + request.getLawyerId()));

        // Validation métier : S'assure que le compte ciblé est bien celui d'un avocat
        if (lawyerUser.getRole() != Role.LAWYER) {
            throw new IllegalArgumentException("L'identifiant fourni ne correspond pas à un avocat.");
        }

        // Création du rendez-vous
        Appointment appointment = Appointment.builder()
                .appointmentDate(request.getAppointmentDate())
                .description(request.getDescription())
                .status("PENDING") // Par défaut, en attente de validation par l'avocat
                .client(clientUser) // Lie la relation ManyToOne Client
                .lawyer(lawyerUser) // Lie la relation ManyToOne Avocat
                .build();

        return appointmentRepository.save(appointment);
    }

    /**
     * Récupère la liste des rendez-vous pris par un client.
     */
    public List<Appointment> getClientAppointments(User clientUser) {
        return appointmentRepository.findByClientIdOrderByAppointmentDateDesc(clientUser.getId());
    }

    /**
     * Récupère la liste des rendez-vous reçus par un avocat.
     */
    public List<Appointment> getLawyerAppointments(User lawyerUser) {
        return appointmentRepository.findByLawyerIdOrderByAppointmentDateDesc(lawyerUser.getId());
    }

    /**
     * Met à jour le statut d'un rendez-vous (CONFIRMED ou CANCELLED).
     * Seul l'avocat concerné par le rendez-vous a l'autorisation de le valider ou de l'annuler.
     */
    public Appointment updateAppointmentStatus(User lawyerUser, Long appointmentId, String newStatus) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Rendez-vous introuvable avec l'id : " + appointmentId));

        // Contrôle de sécurité : L'avocat connecté doit être l'avocat désigné dans le rendez-vous
        if (!appointment.getLawyer().getId().equals(lawyerUser.getId())) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à modifier le statut de ce rendez-vous.");
        }

        // Validation du statut demandé
        String statusUpper = newStatus.toUpperCase();
        if (!statusUpper.equals("CONFIRMED") && !statusUpper.equals("CANCELLED")) {
            throw new IllegalArgumentException("Statut invalide. Rôles autorisés : CONFIRMED, CANCELLED");
        }

        appointment.setStatus(statusUpper);
        return appointmentRepository.save(appointment);
    }
}
