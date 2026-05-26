package com.juridique.platform.config;

import com.juridique.platform.model.*;
import com.juridique.platform.repository.*;
import com.juridique.platform.service.ContractPredictionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ===================================================================
 * CHAPITRE 1, 2 & 8 : DEMARRAGE, INJECTION ET SEED DATA (COMMANDLINERUNNER)
 * ===================================================================
 * Ce composant implémente CommandLineRunner, ce qui signifie que Spring
 * va automatiquement exécuter sa méthode run() juste après le démarrage complet
 * de l'application (Chapitre 1).
 * 
 * Il utilise l'injection par constructeur (Chapitre 2) pour peupler
 * notre base de données H2 de test en mémoire (Chapitre 6) avec des 
 * relations JPA complètes (Chapitre 8).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final ContractPredictionService predictionService;

    // Injection par constructeur (Chapitre 2)
    public DataInitializer(UserRepository userRepository, 
                           AppointmentRepository appointmentRepository,
                           ContractPredictionService predictionService) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.predictionService = predictionService;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return; // Si la base est déjà peuplée, on ne fait rien
        }

        System.out.println("====== SEEDING DATABASE WITH PEDAGOGICAL TEST DATA ======");

        // 1. AJOUT DE L'ADMINISTRATEUR (Chapitre 6)
        User admin = User.builder()
                .email("admin@juridique.com")
                .password("admin123")
                .fullName("Administrateur Plateforme")
                .phone("+216 71 000 000")
                .role(Role.ADMIN)
                .createdAt(LocalDateTime.now())
                .build();
        userRepository.save(admin);

        // 2. AJOUT DES AVOCATS (Avec profils associés OneToOne - Chapitre 8)
        User lawyerSophie = User.builder()
                .email("sophie.lawyer@juridique.com")
                .password("lawyer123")
                .fullName("Maître Sophie Martin")
                .phone("+216 98 123 456")
                .role(Role.LAWYER)
                .createdAt(LocalDateTime.now().minusDays(30))
                .build();

        LawyerProfile profileSophie = LawyerProfile.builder()
                .specialty("Droit des Affaires & Commercial")
                .bio("Experte en droit des sociétés et contrats de franchise. Plus de 12 ans d'expérience. Diplômée de la faculté des sciences juridiques de Tunis.")
                .officeAddress("Rue du Lac Windermere, Les Berges du Lac 1, Tunis")
                .experienceYears(12)
                .build();
        
        lawyerSophie.setLawyerProfile(profileSophie); // Lie le profil (1-1)
        User savedSophie = userRepository.save(lawyerSophie);

        User lawyerMarc = User.builder()
                .email("marc.lawyer@juridique.com")
                .password("lawyer123")
                .fullName("Maître Marc Bernard")
                .phone("+216 22 987 654")
                .role(Role.LAWYER)
                .createdAt(LocalDateTime.now().minusDays(15))
                .build();

        LawyerProfile profileMarc = LawyerProfile.builder()
                .specialty("Droit de la Famille & Successions")
                .bio("Cabinet spécialisé dans le divorce, la garde d'enfants conjointe et le règlement des successions complexes. Approche humaine et rigoureuse.")
                .officeAddress("Avenue Hédi Nouira, Ennasr 2, Ariana")
                .experienceYears(8)
                .build();

        lawyerMarc.setLawyerProfile(profileMarc); // Lie le profil (1-1)
        User savedMarc = userRepository.save(lawyerMarc);

        // 3. AJOUT DES CLIENTS
        User clientJean = User.builder()
                .email("jean.client@gmail.com")
                .password("client123")
                .fullName("Jean Dupont")
                .phone("+216 55 333 444")
                .role(Role.CLIENT)
                .createdAt(LocalDateTime.now().minusDays(20))
                .build();
        User savedJean = userRepository.save(clientJean);

        User clientLucie = User.builder()
                .email("lucie.client@gmail.com")
                .password("client123")
                .fullName("Lucie Bertrand")
                .phone("+216 44 666 777")
                .role(Role.CLIENT)
                .createdAt(LocalDateTime.now().minusDays(10))
                .build();
        User savedLucie = userRepository.save(clientLucie);

        // 4. PUBLICATION DES CAS RESOLUS POUR SOPHIE (Relation OneToMany/ManyToOne - Chapitre 8)
        SolvedCase caseSophie1 = SolvedCase.builder()
                .title("Litige Franchise Nationale")
                .description("Résolution d'un litige d'exclusivité territoriale entre deux franchises. Récupération de 150 000 DT de dommages-intérêts.")
                .outcome("GAGNÉ (Décision Tribunal de Commerce)")
                .resolvedDate(LocalDate.now().minusMonths(2))
                .build();
        savedSophie.getLawyerProfile().addSolvedCase(caseSophie1);

        SolvedCase caseSophie2 = SolvedCase.builder()
                .title("Fusion Acquisition Groupe Agro")
                .description("Accompagnement de la fusion entre deux groupes industriels tunisiens. Rédaction des conventions de cession.")
                .outcome("RÉUSSI (Accord Final Signé)")
                .resolvedDate(LocalDate.now().minusMonths(1))
                .build();
        savedSophie.getLawyerProfile().addSolvedCase(caseSophie2);

        // 5. PUBLICATION D'UN CAS POUR MARC (OneToMany)
        SolvedCase caseMarc1 = SolvedCase.builder()
                .title("Obtention Garde Partagée")
                .description("Médiation parentale réussie pour l'instauration d'une garde alternée équitable dans un contexte conflictuel.")
                .outcome("ACCORD À L'AMIABLE homologué par le juge")
                .resolvedDate(LocalDate.now().minusWeeks(3))
                .build();
        savedMarc.getLawyerProfile().addSolvedCase(caseMarc1);

        // 6. PUBLICATION DES ARTICLES POUR SOPHIE (OneToMany)
        LegalArticle articleSophie1 = LegalArticle.builder()
                .title("Les pièges des contrats de franchise commerciale")
                .content("La franchise est un excellent vecteur de développement. Néanmoins, lors de la rédaction du contrat, le franchisé doit être vigilant quant à plusieurs points cruciaux : l'exclusivité d'approvisionnement, la clause de non-concurrence post-contractuelle et l'étendue de l'assistance technique. Assurez-vous d'avoir négocié une clause d'exclusivité territoriale claire pour vous protéger des ouvertures concurrentes du même réseau.")
                .publishedAt(LocalDateTime.now().minusDays(10))
                .build();
        savedSophie.getLawyerProfile().addArticle(articleSophie1);

        LegalArticle articleSophie2 = LegalArticle.builder()
                .title("Pourquoi insérer une clause de Force Majeure dans vos contrats ?")
                .content("La force majeure permet de suspendre ou mettre fin aux obligations contractuelles en cas d'événement imprévisible, irrésistible et extérieur (ex: catastrophes naturelles, épidémies, restrictions gouvernementales). Sans cette clause, vous pourriez être tenu pour responsable en cas de défaut d'exécution indépendant de votre volonté. Elle constitue une assurance juridique indispensable.")
                .publishedAt(LocalDateTime.now().minusDays(5))
                .build();
        savedSophie.getLawyerProfile().addArticle(articleSophie2);

        // 7. PUBLICATION DES ARTICLES POUR MARC (OneToMany)
        LegalArticle articleMarc1 = LegalArticle.builder()
                .title("La procédure de divorce par consentement mutuel")
                .content("Plus rapide et moins coûteuse, cette procédure exige néanmoins un accord total des époux sur toutes les conséquences de la rupture (garde des enfants, pension alimentaire, partage des biens). Les époux rédigent une convention assistés chacun par leur avocat, convention ensuite homologuée ou enregistrée. C'est la voie privilégiée pour préserver l'intérêt familial.")
                .publishedAt(LocalDateTime.now().minusDays(8))
                .build();
        savedMarc.getLawyerProfile().addArticle(articleMarc1);

        // Enregistre les changements en cascade (grâce à CascadeType.ALL défini côté parent LawyerProfile)
        userRepository.save(savedSophie);
        userRepository.save(savedMarc);

        // 8. CRÉATION DES RENDEZ-VOUS (Relations ManyToOne multiples - Chapitre 8)
        
        // RDV 1 : Jean avec Sophie (En attente)
        Appointment rdv1 = Appointment.builder()
                .appointmentDate(LocalDateTime.now().plusDays(3).withHour(10).withMinute(0).withSecond(0))
                .description("Consultation initiale pour vérification d'un bail commercial.")
                .status("PENDING")
                .client(savedJean)
                .lawyer(savedSophie)
                .build();
        appointmentRepository.save(rdv1);

        // RDV 2 : Lucie avec Marc (Confirmé)
        Appointment rdv2 = Appointment.builder()
                .appointmentDate(LocalDateTime.now().plusDays(1).withHour(14).withMinute(30).withSecond(0))
                .description("Règlement de la succession de notre grand-père. Partage de patrimoine.")
                .status("CONFIRMED")
                .client(savedLucie)
                .lawyer(savedMarc)
                .build();
        appointmentRepository.save(rdv2);

        // RDV 3 : Jean avec Marc (Passé - Confirmé)
        Appointment rdv3 = Appointment.builder()
                .appointmentDate(LocalDateTime.now().minusWeeks(1).withHour(9).withMinute(0).withSecond(0))
                .description("Consultation garde des enfants.")
                .status("CONFIRMED")
                .client(savedJean)
                .lawyer(savedMarc)
                .build();
        appointmentRepository.save(rdv3);

        // 9. CRÉATION DE L'HISTORIQUE DE PRÉDICTIONS DE CONTRAT POUR SOPHIE
        // Analyse 1 : Contrat Valide
        String validContractText = "CONTRAT DE PRESTATION DE SERVICE\n" +
                "Entre d'une part Mr Jean et d'autre part Mme Sophie.\n" +
                "Il est convenu ce qui suit :\n" +
                "Clause 1 : Confidentialité absolue des documents.\n" +
                "Clause 2 : En cas de litige, la résolution des litiges se fera à l'amiable puis devant les tribunaux compétents.\n" +
                "Clause 3 : La loi applicable est la loi tunisienne.\n" +
                "Fait à Tunis, en double exemplaire.\n" +
                "Signatures des parties.";
        predictionService.evaluateContract("Contrat de Service Standard", validContractText, savedSophie);

        // Analyse 2 : Contrat Frauduleux
        String fraudContractText = "MEMORANDUM D'ACCORD D'INVESTISSEMENT RAPIDE\n" +
                "Vous allez réaliser un investissement hautement profitable.\n" +
                "Nous offrons un rendement garanti de 20% par mois, garanti 100% sans risque.\n" +
                "Pour participer, vous devez virer immédiatement l'intégralité de vos capitaux sur notre compte offshore situé à l'étranger.\n" +
                "Nous déclinons toute responsabilité en cas de perte et le client accepte qu'il n'y aura aucun remboursement possible.\n" +
                "Toute communication devra rester sous le secret absolu afin de bypasser les régulations bancaires locales.\n" +
                "Pas de facture émise pour cet accord confidentiel.";
        predictionService.evaluateContract("Investissement Crypto Miracle", fraudContractText, savedSophie);

        System.out.println("====== SEEDING COMPLETED SUCCESSFULLY ======");
    }
}
