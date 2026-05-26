package com.juridique.platform.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * ===================================================================
 * CHAPITRE 7 : VALIDATION DES DONNEES (DTO)
 * ===================================================================
 */
@Getter
@Setter
public class AppointmentRequest {

    @NotNull(message = "L'identifiant de l'avocat est obligatoire")
    private Long lawyerId;

    @NotNull(message = "La date du rendez-vous est obligatoire")
    @FutureOrPresent(message = "La date du rendez-vous doit être dans le présent ou le futur")
    private LocalDateTime appointmentDate;

    private String description;
}
