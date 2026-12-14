package com.gestionpresences.service;

import com.gestionpresences.dao.EtudiantDAO;
import com.gestionpresences.model.Etudiant;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class EtudiantService {

    @Inject
    private EtudiantDAO etudiantDAO;

    @Transactional
    public void creerEtudiant(Etudiant e) {
        etudiantDAO.save(e);
    }

    @Transactional
    public void mettreAJour(Etudiant e) {
        etudiantDAO.update(e);
    }

    @Transactional
    public void supprimer(Long id) {
        Etudiant e = etudiantDAO.findById(id);
        if (e != null) {
            etudiantDAO.delete(e);
        }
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
