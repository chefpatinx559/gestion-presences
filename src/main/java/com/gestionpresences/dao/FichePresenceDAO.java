// src/main/java/com/gestionpresences/dao/FichePresenceDAO.java
package com.gestionpresences.dao;

import com.gestionpresences.model.FichePresence;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class FichePresenceDAO extends AbstractDAO<FichePresence> {

    public List<FichePresence> findByClasseMatiere(Long classeMatiereId) {
        return em.createQuery(
                "SELECT f FROM FichePresence f WHERE f.classeMatiere.id = :cmId ORDER BY f.dateHeure DESC",
                FichePresence.class)
                .setParameter("cmId", classeMatiereId)
                .getResultList();
    }

    public List<FichePresence> findByEnseignant(Long enseignantId) {
        return em.createQuery(
                "SELECT f FROM FichePresence f WHERE f.classeMatiere.enseignant.id = :enseignantId ORDER BY f.dateHeure DESC",
                FichePresence.class)
                .setParameter("enseignantId", enseignantId)
                .getResultList();
    }

    public FichePresence findByIdWithLignes(Long ficheId) {
        List<FichePresence> results = em.createQuery(
                "SELECT DISTINCT f FROM FichePresence f LEFT JOIN FETCH f.lignesPresence WHERE f.id = :id",
                FichePresence.class)
                .setParameter("id", ficheId)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public FichePresence findById(Long id) {
        return findById(FichePresence.class, id);
    }

    public List<FichePresence> findAll() {
        return findAll(FichePresence.class);
    }
}
