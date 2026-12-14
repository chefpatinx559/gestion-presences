package com.gestionpresences.service;

/**
 * Erreur metier attendue (champ manquant, doublon, suppression impossible...).
 * Son message est destine a etre affiche tel quel a l'utilisateur.
 */
public class MetierException extends RuntimeException {

    public MetierException(String message) {
        super(message);
    }
}
