package com.juridique.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ===================================================================
 * CHAPITRE 1 : INTRODUCTION A SPRING BOOT
 * ===================================================================
 * L'annotation @SpringBootApplication est l'élément central du projet.
 * Elle combine trois annotations fondamentales :
 * 1. @Configuration : Déclare que cette classe contient des définitions de Beans.
 * 2. @EnableAutoConfiguration : Demande à Spring Boot de configurer automatiquement
 *    l'application en fonction des starters présents dans le pom.xml (Web, JPA, H2...).
 * 3. @ComponentScan : Indique à Spring de scanner tous les composants du package courant
 *    et ses sous-packages pour y découvrir et instancier les Controllers, Services,
 *    Repositories et autres classes annotées.
 */
@SpringBootApplication
public class PlatformApplication {

    public static void main(String[]joinKeys) {
        // Démarre l'application autonome grâce au serveur web Tomcat intégré (Chapitre 1 et 4)
        SpringApplication.run(PlatformApplication.class, joinKeys);
    }
}
