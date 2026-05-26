package com.juridique.platform.controller;

import com.juridique.platform.config.RequiredRole;
import com.juridique.platform.dto.AppointmentRequest;
import com.juridique.platform.model.Appointment;
import com.juridique.platform.model.LawyerProfile;
import com.juridique.platform.model.LegalArticle;
import com.juridique.platform.model.Role;
import com.juridique.platform.model.User;
import com.juridique.platform.service.AppointmentService;
import com.juridique.platform.service.LawyerService;
import com.juridique.platform.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 5 : API RESTFUL & CONTROLLERS REST (CLIENT CONTROLLER)
 * ===================================================================
 * Ce contrôleur gère toutes les actions autorisées pour un utilisateur 
 * de rôle CLIENT.
 * 
 * Sécurisé par @RequiredRole(Role.CLIENT).
 */
@RestController
@RequestMapping("/api/client")
@RequiredRole(Role.CLIENT)
public class ClientController {

    private final LawyerService lawyerService;
    private final AppointmentService appointmentService;
    private final UserService userService;

    // Injection par constructeur (Chapitre 2)
    public ClientController(LawyerService lawyerService, 
                            AppointmentService appointmentService,
                            UserService userService) {
        this.lawyerService = lawyerService;
        this.appointmentService = appointmentService;
        this.userService = userService;
    }

    /**
     * Recherche des avocats par spécialité ou nom.
     * Accessible par : GET /api/client/lawyers?keyword=droit
     */
    @GetMapping("/lawyers")
    public ResponseEntity<List<LawyerProfile>> searchLawyers(@RequestParam(required = false) String keyword) {
        List<LawyerProfile> lawyers = lawyerService.searchLawyers(keyword);
        return new ResponseEntity<>(lawyers, HttpStatus.OK);
    }

    /**
     * Consulte le profil public complet d'un avocat spécifique.
     */
    @GetMapping("/lawyers/{id}")
    public ResponseEntity<LawyerProfile> getLawyerProfile(@PathVariable Long id) {
        LawyerProfile profile = lawyerService.getProfileById(id);
        return new ResponseEntity<>(profile, HttpStatus.OK);
    }

    /**
     * Demande un rendez-vous avec un avocat.
     * L'en-tête 'X-User-Id' est lu pour identifier le client connecté 
     * qui effectue la réservation.
     */
    @PostMapping("/appointments")
    public ResponseEntity<Appointment> bookAppointment(@RequestHeader("X-User-Id") Long clientId,
                                                        @Valid @RequestBody AppointmentRequest request) {
        User clientUser = userService.getUserById(clientId);
        Appointment appointment = appointmentService.createAppointment(clientUser, request);
        return new ResponseEntity<>(appointment, HttpStatus.CREATED);
    }

    /**
     * Liste tous les rendez-vous pris par le client connecté.
     */
    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> getMyAppointments(@RequestHeader("X-User-Id") Long clientId) {
        User clientUser = userService.getUserById(clientId);
        List<Appointment> appointments = appointmentService.getClientAppointments(clientUser);
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    /**
     * Consulte le flux complet d'articles juridiques rédigés par tous les avocats.
     */
    @GetMapping("/articles")
    public ResponseEntity<List<LegalArticle>> getLegalArticles() {
        List<LegalArticle> articles = lawyerService.getAllArticles();
        return new ResponseEntity<>(articles, HttpStatus.OK);
    }
}
