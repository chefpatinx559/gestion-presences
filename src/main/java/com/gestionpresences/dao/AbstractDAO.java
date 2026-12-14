// src/main/java/com/gestionpresences/dao/AbstractDAO.java
package com.gestionpresences.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

public abstract class AbstractDAO<T> {

    @PersistenceContext(unitName = "gestionPresencesPU")
    protected EntityManager em;

    public void save(T entity) {
        em.persist(entity);
    }

    public T update(T entity) {
        return em.merge(entity);
    }

    public void delete(T entity) {
        em.remove(em.merge(entity));
    }

    public T findById(Class<T> clazz, Long id) {
        return em.find(clazz, id);
    }

    public List<T> findAll(Class<T> clazz) {
        return em.createQuery("SELECT e FROM " + clazz.getSimpleName() + " e", clazz).getResultList();
    }
}
