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
        valider(e);
        etudiantDAO.save(e);
    }

    public void mettreAJour(Etudiant e) {
        valider(e);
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

    private void valider(Etudiant e) {
        Validation.obligatoire(e.getNom(), "Nom");
        Validation.obligatoire(e.getPrenom(), "Prénom");
        Validation.obligatoire(e.getNumeroMatricule(), "Matricule");
        // RG4 : un etudiant appartient a une et une seule classe (multiplicite 1 du diagramme de classes)
        if (e.getClasseId() == null) {
            throw new MetierException("Le champ \"Classe\" est obligatoire : un étudiant appartient à une classe.");
        }
        Etudiant existant = etudiantDAO.findByMatricule(e.getNumeroMatricule());
        if (existant != null && Validation.estUnAutre(existant.getId(), e.getId())) {
            throw new MetierException("Le matricule \"" + e.getNumeroMatricule() + "\" est déjà attribué à "
                    + existant.getNomComplet() + ".");
        }
    }
}
