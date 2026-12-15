package com.gestionpresences.service;

/**
 * Connexion refusee. Le message est le meme que le login soit inconnu, le mot de passe faux
 * ou le compte desactive, pour ne pas indiquer quels logins existent.
 */
public class AuthentificationException extends MetierException {

    public static final String MESSAGE = "Identifiant ou mot de passe incorrect.";

    public AuthentificationException() {
        super(MESSAGE);
    }
}
