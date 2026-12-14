package com.gestionpresences.service;

import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.util.BCryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class AuthService {

    @Inject
    private UtilisateurDAO utilisateurDAO;

    public Utilisateur authentifier(String login, String motDePasse) {
        Utilisateur u = utilisateurDAO.findByLogin(login);
        if (u == null) return null;
        if (!BCryptUtil.checkPassword(motDePasse, u.getMotDePasse())) return null;
        return u;
    }
}
