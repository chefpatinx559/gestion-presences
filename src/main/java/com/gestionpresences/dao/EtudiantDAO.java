// src/main/java/com/gestionpresences/dao/EtudiantDAO.java
package com.gestionpresences.dao;

import com.gestionpresences.model.Etudiant;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class EtudiantDAO extends AbstractDAO<Etudiant> {

    public List<Etudiant> findByClasse(Long classeId) {
        return em.createQuery(
                "SELECT e FROM Etudiant e LEFT JOIN FETCH e.classe WHERE e.classe.id = :classeId ORDER BY e.nom, e.prenom", Etudiant.class)
                .setParameter("classeId", classeId)
                .getResultList();
    }

    public Etudiant findByMatricule(String matricule) {
        List<Etudiant> results = em.createQuery(
                "SELECT e FROM Etudiant e WHERE e.numeroMatricule = :matricule", Etudiant.class)
                .setParameter("matricule", matricule)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public Etudiant findById(Long id) {
        return findById(Etudiant.class, id);
    }

    public List<Etudiant> findAll() {
        return em.createQuery(
                "SELECT e FROM Etudiant e LEFT JOIN FETCH e.classe ORDER BY e.nom, e.prenom", Etudiant.class)
                .getResultList();
    }
}
