package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseDAO;
import com.gestionpresences.dao.ClasseMatiereDAO;
import com.gestionpresences.dao.MatiereDAO;
import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Classe;
import com.gestionpresences.model.ClasseMatiere;
import com.gestionpresences.model.Matiere;
import com.gestionpresences.model.Utilisateur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class ClasseMatiereService {

    @Inject
    private ClasseMatiereDAO classeMatiereDAO;

    @Inject
    private ClasseDAO classeDAO;

    @Inject
    private MatiereDAO matiereDAO;

    @Inject
    private UtilisateurDAO utilisateurDAO;

    @Transactional
    public void affecter(Long classeId, Long matiereId, Long enseignantId) {
        ClasseMatiere existing = classeMatiereDAO.findByClasseAndMatiere(classeId, matiereId);
        Utilisateur enseignant = utilisateurDAO.findById(enseignantId);

        if (existing != null) {
            existing.setEnseignant(enseignant);
            classeMatiereDAO.update(existing);
        } else {
            Classe classe = classeDAO.findById(classeId);
            Matiere matiere = matiereDAO.findById(matiereId);
            ClasseMatiere cm = new ClasseMatiere();
            cm.setClasse(classe);
            cm.setMatiere(matiere);
            cm.setEnseignant(enseignant);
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

    @Transactional
    public void supprimerAffectation(Long id) {
        ClasseMatiere cm = classeMatiereDAO.findById(id);
        if (cm != null) {
            classeMatiereDAO.delete(cm);
        }
    }

    public List<ClasseMatiere> findAll() {
        return classeMatiereDAO.findAll();
    }

    public ClasseMatiere findById(Long id) {
        return classeMatiereDAO.findById(id);
    }
}
