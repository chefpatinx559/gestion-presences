package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseDAO;
import com.gestionpresences.model.Classe;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class ClasseService {

    @Inject
    private ClasseDAO classeDAO;

    @Transactional
    public void creer(Classe c) {
        classeDAO.save(c);
    }

    @Transactional
    public void mettreAJour(Classe c) {
        classeDAO.update(c);
    }

    @Transactional
    public void supprimer(Long id) {
        Classe c = classeDAO.findById(id);
        if (c != null) {
            classeDAO.delete(c);
        }
    }

    public Classe findById(Long id) {
        return classeDAO.findById(id);
    }

    public List<Classe> findAll() {
        return classeDAO.findAll();
    }
}
