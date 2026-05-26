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
public class ContractAnalysisRequest {

    @NotBlank(message = "Le titre du contrat est obligatoire")
    private String contractTitle;

    @NotBlank(message = "Le contenu du contrat est obligatoire pour analyse")
    private String contractText;
}
