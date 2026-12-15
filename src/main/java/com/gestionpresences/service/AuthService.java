package com.gestionpresences.service;

import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.util.PasswordUtil;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO;

    public AuthService(UtilisateurDAO utilisateurDAO) {
        this.utilisateurDAO = utilisateurDAO;
    }

    /**
     * Authentifie un utilisateur (RG2).
     * @return l'utilisateur connecte, Administrateur ou Enseignant selon son profil
     * @throws AuthentificationException login inconnu, mot de passe faux ou compte desactive
     */
    public Utilisateur authentifier(String login, String motDePasse) {
        Utilisateur u = utilisateurDAO.findByLogin(login);
        if (u == null || !u.verifierMotDePasse(motDePasse)) throw new AuthentificationException();
        if (u instanceof Enseignant e && !e.isActif()) throw new AuthentificationException();

        // Mot de passe correct mais stocke avec l'ancien algorithme : on le re-hache en PBKDF2
        if (PasswordUtil.needsRehash(u.getMotDePasseHash())) {
            String sel = PasswordUtil.generateSalt();
            u.setSel(sel);
            u.setMotDePasseHash(PasswordUtil.hashPassword(motDePasse, sel));
            utilisateurDAO.update(u);
        }
        return u;
    }
}
