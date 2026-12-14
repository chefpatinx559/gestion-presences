package com.gestionpresences.dao;

import com.gestionpresences.model.Etudiant;
import com.gestionpresences.testutil.TestDatabase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EtudiantDAOTest {

    private static EtudiantDAO etudiantDAO;

    @BeforeAll
    static void setup() {
        TestDatabase.init();
        etudiantDAO = new EtudiantDAO();
    }

    @Test
    void etudiantSansClasseNAPasDeClasseFantome() {
        Etudiant e = new Etudiant();
        e.setNom("SansClasse");
        e.setPrenom("Test");
        e.setNumeroMatricule("SC-" + System.nanoTime());
        etudiantDAO.save(e);

        Etudiant relu = etudiantDAO.findById(e.getId());
        assertNull(relu.getClasseId());
        assertNull(relu.getClasse());
    }
}
