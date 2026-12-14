package com.gestionpresences.service;

import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.util.PasswordUtil;

import java.util.List;
import java.util.stream.Collectors;

public class EnseignantService {

    private final UtilisateurDAO utilisateurDAO;

    public EnseignantService(UtilisateurDAO utilisateurDAO) {
        this.utilisateurDAO = utilisateurDAO;
    }

    public void creerEnseignant(Enseignant e, String mdpEnClair) {
        String sel = PasswordUtil.generateSalt();
        e.setSel(sel);
        e.setMotDePasse(PasswordUtil.hashPassword(mdpEnClair, sel));
        utilisateurDAO.save(e);
    }

    public void mettreAJour(Enseignant e) {
        utilisateurDAO.update(e);
    }

    public void supprimer(Long id) {
        utilisateurDAO.delete(id);
    }

    public List<Enseignant> findAll() {
        return utilisateurDAO.findAllEnseignants().stream()
                .filter(u -> u instanceof Enseignant)
                .map(u -> (Enseignant) u)
                .collect(Collectors.toList());
    }

    public Enseignant findById(Long id) {
        Utilisateur u = utilisateurDAO.findById(id);
        return (u instanceof Enseignant) ? (Enseignant) u : null;
    }
}
