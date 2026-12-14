package com.gestionpresences.service;

final class Validation {

    private Validation() {}

    static void obligatoire(String valeur, String nomChamp) {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new MetierException("Le champ \"" + nomChamp + "\" est obligatoire.");
        }
    }

    /** Vrai si l'element trouve en base est un autre que celui qu'on enregistre. */
    static boolean estUnAutre(Long idTrouve, Long idCourant) {
        return idTrouve != null && !idTrouve.equals(idCourant);
    }
}
