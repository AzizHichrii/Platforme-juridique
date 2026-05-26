package com.juridique.platform.dto;

import com.juridique.platform.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * ===================================================================
 * CHAPITRE 7 : VALIDATION DES DONNEES (DTO)
 * ===================================================================
 */
@Getter
@Setter
public class UserRegisterRequest {

    @NotBlank(message = "L'adresse email est obligatoire")
    @Email(message = "Format d'adresse email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 4, message = "Le mot de passe doit contenir au moins 4 caractères")
    private String password;

    @NotBlank(message = "Le nom complet est obligatoire")
    private String fullName;

    private String phone;

    @NotNull(message = "Le rôle de l'utilisateur est obligatoire")
    private Role role; // CLIENT ou LAWYER (Admin ne s'inscrit pas de lui-même)

    // Champs spécifiques au profil d'avocat (facultatifs à l'inscription, obligatoires si rôle = LAWYER)
    private String specialty;
    private String bio;
    private String officeAddress;
    private int experienceYears;
}
