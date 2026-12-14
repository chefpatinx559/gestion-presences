// src/main/java/com/gestionpresences/dao/UtilisateurDAO.java
package com.gestionpresences.dao;

import com.gestionpresences.model.Profil;
import com.gestionpresences.model.Utilisateur;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class UtilisateurDAO extends AbstractDAO<Utilisateur> {

    public Utilisateur findByLogin(String login) {
        List<Utilisateur> results = em.createQuery(
                "SELECT u FROM Utilisateur u WHERE u.login = :login", Utilisateur.class)
                .setParameter("login", login)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public List<Utilisateur> findAllEnseignants() {
        return em.createQuery(
                "SELECT u FROM Utilisateur u WHERE u.profil = :profil", Utilisateur.class)
                .setParameter("profil", Profil.ENSEIGNANT)
                .getResultList();
    }

    public Utilisateur findById(Long id) {
        return findById(Utilisateur.class, id);
    }

    public List<Utilisateur> findAll() {
        return findAll(Utilisateur.class);
    }
}
