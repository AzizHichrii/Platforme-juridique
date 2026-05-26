package com.juridique.platform.controller;

import com.juridique.platform.dto.LoginRequest;
import com.juridique.platform.dto.UserRegisterRequest;
import com.juridique.platform.model.User;
import com.juridique.platform.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * ===================================================================
 * CHAPITRE 5 : API RESTFUL & CONTROLLERS REST (@RestController)
 * ===================================================================
 * Déclaré comme un contrôleur d'API REST. Les valeurs de retour sont 
 * automatiquement sérialisées au format JSON et écrites dans le corps de 
 * la réponse HTTP grâce à l'annotation stéréotype @RestController.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    // Injection par constructeur du service (Chapitre 2)
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Endpoint public pour s'enregistrer.
     * Utilise @Valid (Chapitre 7) pour déclencher la validation automatique 
     * des données définies dans UserRegisterRequest.
     */
    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody UserRegisterRequest registerRequest) {
        User registeredUser = userService.register(registerRequest);
        return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
    }

    /**
     * Endpoint public pour se connecter.
     * En cas de succès, retourne les informations de l'utilisateur avec 
     * son rôle, ce qui permet au client REST de connaître son identité.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest loginRequest) {
        User authenticatedUser = userService.login(loginRequest);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Connexion réussie");
        response.put("id", authenticatedUser.getId());
        response.put("email", authenticatedUser.getEmail());
        response.put("fullName", authenticatedUser.getFullName());
        response.put("role", authenticatedUser.getRole());
        
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
