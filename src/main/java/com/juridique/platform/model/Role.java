package com.juridique.platform.model;


public enum Role {
    ADMIN,   // Gère les comptes (CRUD) et voit les statistiques
    CLIENT,  // Consulte les profils, contacte et prend rendez-vous
    LAWYER   // Gère son profil, publie des cas et articles, prend RDV et vérifie les contrats
}
