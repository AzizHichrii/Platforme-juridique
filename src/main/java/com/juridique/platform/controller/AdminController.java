package com.juridique.platform.controller;

import com.juridique.platform.config.RequiredRole;
import com.juridique.platform.dto.UserRegisterRequest;
import com.juridique.platform.dto.UserUpdateDto;
import com.juridique.platform.model.Role;
import com.juridique.platform.model.User;
import com.juridique.platform.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ===================================================================
 * CHAPITRE 5 : API RESTFUL & CONTROLLERS REST (ADMIN CONTROLLER)
 * ===================================================================
 * Ce contrôleur gère les comptes (CRUD complet) et expose le tableau 
 * de bord statistique.
 * 
 * L'annotation personnalisée @RequiredRole(Role.ADMIN) garantit que 
 * seul un administrateur connecté (présence de l'en-tête HTTP 'X-User-Role: ADMIN')
 * peut interagir avec ces endpoints.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredRole(Role.ADMIN) // Applique le contrôle de rôle à tout le contrôleur
public class AdminController {

    private final UserService userService;

    // Injection par constructeur (Chapitre 2)
    public AdminController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Lit la liste complète des comptes de la plateforme.
     */
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    /**
     * Lit un compte spécifique.
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    /**
     * Crée un nouveau compte (CRUD - Create).
     */
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@Valid @RequestBody UserRegisterRequest registerRequest) {
        User createdUser = userService.createUser(registerRequest);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    /**
     * Modifie un compte existant (CRUD - Update).
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDto updateDto) {
        User updatedUser = userService.updateUser(id, updateDto);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    /**
     * Supprime un compte utilisateur (CRUD - Delete).
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Utilisateur supprimé avec succès.");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Récupère le tableau de bord des statistiques d'utilisation de la plateforme.
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = userService.getAdminDashboardStats();
        return new ResponseEntity<>(stats, HttpStatus.OK);
    }
}
