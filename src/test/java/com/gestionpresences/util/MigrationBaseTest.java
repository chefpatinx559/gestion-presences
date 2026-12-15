package com.gestionpresences.util;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/** Une base creee par la version precedente est mise a niveau sans perte de donnees. */
class MigrationBaseTest {

    /** Schema de la version precedente : profil ADMIN, pas de colonne actif, enseignant obligatoire, classe facultative. */
    private static void creerAncienneBase(Statement st) throws SQLException {
        st.execute("CREATE TABLE utilisateur (id INTEGER PRIMARY KEY AUTOINCREMENT, login TEXT UNIQUE NOT NULL, "
                + "mot_de_passe TEXT NOT NULL, sel TEXT NOT NULL, nom TEXT NOT NULL, prenom TEXT NOT NULL, "
                + "profil TEXT NOT NULL, email TEXT, telephone TEXT)");
        st.execute("CREATE TABLE classe (id INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT UNIQUE NOT NULL, niveau TEXT)");
        st.execute("CREATE TABLE matiere (id INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT NOT NULL, code TEXT UNIQUE NOT NULL)");
        st.execute("CREATE TABLE etudiant (id INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT NOT NULL, prenom TEXT NOT NULL, "
                + "numero_matricule TEXT UNIQUE NOT NULL, classe_id INTEGER, FOREIGN KEY (classe_id) REFERENCES classe(id))");
        st.execute("CREATE TABLE classe_matiere (id INTEGER PRIMARY KEY AUTOINCREMENT, classe_id INTEGER NOT NULL, "
                + "matiere_id INTEGER NOT NULL, enseignant_id INTEGER NOT NULL, UNIQUE(classe_id, matiere_id))");
        st.execute("CREATE TABLE fiche_presence (id INTEGER PRIMARY KEY AUTOINCREMENT, date_heure TEXT NOT NULL, "
                + "enseignant_nom TEXT, enseignant_prenom TEXT, classe_nom TEXT, matiere_nom TEXT, validee INTEGER DEFAULT 1, "
                + "classe_matiere_id INTEGER, FOREIGN KEY (classe_matiere_id) REFERENCES classe_matiere(id))");
        st.execute("INSERT INTO utilisateur VALUES (1,'admin','h','s','A','B','ADMIN',NULL,NULL)");
        st.execute("INSERT INTO utilisateur VALUES (2,'prof','h','s','P','Q','ENSEIGNANT','p@x.ci','01')");
        st.execute("INSERT INTO classe VALUES (1,'L3','Licence 3')");
        st.execute("INSERT INTO matiere VALUES (1,'UML','UML-301')");
        st.execute("INSERT INTO classe_matiere VALUES (7,1,1,2)");
        st.execute("INSERT INTO fiche_presence VALUES (3,'2026-12-01 08:00:00','P','Q','L3','UML',1,7)");
    }

    private static int entier(Statement st, String sql) throws SQLException {
        try (ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    @Test
    void ancienneBaseMiseANiveau() throws Exception {
        Path fichier = Files.createTempFile("migration-", ".db");
        fichier.toFile().deleteOnExit();
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + fichier.toAbsolutePath());
             Statement st = conn.createStatement()) {
            creerAncienneBase(st);
            st.execute("INSERT INTO etudiant VALUES (1,'E','F','M1',1)");

            DatabaseManager.creerOuMigrer(conn);
            DatabaseManager.creerOuMigrer(conn); // relancer la migration ne change rien

            assertEquals(1, entier(st, "SELECT COUNT(*) FROM utilisateur WHERE profil='ADMINISTRATEUR'"));
            assertEquals(2, entier(st, "SELECT COUNT(*) FROM utilisateur WHERE actif=1"));
            assertEquals(2, entier(st, "SELECT enseignant_id FROM fiche_presence WHERE id=3"));
            // affectation conservee avec son id, la fiche pointe toujours dessus
            assertEquals(2, entier(st, "SELECT enseignant_id FROM classe_matiere WHERE id=7"));
            assertEquals(1, entier(st, "SELECT COUNT(*) FROM fiche_presence f JOIN classe_matiere cm ON f.classe_matiere_id=cm.id"));
            // nouvelles contraintes : enseignant facultatif, classe obligatoire
            st.execute("INSERT INTO matiere VALUES (2,'Java','JAVA-301')");
            assertDoesNotThrow(() -> st.execute("INSERT INTO classe_matiere (classe_id, matiere_id) VALUES (1, 2)"));
            assertThrows(SQLException.class, () -> st.execute("INSERT INTO etudiant (nom, prenom, numero_matricule) VALUES ('X','Y','M2')"));
            assertEquals(1, entier(st, "SELECT COUNT(*) FROM etudiant"));
            // les cles etrangeres sont toujours actives et coherentes
            assertEquals(1, entier(st, "PRAGMA foreign_keys"));
            try (ResultSet rs = st.executeQuery("PRAGMA foreign_key_check")) {
                assertFalse(rs.next());
            }
        }
    }

    @Test
    void etudiantsSansClasseConservesJusquARangement() throws Exception {
        Path fichier = Files.createTempFile("migration-", ".db");
        fichier.toFile().deleteOnExit();
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + fichier.toAbsolutePath());
             Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            creerAncienneBase(st);
            st.execute("INSERT INTO etudiant VALUES (1,'E','F','M1',NULL)");

            DatabaseManager.creerOuMigrer(conn);
            assertEquals(1, entier(st, "SELECT COUNT(*) FROM etudiant WHERE classe_id IS NULL"));

            // une fois l'etudiant range dans une classe, le demarrage suivant pose la contrainte
            st.execute("UPDATE etudiant SET classe_id=1");
            DatabaseManager.creerOuMigrer(conn);
            assertThrows(SQLException.class, () -> st.execute("UPDATE etudiant SET classe_id=NULL"));
        }
    }
}
