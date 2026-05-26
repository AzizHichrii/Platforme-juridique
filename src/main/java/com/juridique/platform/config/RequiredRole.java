package com.juridique.platform.config;

import com.juridique.platform.model.Role;
import java.lang.annotation.*;

/**
 * ===================================================================
 * CHAPITRE 2 & 5 : ANNOTATIONS ET SECURITE REST
 * ===================================================================
 * Annotation personnalisée permettant de sécuriser les endpoints REST.
 * Elle s'applique au niveau des méthodes de contrôleur pour déclarer 
 * les rôles autorisés à y accéder.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiredRole {
    Role[] value();
}
