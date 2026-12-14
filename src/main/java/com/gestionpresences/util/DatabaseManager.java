package com.gestionpresences.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:presences.db";
    private static DatabaseManager instance;

    private DatabaseManager() {}

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        conn.createStatement().execute("PRAGMA foreign_keys = ON");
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

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'initialisation de la base de donnees", e);
        }
    }
}
