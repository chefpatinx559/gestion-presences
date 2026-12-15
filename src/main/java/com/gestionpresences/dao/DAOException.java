package com.gestionpresences.dao;

/**
 * Erreur d'acces a la base (SQL, contrainte violee, base indisponible).
 * Les DAO l'utilisent a la place de SQLException pour que les couches du dessus
 * n'aient pas a connaitre JDBC.
 */
public class DAOException extends RuntimeException {

    public DAOException(String message, Throwable cause) {
        super(message, cause);
    }

    public DAOException(Throwable cause) {
        super("Erreur d'accès à la base de données : " + cause.getMessage(), cause);
    }
}
