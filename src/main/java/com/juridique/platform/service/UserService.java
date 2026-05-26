package com.juridique.platform.service;

import com.juridique.platform.dto.LoginRequest;
import com.juridique.platform.dto.UserRegisterRequest;
import com.juridique.platform.dto.UserUpdateDto;
import com.juridique.platform.exception.ResourceNotFoundException;
import com.juridique.platform.model.LawyerProfile;
import com.juridique.platform.model.Role;
import com.juridique.platform.model.User;
import com.juridique.platform.repository.AppointmentRepository;
import com.juridique.platform.repository.ContractEvaluationRepository;
import com.juridique.platform.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ===================================================================
 * CHAPITRE 2 & 8 : INJECTION DE DEPENDANCE & TRANSACTIONS (JPA)
 * ===================================================================
 * Gère les comptes utilisateurs (Admin, Client, Avocat) et fournit les 
 * statistiques pour le tableau de bord d'administration.
 */
@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final ContractEvaluationRepository evaluationRepository;

    // Injection par constructeur de 3 dépôts (Repositories) - Chapitre 2
    public UserService(UserRepository userRepository, 
                       AppointmentRepository appointmentRepository,
                       ContractEvaluationRepository evaluationRepository) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.evaluationRepository = evaluationRepository;
    }

    /**
     * Authentifie un utilisateur lors de la connexion.
     */
    public User login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Adresse email ou mot de passe incorrect."));

        // Comparaison brute du mot de passe (simulé sans cryptage complexe pour rester simple)
        if (!user.getPassword().equals(loginRequest.getPassword())) {
            throw new IllegalArgumentException("Adresse email ou mot de passe incorrect.");
        }

        return user;
    }

    /**
     * Enregistre un nouvel utilisateur (Client ou Avocat).
     * Si l'utilisateur est un Avocat, initialise automatiquement son LawyerProfile associé (1-1).
     */
    public User register(UserRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Cette adresse email est déjà utilisée.");
        }

        // Création du compte utilisateur de base
        User user = User.builder()
                .email(request.getEmail())
                .password(request.getPassword())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(request.getRole())
                .createdAt(LocalDateTime.now())
                .build();

        // Si le rôle choisi est LAWYER, on crée et lie son profil (Relation OneToOne - Chapitre 8)
        if (request.getRole() == Role.LAWYER) {
            LawyerProfile profile = LawyerProfile.builder()
                    .specialty(request.getSpecialty() != null ? request.getSpecialty() : "Droit Général")
                    .bio(request.getBio() != null ? request.getBio() : "")
                    .officeAddress(request.getOfficeAddress() != null ? request.getOfficeAddress() : "")
                    .experienceYears(request.getExperienceYears())
                    .build();

            // Lie les deux côtés de la relation 1-1
            user.setLawyerProfile(profile);
        }

        return userRepository.save(user);
    }

    // ===================================================================
    // CRUD POUR L'ADMINISTRATEUR (CRUD comptes)
    // ===================================================================

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'id : " + id));
    }

    public User createUser(UserRegisterRequest dto) {
        return register(dto); // Réutilise la logique robuste de register
    }

    public User updateUser(Long id, UserUpdateDto dto) {
        User user = getUserById(id);
        
        user.setFullName(dto.getFullName());
        user.setPhone(dto.getPhone());

        // Si l'utilisateur est un avocat, on met aussi à jour son profil associé (JPA Relationship)
        if (user.getRole() == Role.LAWYER && user.getLawyerProfile() != null) {
            LawyerProfile profile = user.getLawyerProfile();
            if (dto.getSpecialty() != null) profile.setSpecialty(dto.getSpecialty());
            if (dto.getBio() != null) profile.setBio(dto.getBio());
            if (dto.getOfficeAddress() != null) profile.setOfficeAddress(dto.getOfficeAddress());
            if (dto.getExperienceYears() > 0) profile.setExperienceYears(dto.getExperienceYears());
        }

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user); // Grâce à CascadeType.ALL, le profil avocat sera supprimé
    }

    // ===================================================================
    // TABLEAU DE BORD STATISTIQUE (Pour l'Admin)
    // ===================================================================

    public Map<String, Object> getAdminDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalUsers = userRepository.count();
        long totalClients = userRepository.countByRole(Role.CLIENT);
        long totalLawyers = userRepository.countByRole(Role.LAWYER);
        long totalAppointments = appointmentRepository.count();
        long totalEvaluations = evaluationRepository.count();

        stats.put("totalUsers", totalUsers);
        stats.put("totalClients", totalClients);
        stats.put("totalLawyers", totalLawyers);
        stats.put("totalAppointments", totalAppointments);
        stats.put("totalEvaluations", totalEvaluations);
        
        // Liste récente des comptes créés
        stats.put("recentUsers", userRepository.findAll().stream().limit(5).toList());

        return stats;
    }
}
