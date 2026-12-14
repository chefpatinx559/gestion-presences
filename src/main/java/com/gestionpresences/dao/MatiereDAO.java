// src/main/java/com/gestionpresences/dao/MatiereDAO.java
package com.gestionpresences.dao;

import com.gestionpresences.model.Matiere;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class MatiereDAO extends AbstractDAO<Matiere> {

    public Matiere findByCode(String code) {
        List<Matiere> results = em.createQuery(
                "SELECT m FROM Matiere m WHERE m.code = :code", Matiere.class)
                .setParameter("code", code)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public Matiere findById(Long id) {
        return findById(Matiere.class, id);
    }

    public List<Matiere> findAll() {
        return findAll(Matiere.class);
    }
}
