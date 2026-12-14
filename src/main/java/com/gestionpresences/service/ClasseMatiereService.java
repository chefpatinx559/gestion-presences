package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseMatiereDAO;
import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Classe;
import com.gestionpresences.model.ClasseMatiere;
import com.gestionpresences.model.Matiere;
import com.gestionpresences.model.Utilisateur;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ClasseMatiereService {

    private final ClasseMatiereDAO classeMatiereDAO;
    private final UtilisateurDAO utilisateurDAO;

    public ClasseMatiereService(ClasseMatiereDAO classeMatiereDAO, UtilisateurDAO utilisateurDAO) {
        this.classeMatiereDAO = classeMatiereDAO;
        this.utilisateurDAO = utilisateurDAO;
    }

    public void affecter(Long classeId, Long matiereId, Long enseignantId) {
        ClasseMatiere existing = classeMatiereDAO.findByClasseAndMatiere(classeId, matiereId);
        Utilisateur enseignant = utilisateurDAO.findById(enseignantId);

        if (existing != null) {
            existing.setEnseignant(enseignant);
            classeMatiereDAO.update(existing);
        } else {
            ClasseMatiere cm = new ClasseMatiere();
            cm.setClasseId(classeId);
            cm.setMatiereId(matiereId);
            cm.setEnseignantId(enseignantId);
            classeMatiereDAO.save(cm);
        }
    }

    public List<Classe> getClassesByEnseignant(Long enseignantId) {
        Map<Long, Classe> map = new LinkedHashMap<>();
        for (ClasseMatiere cm : classeMatiereDAO.findByEnseignant(enseignantId)) {
            map.putIfAbsent(cm.getClasse().getId(), cm.getClasse());
        }
        return new ArrayList<>(map.values());
    }

    public List<Matiere> getMatieresByEnseignantAndClasse(Long enseignantId, Long classeId) {
        return classeMatiereDAO.findByClasseAndEnseignant(classeId, enseignantId).stream()
                .map(ClasseMatiere::getMatiere)
                .collect(Collectors.toList());
    }

    public List<Matiere> getMatieresByClasse(Long classeId) {
        return classeMatiereDAO.findByClasseId(classeId).stream()
                .map(ClasseMatiere::getMatiere)
                .collect(Collectors.toList());
    }

    public ClasseMatiere findByClasseAndMatiere(Long classeId, Long matiereId) {
        return classeMatiereDAO.findByClasseAndMatiere(classeId, matiereId);
    }

    public void supprimerAffectation(Long id) {
        classeMatiereDAO.delete(id);
    }

    public List<ClasseMatiere> findAll() {
        return classeMatiereDAO.findAll();
    }

    public ClasseMatiere findById(Long id) {
        return classeMatiereDAO.findById(id);
    }
}
