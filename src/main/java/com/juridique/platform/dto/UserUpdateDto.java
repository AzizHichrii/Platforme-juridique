package com.juridique.platform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * ===================================================================
 * CHAPITRE 7 : VALIDATION DES DONNEES (DTO)
 * ===================================================================
 */
@Getter
@Setter
public class UserUpdateDto {

    @NotBlank(message = "Le nom complet ne peut pas être vide")
    private String fullName;

    private String phone;

    // Champs pour les avocats
    private String specialty;
    private String bio;
    private String officeAddress;
    private int experienceYears;
}
