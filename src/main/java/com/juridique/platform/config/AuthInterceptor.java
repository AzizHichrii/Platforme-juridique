package com.juridique.platform.config;

import com.juridique.platform.exception.UnauthorizedException;
import com.juridique.platform.model.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import java.util.Arrays;

/**
 * ===================================================================
 * CHAPITRE 2 & 3 : INJECTION DE DEPENDANCE & INTERCEPTEURS (CONFIG)
 * ===================================================================
 * Ce composant d'interception est déclaré avec @Component afin de 
 * pouvoir être géré par Spring et injecté dans WebConfig.
 * 
 * Il intercepte chaque requête REST et vérifie si la méthode cible 
 * possède l'annotation @RequiredRole. Si oui, il vérifie l'en-tête HTTP 
 * 'X-User-Role' pour accorder ou refuser l'accès.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // H2 console et les requêtes d'options (CORS preflight) sont autorisées d'office
        if (request.getRequestURI().startsWith("/h2-console") || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            
            // Tente de récupérer l'annotation @RequiredRole sur la méthode ou sur la classe entière
            RequiredRole requiredRole = handlerMethod.getMethodAnnotation(RequiredRole.class);
            if (requiredRole == null) {
                requiredRole = handlerMethod.getBeanType().getAnnotation(RequiredRole.class);
            }

            // Si aucune annotation n'est présente, l'accès est public
            if (requiredRole == null) {
                return true;
            }

            // Extraction des rôles requis
            Role[] allowedRoles = requiredRole.value();

            // Récupération de l'en-tête X-User-Role (simule le token/session)
            String userRoleHeader = request.getHeader("X-User-Role");

            if (userRoleHeader == null || userRoleHeader.trim().isEmpty()) {
                throw new UnauthorizedException("Accès refusé : Authentification requise. Veuillez fournir l'en-tête 'X-User-Role'");
            }

            try {
                Role userRole = Role.valueOf(userRoleHeader.toUpperCase());
                
                // Vérifie si le rôle utilisateur fait partie des rôles autorisés
                boolean isAuthorized = Arrays.stream(allowedRoles)
                        .anyMatch(role -> role == userRole);

                if (!isAuthorized) {
                    throw new UnauthorizedException("Accès interdit : Votre rôle '" + userRole + "' ne vous donne pas accès à cette ressource. Rôles autorisés : " + Arrays.toString(allowedRoles));
                }

            } catch (IllegalArgumentException e) {
                throw new UnauthorizedException("Accès refusé : Rôle invalide fourni dans 'X-User-Role'. Rôles valides : ADMIN, CLIENT, LAWYER");
            }
        }

        return true;
    }
}
