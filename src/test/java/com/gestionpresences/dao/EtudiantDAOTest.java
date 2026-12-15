package com.gestionpresences.dao;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.Etudiant;
import com.gestionpresences.testutil.TestDatabase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EtudiantDAOTest {

    private static EtudiantDAO etudiantDAO;
    private static ClasseDAO classeDAO;

    @BeforeAll
    static void setup() {
        TestDatabase.init();
        etudiantDAO = new EtudiantDAO();
        classeDAO = new ClasseDAO();
    }

    private static Etudiant etudiant(String prefixe) {
        Etudiant e = new Etudiant();
        e.setNom("Nom");
        e.setPrenom("Test");
        e.setNumeroMatricule(prefixe + System.nanoTime());
        return e;
    }

    @Test
    void etudiantReluAvecSaClasse() {
        Classe c = new Classe();
        c.setNom("Classe-" + System.nanoTime());
        classeDAO.save(c);
        Etudiant e = etudiant("AC-");
        e.setClasse(c);
        etudiantDAO.save(e);

        Etudiant relu = etudiantDAO.findById(e.getId());
        assertEquals(c.getId(), relu.getClasseId());
        assertEquals(c.getNom(), relu.getClasse().getNom());
    }

    @Test
    void baseRefuseUnEtudiantSansClasse() {
        // RG4 : la colonne classe_id est NOT NULL, meme si un ecran oubliait le controle
        assertThrows(DAOException.class, () -> etudiantDAO.save(etudiant("SC-")));
    }
}
