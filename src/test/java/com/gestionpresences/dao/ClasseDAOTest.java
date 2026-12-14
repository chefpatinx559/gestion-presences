package com.gestionpresences.dao;

import com.gestionpresences.model.Classe;
import com.gestionpresences.util.DatabaseManager;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ClasseDAOTest {

    private static ClasseDAO classeDAO;

    @BeforeAll
    static void setup() {
        // La base SQLite sera creee dans le repertoire courant (presences.db)
        DatabaseManager.getInstance().initDatabase();
        classeDAO = new ClasseDAO();
    }

    @Test
    @Order(1)
    void testSave() {
        Classe c = new Classe();
        c.setNom("Test Classe");
        c.setNiveau("Test Niveau");
        classeDAO.save(c);
        assertNotNull(c.getId());
    }

    @Test
    @Order(2)
    void testFindByNom() {
        Classe c = classeDAO.findByNom("Test Classe");
        assertNotNull(c);
        assertEquals("Test Classe", c.getNom());
        assertEquals("Test Niveau", c.getNiveau());
    }

    @Test
    @Order(3)
    void testFindById() {
        Classe c = classeDAO.findByNom("Test Classe");
        assertNotNull(c);
        Classe found = classeDAO.findById(c.getId());
        assertNotNull(found);
        assertEquals(c.getNom(), found.getNom());
    }

    @Test
    @Order(4)
    void testUpdate() {
        Classe c = classeDAO.findByNom("Test Classe");
        assertNotNull(c);
        c.setNom("Test Classe Modifiee");
        classeDAO.update(c);
        Classe updated = classeDAO.findById(c.getId());
        assertEquals("Test Classe Modifiee", updated.getNom());
    }

    @Test
    @Order(5)
    void testFindAll() {
        List<Classe> all = classeDAO.findAll();
        assertFalse(all.isEmpty());
    }

    @Test
    @Order(6)
    void testDelete() {
        Classe c = classeDAO.findByNom("Test Classe Modifiee");
        assertNotNull(c);
        classeDAO.delete(c.getId());
        assertNull(classeDAO.findById(c.getId()));
    }
}
