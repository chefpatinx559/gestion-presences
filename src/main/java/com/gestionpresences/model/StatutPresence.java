package com.gestionpresences.model;

public enum StatutPresence {
    PRESENT("Présent"),
    ABSENT("Absent");

    private final String libelle;

    StatutPresence(String libelle) {
        this.libelle = libelle;
    }

    /** Texte affiche a l'utilisateur (tableaux, exports). */
    public String getLibelle() {
        return libelle;
    }
}
