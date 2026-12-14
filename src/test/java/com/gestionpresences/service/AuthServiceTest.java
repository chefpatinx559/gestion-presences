package com.gestionpresences.service;

import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Administrateur;
import com.gestionpresences.model.Profil;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.util.DatabaseManager;
import com.gestionpresences.util.PasswordUtil;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthServiceTest {

    private static AuthService authService;
    private static UtilisateurDAO utilisateurDAO;

    @BeforeAll
    static void setup() {
        DatabaseManager.getInstance().initDatabase();
        utilisateurDAO = new UtilisateurDAO();
        authService = new AuthService(utilisateurDAO);

        // Creer un utilisateur de test
        if (utilisateurDAO.findByLogin("testuser") == null) {
            String sel = PasswordUtil.generateSalt();
            Administrateur admin = new Administrateur();
            admin.setLogin("testuser");
            admin.setMotDePasse(PasswordUtil.hashPassword("testpass", sel));
            admin.setSel(sel);
            admin.setNom("Test");
            admin.setPrenom("User");
            admin.setProfil(Profil.ADMIN);
            utilisateurDAO.save(admin);
        }
    }

    @Test
    @Order(1)
    void testAuthentifierSuccess() {
        Utilisateur u = authService.authentifier("testuser", "testpass");
        assertNotNull(u);
        assertEquals("testuser", u.getLogin());
    }

    @Test
    @Order(2)
    void testAuthentifierWrongPassword() {
        Utilisateur u = authService.authentifier("testuser", "wrongpass");
        assertNull(u);
    }

    @Test
    @Order(3)
    void testAuthentifierUnknownUser() {
        Utilisateur u = authService.authentifier("inconnu", "testpass");
        assertNull(u);
    }

    @AfterAll
    static void cleanup() {
        Utilisateur u = utilisateurDAO.findByLogin("testuser");
        if (u != null) utilisateurDAO.delete(u.getId());
    }
}
