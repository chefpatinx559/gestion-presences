package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseMatiereDAO;
import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.util.PasswordUtil;

import java.util.List;
import java.util.stream.Collectors;

public class EnseignantService {

    private final UtilisateurDAO utilisateurDAO;
    private final ClasseMatiereDAO classeMatiereDAO;

    public EnseignantService(UtilisateurDAO utilisateurDAO, ClasseMatiereDAO classeMatiereDAO) {
        this.utilisateurDAO = utilisateurDAO;
        this.classeMatiereDAO = classeMatiereDAO;
    }

    public void creerEnseignant(Enseignant e, String mdpEnClair) {
        valider(e);
        Validation.obligatoire(mdpEnClair, "Mot de passe");
        String sel = PasswordUtil.generateSalt();
        e.setSel(sel);
        e.setMotDePasse(PasswordUtil.hashPassword(mdpEnClair, sel));
        utilisateurDAO.save(e);
    }

    public void mettreAJour(Enseignant e) {
        valider(e);
        utilisateurDAO.update(e);
    }

    public void supprimer(Long id) {
        int nbAffectations = classeMatiereDAO.countByEnseignant(id);
        if (nbAffectations > 0) {
            throw new MetierException("Impossible de supprimer cet enseignant : il a encore "
                    + nbAffectations + " affectation(s).\nReaffectez ou supprimez ces affectations d'abord.");
        }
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

    private void valider(Enseignant e) {
        Validation.obligatoire(e.getLogin(), "Login");
        Validation.obligatoire(e.getNom(), "Nom");
        Validation.obligatoire(e.getPrenom(), "Prenom");
        Utilisateur existant = utilisateurDAO.findByLogin(e.getLogin());
        if (existant != null && Validation.estUnAutre(existant.getId(), e.getId())) {
            throw new MetierException("Le login \"" + e.getLogin() + "\" est deja utilise.");
        }
    }
}
