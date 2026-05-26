package com.juridique.platform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ===================================================================
 * CHAPITRE 3 : CONFIGURATIONS DE L'APPLICATION
 * ===================================================================
 * Classe annotée avec @Configuration pour définir des éléments de 
 * configuration personnalisés au sein de l'application Spring Boot.
 * 
 * Elle configure :
 * 1. L'enregistrement de notre intercepteur personnalisé AuthInterceptor.
 * 2. La configuration globale du CORS (Cross-Origin Resource Sharing)
 *    pour permettre à un futur frontend de requêter cette API librement.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    // Injection par constructeur (Chapitre 2) du composant d'interception
    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Enregistre l'intercepteur de sécurité pour tous les chemins sauf les endpoints publics
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/**"); // Inscription/Connexion sont publiques
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Autorise toutes les requêtes provenant de n'importe quelle origine (très utile pour le dev frontend !)
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
