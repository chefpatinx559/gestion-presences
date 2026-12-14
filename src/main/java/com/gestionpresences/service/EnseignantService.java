package com.gestionpresences.service;

import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.util.BCryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class EnseignantService {

    @Inject
    private UtilisateurDAO utilisateurDAO;

    @Transactional
    public void creerEnseignant(Enseignant e, String mdpEnClair) {
        e.setMotDePasse(BCryptUtil.hashPassword(mdpEnClair));
        utilisateurDAO.save(e);
    }

    @Transactional
    public void mettreAJour(Enseignant e) {
        utilisateurDAO.update(e);
    }

    @Transactional
    public void supprimer(Long id) {
        Utilisateur u = utilisateurDAO.findById(id);
        if (u != null) {
            utilisateurDAO.delete(u);
        }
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
