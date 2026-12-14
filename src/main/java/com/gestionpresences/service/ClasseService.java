package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseDAO;
import com.gestionpresences.dao.ClasseMatiereDAO;
import com.gestionpresences.dao.EtudiantDAO;
import com.gestionpresences.model.Classe;

import java.util.List;

public class ClasseService {

    private final ClasseDAO classeDAO;
    private final EtudiantDAO etudiantDAO;
    private final ClasseMatiereDAO classeMatiereDAO;

    public ClasseService(ClasseDAO classeDAO, EtudiantDAO etudiantDAO, ClasseMatiereDAO classeMatiereDAO) {
        this.classeDAO = classeDAO;
        this.etudiantDAO = etudiantDAO;
        this.classeMatiereDAO = classeMatiereDAO;
    }

    public void creer(Classe c) {
        valider(c);
        classeDAO.save(c);
    }

    public void mettreAJour(Classe c) {
        valider(c);
        classeDAO.update(c);
    }

    public void supprimer(Long id) {
        int nbEtudiants = etudiantDAO.countByClasse(id);
        int nbAffectations = classeMatiereDAO.countByClasse(id);
        if (nbEtudiants > 0 || nbAffectations > 0) {
            throw new MetierException("Impossible de supprimer cette classe : elle contient "
                    + nbEtudiants + " étudiant(s) et " + nbAffectations + " affectation(s).\n"
                    + "Déplacez les étudiants et supprimez les affectations d'abord.");
        }
        classeDAO.delete(id);
    }

    public Classe findById(Long id) {
        return classeDAO.findById(id);
    }

    public List<Classe> findAll() {
        return classeDAO.findAll();
    }

    private void valider(Classe c) {
        Validation.obligatoire(c.getNom(), "Nom");
        Classe existante = classeDAO.findByNom(c.getNom());
        if (existante != null && Validation.estUnAutre(existante.getId(), c.getId())) {
            throw new MetierException("Une classe nommée \"" + c.getNom() + "\" existe déjà.");
        }
    }
}
