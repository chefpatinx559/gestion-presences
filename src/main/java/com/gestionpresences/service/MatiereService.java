package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseMatiereDAO;
import com.gestionpresences.dao.MatiereDAO;
import com.gestionpresences.model.Matiere;

import java.util.List;

public class MatiereService {

    private final MatiereDAO matiereDAO;
    private final ClasseMatiereDAO classeMatiereDAO;

    public MatiereService(MatiereDAO matiereDAO, ClasseMatiereDAO classeMatiereDAO) {
        this.matiereDAO = matiereDAO;
        this.classeMatiereDAO = classeMatiereDAO;
    }

    public void creer(Matiere m) {
        valider(m);
        matiereDAO.save(m);
    }

    public void mettreAJour(Matiere m) {
        valider(m);
        matiereDAO.update(m);
    }

    public void supprimer(Long id) {
        int nbAffectations = classeMatiereDAO.countByMatiere(id);
        if (nbAffectations > 0) {
            throw new MetierException("Impossible de supprimer cette matière : elle est utilisée dans "
                    + nbAffectations + " affectation(s).\nSupprimez ces affectations d'abord.");
        }
        matiereDAO.delete(id);
    }

    public Matiere findById(Long id) {
        return matiereDAO.findById(id);
    }

    public List<Matiere> findAll() {
        return matiereDAO.findAll();
    }

    private void valider(Matiere m) {
        Validation.obligatoire(m.getNom(), "Nom");
        Validation.obligatoire(m.getCode(), "Code");
        Matiere existante = matiereDAO.findByCode(m.getCode());
        if (existante != null && Validation.estUnAutre(existante.getId(), m.getId())) {
            throw new MetierException("Le code \"" + m.getCode() + "\" est déjà utilisé par la matière "
                    + existante.getNom() + ".");
        }
    }
}
