package com.gestionpresences.service;

import com.gestionpresences.dao.MatiereDAO;
import com.gestionpresences.model.Matiere;

import java.util.List;

public class MatiereService {

    private final MatiereDAO matiereDAO;

    public MatiereService(MatiereDAO matiereDAO) {
        this.matiereDAO = matiereDAO;
    }

    public void creer(Matiere m) {
        matiereDAO.save(m);
    }

    public void mettreAJour(Matiere m) {
        matiereDAO.update(m);
    }

    public void supprimer(Long id) {
        matiereDAO.delete(id);
    }

    public Matiere findById(Long id) {
        return matiereDAO.findById(id);
    }

    public List<Matiere> findAll() {
        return matiereDAO.findAll();
    }
}
