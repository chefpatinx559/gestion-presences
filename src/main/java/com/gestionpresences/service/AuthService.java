package com.gestionpresences.service;

import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.util.PasswordUtil;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO;

    public AuthService(UtilisateurDAO utilisateurDAO) {
        this.utilisateurDAO = utilisateurDAO;
    }

    public Utilisateur authentifier(String login, String motDePasse) {
        Utilisateur u = utilisateurDAO.findByLogin(login);
        if (u == null) return null;
        if (!PasswordUtil.checkPassword(motDePasse, u.getMotDePasse(), u.getSel())) return null;
        return u;
    }
}
