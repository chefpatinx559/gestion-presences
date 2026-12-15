package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseMatiereDAO;
import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Classe;
import com.gestionpresences.model.ClasseMatiere;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Matiere;
import com.gestionpresences.model.Utilisateur;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Matieres des classes et designation de leur enseignant (F8, F9, RG5, RG6).
 * Une matiere est d'abord definie pour une classe, puis son enseignant est designe.
 */
public class ClasseMatiereService {

    private final ClasseMatiereDAO classeMatiereDAO;
    private final UtilisateurDAO utilisateurDAO;

    public ClasseMatiereService(ClasseMatiereDAO classeMatiereDAO, UtilisateurDAO utilisateurDAO) {
        this.classeMatiereDAO = classeMatiereDAO;
        this.utilisateurDAO = utilisateurDAO;
    }

    /** F8 : la matiere est enseignee dans la classe ; son enseignant sera designe ensuite. */
    public ClasseMatiere definirMatiere(Long classeId, Long matiereId) {
        if (classeId == null || matiereId == null) {
            throw new MetierException("Choisissez une classe et une matière.");
        }
        if (classeMatiereDAO.findByClasseAndMatiere(classeId, matiereId) != null) {
            throw new MetierException("Cette matière est déjà définie pour cette classe.\n"
                    + "Utilisez « Désigner l'enseignant » pour changer son enseignant.");
        }
        ClasseMatiere cm = new ClasseMatiere();
        cm.setClasseId(classeId);
        cm.setMatiereId(matiereId);
        classeMatiereDAO.save(cm);
        return cm;
    }

    /**
     * F9 : designe (ou remplace) l'enseignant d'une matiere deja definie dans la classe.
     * Le couple (classe, matiere) n'ayant qu'une ligne, il n'y a jamais deux enseignants (RG6).
     */
    public void designerEnseignant(Long classeId, Long matiereId, Long enseignantId) {
        ClasseMatiere cm = classeMatiereDAO.findByClasseAndMatiere(classeId, matiereId);
        if (cm == null) {
            throw new MetierException("Cette matière n'est pas enseignée dans cette classe.\n"
                    + "Définissez d'abord la matière pour la classe.");
        }
        verifierEnseignantActif(enseignantId);
        classeMatiereDAO.mettreAJourEnseignant(cm.getId(), enseignantId);
    }

    /** Definit la matiere si besoin puis designe l'enseignant (F8 + F9 en une fois, jeu de donnees et tests). */
    public void affecter(Long classeId, Long matiereId, Long enseignantId) {
        if (classeMatiereDAO.findByClasseAndMatiere(classeId, matiereId) == null) {
            definirMatiere(classeId, matiereId);
        }
        designerEnseignant(classeId, matiereId, enseignantId);
    }

    private void verifierEnseignantActif(Long enseignantId) {
        Utilisateur u = enseignantId == null ? null : utilisateurDAO.findById(enseignantId);
        if (!(u instanceof Enseignant e) || !e.isActif()) {
            throw new MetierException("Choisissez un enseignant dont le compte est actif.");
        }
    }

    /** Classes ou l'enseignant a au moins une matiere (RG8). */
    public List<Classe> getClassesByEnseignant(Long enseignantId) {
        Map<Long, Classe> map = new LinkedHashMap<>();
        for (ClasseMatiere cm : classeMatiereDAO.findByEnseignant(enseignantId)) {
            map.putIfAbsent(cm.getClasse().getId(), cm.getClasse());
        }
        return new ArrayList<>(map.values());
    }

    /** Matieres de la classe attribuees a cet enseignant (RG8). */
    public List<Matiere> getMatieresByEnseignantAndClasse(Long enseignantId, Long classeId) {
        return classeMatiereDAO.findByClasseAndEnseignant(classeId, enseignantId).stream()
                .map(ClasseMatiere::getMatiere)
                .toList();
    }

    public List<Matiere> getMatieresByClasse(Long classeId) {
        return classeMatiereDAO.findByClasseId(classeId).stream()
                .map(ClasseMatiere::getMatiere)
                .toList();
    }

    public ClasseMatiere findByClasseAndMatiere(Long classeId, Long matiereId) {
        return classeMatiereDAO.findByClasseAndMatiere(classeId, matiereId);
    }

    /** Retire la matiere de la classe. Les fiches deja faites sont conservees (RG13). */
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
