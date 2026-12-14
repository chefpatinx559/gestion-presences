package com.gestionpresences.service;

import com.gestionpresences.dao.EtudiantDAO;
import com.gestionpresences.model.Etudiant;

import java.util.List;

public class EtudiantService {

    private final EtudiantDAO etudiantDAO;

    public EtudiantService(EtudiantDAO etudiantDAO) {
        this.etudiantDAO = etudiantDAO;
    }

    public void creerEtudiant(Etudiant e) {
        etudiantDAO.save(e);
    }

    public void mettreAJour(Etudiant e) {
        etudiantDAO.update(e);
    }

    public void supprimer(Long id) {
        etudiantDAO.delete(id);
    }

    public List<Etudiant> getEtudiantsByClasse(Long classeId) {
        return etudiantDAO.findByClasse(classeId);
    }

    public List<Etudiant> findAll() {
        return etudiantDAO.findAll();
    }

    public Etudiant findById(Long id) {
        return etudiantDAO.findById(id);
    }
}
