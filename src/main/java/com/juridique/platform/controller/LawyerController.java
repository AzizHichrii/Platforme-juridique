package com.juridique.platform.controller;

import com.juridique.platform.config.RequiredRole;
import com.juridique.platform.dto.ContractAnalysisRequest;
import com.juridique.platform.model.*;
import com.juridique.platform.service.AppointmentService;
import com.juridique.platform.service.ContractPredictionService;
import com.juridique.platform.service.LawyerService;
import com.juridique.platform.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 5 : API RESTFUL & CONTROLLERS REST (LAWYER CONTROLLER)
 * ===================================================================
 * Gère l'intégralité des actions autorisées pour un Avocat connecté.
 * 
 * Sécurisé par @RequiredRole(Role.LAWYER).
 */
@RestController
@RequestMapping("/api/lawyer")
@RequiredRole(Role.LAWYER)
public class LawyerController {

    private final LawyerService lawyerService;
    private final AppointmentService appointmentService;
    private final ContractPredictionService predictionService;
    private final UserService userService;

    // Injection par constructeur (Chapitre 2)
    public LawyerController(LawyerService lawyerService, 
                            AppointmentService appointmentService, 
                            ContractPredictionService predictionService,
                            UserService userService) {
        this.lawyerService = lawyerService;
        this.appointmentService = appointmentService;
        this.predictionService = predictionService;
        this.userService = userService;
    }

    /**
     * Récupère le profil avocat complet de l'utilisateur connecté.
     */
    @GetMapping("/profile")
    public ResponseEntity<LawyerProfile> getMyProfile(@RequestHeader("X-User-Id") Long lawyerId) {
        User lawyerUser = userService.getUserById(lawyerId);
        LawyerProfile profile = lawyerService.getProfileByUser(lawyerUser);
        return new ResponseEntity<>(profile, HttpStatus.OK);
    }

    /**
     * Publie un nouveau cas résolu (solved case) sur son profil public (Chapitre 8).
     */
    @PostMapping("/cases")
    public ResponseEntity<SolvedCase> publishSolvedCase(@RequestHeader("X-User-Id") Long lawyerId,
                                                        @Valid @RequestBody SolvedCase solvedCase) {
        User lawyerUser = userService.getUserById(lawyerId);
        SolvedCase publishedCase = lawyerService.publishSolvedCase(lawyerUser, solvedCase);
        return new ResponseEntity<>(publishedCase, HttpStatus.CREATED);
    }

    /**
     * Publie un nouvel article d'information juridique (Chapitre 8).
     */
    @PostMapping("/articles")
    public ResponseEntity<LegalArticle> publishArticle(@RequestHeader("X-User-Id") Long lawyerId,
                                                       @Valid @RequestBody LegalArticle article) {
        User lawyerUser = userService.getUserById(lawyerId);
        LegalArticle publishedArticle = lawyerService.publishArticle(lawyerUser, article);
        return new ResponseEntity<>(publishedArticle, HttpStatus.CREATED);
    }

    /**
     * Liste tous les rendez-vous reçus par l'avocat connecté.
     */
    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> getMyAppointments(@RequestHeader("X-User-Id") Long lawyerId) {
        User lawyerUser = userService.getUserById(lawyerId);
        List<Appointment> appointments = appointmentService.getLawyerAppointments(lawyerUser);
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    /**
     * Accepte (CONFIRMED) ou refuse (CANCELLED) un rendez-vous client.
     * Accessible par : PUT /api/lawyer/appointments/{id}/status?status=CONFIRMED
     */
    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<Appointment> updateAppointmentStatus(@RequestHeader("X-User-Id") Long lawyerId,
                                                                @PathVariable Long id,
                                                                @RequestParam String status) {
        User lawyerUser = userService.getUserById(lawyerId);
        Appointment updated = appointmentService.updateAppointmentStatus(lawyerUser, id, status);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    /**
     * Analyse un contrat grâce au modèle prédictif d'intelligence légale.
     * Détermine la validité vs fraude et sauvegarde le résultat dans son historique.
     */
    @PostMapping("/contracts/predict")
    public ResponseEntity<ContractEvaluation> predictContract(@RequestHeader("X-User-Id") Long lawyerId,
                                                              @Valid @RequestBody ContractAnalysisRequest request) {
        User lawyerUser = userService.getUserById(lawyerId);
        ContractEvaluation evaluation = predictionService.evaluateContract(
                request.getContractTitle(), 
                request.getContractText(), 
                lawyerUser
        );
        return new ResponseEntity<>(evaluation, HttpStatus.CREATED);
    }

    /**
     * Récupère l'historique de toutes les analyses contractuelles faites par l'avocat connecté.
     */
    @GetMapping("/contracts/history")
    public ResponseEntity<List<ContractEvaluation>> getContractHistory(@RequestHeader("X-User-Id") Long lawyerId) {
        List<ContractEvaluation> history = predictionService.getEvaluationsByLawyer(lawyerId);
        return new ResponseEntity<>(history, HttpStatus.OK);
    }
}
