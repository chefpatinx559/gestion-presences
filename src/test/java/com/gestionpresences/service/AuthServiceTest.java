package com.gestionpresences.service;

import com.gestionpresences.dao.UtilisateurDAO;
import com.gestionpresences.model.Administrateur;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Profil;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.testutil.TestDatabase;
import com.gestionpresences.util.PasswordUtil;
import com.gestionpresences.util.PasswordUtilTest;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthServiceTest {

    private static AuthService authService;
    private static UtilisateurDAO utilisateurDAO;

    @BeforeAll
    static void setup() {
        TestDatabase.init();
        utilisateurDAO = new UtilisateurDAO();
        authService = new AuthService(utilisateurDAO);

        // Creer un utilisateur de test
        if (utilisateurDAO.findByLogin("testuser") == null) {
            String sel = PasswordUtil.generateSalt();
            Administrateur admin = new Administrateur();
            admin.setLogin("testuser");
            admin.setMotDePasseHash(PasswordUtil.hashPassword("testpass", sel));
            admin.setSel(sel);
            admin.setNom("Test");
            admin.setPrenom("User");
            utilisateurDAO.save(admin);
        }
    }

    @Test
    @Order(1)
    void testAuthentifierSuccess() {
        Utilisateur u = authService.authentifier("testuser", "testpass");
        assertNotNull(u);
        assertEquals("testuser", u.getLogin());
        assertEquals(Profil.ADMINISTRATEUR, u.getProfil());
    }

    @Test
    @Order(2)
    void testAuthentifierWrongPassword() {
        assertThrows(AuthentificationException.class, () -> authService.authentifier("testuser", "wrongpass"));
    }

    @Test
    @Order(3)
    void testAuthentifierUnknownUser() {
        AuthentificationException e = assertThrows(AuthentificationException.class,
                () -> authService.authentifier("inconnu", "testpass"));
        // meme message que pour un mauvais mot de passe
        assertEquals(AuthentificationException.MESSAGE, e.getMessage());
    }

    @Test
    @Order(4)
    void testAncienCompteSha256MigreEnPbkdf2() throws Exception {
        String sel = PasswordUtil.generateSalt();
        Administrateur ancien = new Administrateur();
        ancien.setLogin("ancien-compte");
        ancien.setMotDePasseHash(PasswordUtilTest.ancienSha256("secret", sel));
        ancien.setSel(sel);
        ancien.setNom("Ancien");
        ancien.setPrenom("Compte");
        utilisateurDAO.save(ancien);

        assertNotNull(authService.authentifier("ancien-compte", "secret"));

        Utilisateur relu = utilisateurDAO.findByLogin("ancien-compte");
        assertFalse(PasswordUtil.needsRehash(relu.getMotDePasseHash()));
        // le compte fonctionne toujours apres migration
        assertNotNull(authService.authentifier("ancien-compte", "secret"));
        assertThrows(AuthentificationException.class, () -> authService.authentifier("ancien-compte", "faux"));
        utilisateurDAO.delete(relu.getId());
    }

    @Test
    @Order(5)
    void testCompteEnseignantDesactiveRefuse() {
        Enseignant prof = new Enseignant();
        prof.setLogin("prof-desactive");
        prof.setNom("Ancien");
        prof.setPrenom("Prof");
        String sel = PasswordUtil.generateSalt();
        prof.setSel(sel);
        prof.setMotDePasseHash(PasswordUtil.hashPassword("secret", sel));
        utilisateurDAO.save(prof);
        assertInstanceOf(Enseignant.class, authService.authentifier("prof-desactive", "secret"));

        prof.setActif(false);
        utilisateurDAO.update(prof);
        assertThrows(AuthentificationException.class, () -> authService.authentifier("prof-desactive", "secret"));
        utilisateurDAO.delete(prof.getId());
    }

    @AfterAll
    static void cleanup() {
        Utilisateur u = utilisateurDAO.findByLogin("testuser");
        if (u != null) utilisateurDAO.delete(u.getId());
    }
}
