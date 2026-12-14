package com.gestionpresences.service;

import com.gestionpresences.dao.MatiereDAO;
import com.gestionpresences.model.Matiere;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class MatiereService {

    @Inject
    private MatiereDAO matiereDAO;

    @Transactional
    public void creer(Matiere m) {
        matiereDAO.save(m);
    }

    @Transactional
    public void mettreAJour(Matiere m) {
        matiereDAO.update(m);
    }

    @Transactional
    public void supprimer(Long id) {
        Matiere m = matiereDAO.findById(id);
        if (m != null) {
            matiereDAO.delete(m);
        }
    }

    public Matiere findById(Long id) {
        return matiereDAO.findById(id);
    }

    public List<Matiere> findAll() {
        return matiereDAO.findAll();
    }
}
