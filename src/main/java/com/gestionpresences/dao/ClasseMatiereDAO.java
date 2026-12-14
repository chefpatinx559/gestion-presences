package com.gestionpresences.dao;

import com.gestionpresences.model.ClasseMatiere;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ClasseMatiereDAO extends AbstractDAO<ClasseMatiere> {

    public ClasseMatiere findByClasseAndMatiere(Long classeId, Long matiereId) {
        List<ClasseMatiere> results = em.createQuery(
                "SELECT cm FROM ClasseMatiere cm JOIN FETCH cm.classe JOIN FETCH cm.matiere JOIN FETCH cm.enseignant WHERE cm.classe.id = :classeId AND cm.matiere.id = :matiereId",
                ClasseMatiere.class)
                .setParameter("classeId", classeId)
                .setParameter("matiereId", matiereId)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public List<ClasseMatiere> findByEnseignant(Long enseignantId) {
        return em.createQuery(
                "SELECT cm FROM ClasseMatiere cm JOIN FETCH cm.classe JOIN FETCH cm.matiere JOIN FETCH cm.enseignant WHERE cm.enseignant.id = :enseignantId", ClasseMatiere.class)
                .setParameter("enseignantId", enseignantId)
                .getResultList();
    }

    public List<ClasseMatiere> findByClasseAndEnseignant(Long classeId, Long enseignantId) {
        return em.createQuery(
                "SELECT cm FROM ClasseMatiere cm JOIN FETCH cm.classe JOIN FETCH cm.matiere JOIN FETCH cm.enseignant WHERE cm.classe.id = :classeId AND cm.enseignant.id = :enseignantId",
                ClasseMatiere.class)
                .setParameter("classeId", classeId)
                .setParameter("enseignantId", enseignantId)
                .getResultList();
    }

    public List<ClasseMatiere> findByClasseId(Long classeId) {
        return em.createQuery(
                "SELECT cm FROM ClasseMatiere cm JOIN FETCH cm.classe JOIN FETCH cm.matiere JOIN FETCH cm.enseignant WHERE cm.classe.id = :classeId", ClasseMatiere.class)
                .setParameter("classeId", classeId)
                .getResultList();
    }

    public ClasseMatiere findById(Long id) {
        return findById(ClasseMatiere.class, id);
    }

    public List<ClasseMatiere> findAll() {
        return em.createQuery(
                "SELECT cm FROM ClasseMatiere cm JOIN FETCH cm.classe JOIN FETCH cm.matiere JOIN FETCH cm.enseignant", ClasseMatiere.class)
                .getResultList();
    }
}
