package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseMatiereDAO;
import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.util.PasswordUtil;

import java.util.List;

public class EnseignantService {

    private final UtilisateurDAO utilisateurDAO;
    private final ClasseMatiereDAO classeMatiereDAO;

    public EnseignantService(UtilisateurDAO utilisateurDAO, ClasseMatiereDAO classeMatiereDAO) {
        this.utilisateurDAO = utilisateurDAO;
        this.classeMatiereDAO = classeMatiereDAO;
    }

    /** H6 : l'administrateur cree le compte de connexion de l'enseignant. */
    public void creerEnseignant(Enseignant e, String mdpEnClair) {
        valider(e);
        Validation.obligatoire(mdpEnClair, "Mot de passe");
        String sel = PasswordUtil.generateSalt();
        e.setSel(sel);
        e.setMotDePasseHash(PasswordUtil.hashPassword(mdpEnClair, sel));
        e.setActif(true);
        utilisateurDAO.save(e);
    }

    public void mettreAJour(Enseignant e) {
        valider(e);
        utilisateurDAO.update(e);
    }

    /**
     * Suppression logique (attribut actif du diagramme de classes) : le compte est desactive,
     * l'enseignant ne peut plus se connecter et disparait des listes. Ses affectations restent
     * definies mais sans enseignant (a designer) ; ses fiches de presence sont conservees (RG13, H2).
     * @return le nombre d'affectations liberees
     */
    public int supprimer(Long id) {
        Enseignant e = findById(id);
        if (e == null) throw new MetierException("Enseignant introuvable.");
        int liberees = classeMatiereDAO.retirerEnseignant(id);
        e.setActif(false);
        utilisateurDAO.update(e);
        return liberees;
    }

    /** Nombre de matieres que l'enseignant assure (affiche avant la suppression). */
    public int nombreAffectations(Long id) {
        return classeMatiereDAO.countByEnseignant(id);
    }

    /** Enseignants actifs (listerActifs du diagramme de sequence d'affectation). */
    public List<Enseignant> findAll() {
        return utilisateurDAO.findEnseignantsActifs();
    }

    public Enseignant findById(Long id) {
        Utilisateur u = utilisateurDAO.findById(id);
        return (u instanceof Enseignant e) ? e : null;
    }

    private void valider(Enseignant e) {
        Validation.obligatoire(e.getLogin(), "Login");
        Validation.obligatoire(e.getNom(), "Nom");
        Validation.obligatoire(e.getPrenom(), "Prénom");
        Utilisateur existant = utilisateurDAO.findByLogin(e.getLogin());
        if (existant != null && Validation.estUnAutre(existant.getId(), e.getId())) {
            boolean desactive = existant instanceof Enseignant ancien && !ancien.isActif();
            throw new MetierException("Le login \"" + e.getLogin() + "\" est déjà utilisé"
                    + (desactive ? " par un compte enseignant supprimé." : "."));
        }
    }
}
