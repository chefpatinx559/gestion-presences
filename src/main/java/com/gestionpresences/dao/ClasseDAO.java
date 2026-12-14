// src/main/java/com/gestionpresences/dao/ClasseDAO.java
package com.gestionpresences.dao;

import com.gestionpresences.model.Classe;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ClasseDAO extends AbstractDAO<Classe> {

    public Classe findByNom(String nom) {
        List<Classe> results = em.createQuery(
                "SELECT c FROM Classe c WHERE c.nom = :nom", Classe.class)
                .setParameter("nom", nom)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public Classe findById(Long id) {
        return findById(Classe.class, id);
    }

    public List<Classe> findAll() {
        return findAll(Classe.class);
    }
}
