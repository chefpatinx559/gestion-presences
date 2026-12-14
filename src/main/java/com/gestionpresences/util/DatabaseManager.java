package com.gestionpresences.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    /** Propriete systeme permettant de choisir une autre base (ex : base de test). */
    public static final String DB_URL_PROPERTY = "gestionpresences.db.url";
    private static final String DEFAULT_DB_URL = "jdbc:sqlite:presences.db";

    private static DatabaseManager instance;
    private final String dbUrl;

    private DatabaseManager() {
        this.dbUrl = System.getProperty(DB_URL_PROPERTY, DEFAULT_DB_URL);
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public void initDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS utilisateur (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    login TEXT UNIQUE NOT NULL,
                    mot_de_passe TEXT NOT NULL,
                    sel TEXT NOT NULL,
                    nom TEXT NOT NULL,
                    prenom TEXT NOT NULL,
                    profil TEXT NOT NULL,
                    email TEXT,
                    telephone TEXT
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS classe (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom TEXT UNIQUE NOT NULL,
                    niveau TEXT
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS matiere (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom TEXT NOT NULL,
                    code TEXT UNIQUE NOT NULL
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS etudiant (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom TEXT NOT NULL,
                    prenom TEXT NOT NULL,
                    numero_matricule TEXT UNIQUE NOT NULL,
                    classe_id INTEGER,
                    FOREIGN KEY (classe_id) REFERENCES classe(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS classe_matiere (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    classe_id INTEGER NOT NULL,
                    matiere_id INTEGER NOT NULL,
                    enseignant_id INTEGER NOT NULL,
                    FOREIGN KEY (classe_id) REFERENCES classe(id),
                    FOREIGN KEY (matiere_id) REFERENCES matiere(id),
                    FOREIGN KEY (enseignant_id) REFERENCES utilisateur(id),
                    UNIQUE(classe_id, matiere_id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS fiche_presence (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    date_heure TEXT NOT NULL,
                    enseignant_nom TEXT,
                    enseignant_prenom TEXT,
                    classe_nom TEXT,
                    matiere_nom TEXT,
                    validee INTEGER DEFAULT 1,
                    enseignant_id INTEGER,
                    classe_matiere_id INTEGER,
                    FOREIGN KEY (classe_matiere_id) REFERENCES classe_matiere(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS ligne_presence (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    etudiant_nom TEXT,
                    etudiant_prenom TEXT,
                    numero_matricule TEXT,
                    statut TEXT NOT NULL,
                    fiche_presence_id INTEGER,
                    FOREIGN KEY (fiche_presence_id) REFERENCES fiche_presence(id)
                )
            """);

            migrerFichePresenceEnseignantId(conn, stmt);

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'initialisation de la base de donnees", e);
        }
    }

    /**
     * Les bases creees avant l'ajout de fiche_presence.enseignant_id n'ont pas cette colonne :
     * on l'ajoute et on la remplit a partir de l'affectation de chaque fiche.
     */
    private void migrerFichePresenceEnseignantId(Connection conn, Statement stmt) throws SQLException {
        boolean colonnePresente = false;
        try (ResultSet rs = conn.getMetaData().getColumns(null, null, "fiche_presence", "enseignant_id")) {
            colonnePresente = rs.next();
        }
        if (!colonnePresente) {
            stmt.execute("ALTER TABLE fiche_presence ADD COLUMN enseignant_id INTEGER");
            stmt.execute("""
                UPDATE fiche_presence SET enseignant_id =
                    (SELECT cm.enseignant_id FROM classe_matiere cm WHERE cm.id = fiche_presence.classe_matiere_id)
                WHERE enseignant_id IS NULL
            """);
        }
    }
}
