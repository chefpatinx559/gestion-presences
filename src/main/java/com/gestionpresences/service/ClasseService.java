package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseDAO;
import com.gestionpresences.model.Classe;

import java.util.List;

public class ClasseService {

    private final ClasseDAO classeDAO;

    public ClasseService(ClasseDAO classeDAO) {
        this.classeDAO = classeDAO;
    }

    public void creer(Classe c) {
        classeDAO.save(c);
    }

    public void mettreAJour(Classe c) {
        classeDAO.update(c);
    }

    public void supprimer(Long id) {
        classeDAO.delete(id);
    }

    public Classe findById(Long id) {
        return classeDAO.findById(id);
    }

    public List<Classe> findAll() {
        return classeDAO.findAll();
    }
}
