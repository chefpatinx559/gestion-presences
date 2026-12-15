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
        try (Connection conn = getConnection()) {
            creerOuMigrer(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'initialisation de la base de donnees", e);
        }
    }

    /**
     * Cree les tables absentes puis met a niveau une base creee par une version precedente.
     * Public pour pouvoir etre teste sur une base a l'ancien format.
     */
    public static void creerOuMigrer(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {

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
                    telephone TEXT,
                    actif INTEGER NOT NULL DEFAULT 1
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

            stmt.execute("CREATE TABLE IF NOT EXISTS etudiant (" + COLONNES_ETUDIANT + ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS classe_matiere (" + COLONNES_CLASSE_MATIERE + ")");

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
            migrerUtilisateur(conn, stmt);
            migrerClasseMatiereEnseignantFacultatif(conn, stmt);
            migrerEtudiantClasseObligatoire(conn, stmt);
        }
    }

    /** Etudiant -> Classe multiplicite 1 (RG4) : classe_id obligatoire. */
    private static final String COLONNES_ETUDIANT = """
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                prenom TEXT NOT NULL,
                numero_matricule TEXT UNIQUE NOT NULL,
                classe_id INTEGER NOT NULL,
                FOREIGN KEY (classe_id) REFERENCES classe(id)
            """;

    /** Enseignant 0..1 : la matiere d'une classe est definie avant que son enseignant soit designe (F8 puis F9). */
    private static final String COLONNES_CLASSE_MATIERE = """
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                classe_id INTEGER NOT NULL,
                matiere_id INTEGER NOT NULL,
                enseignant_id INTEGER,
                FOREIGN KEY (classe_id) REFERENCES classe(id),
                FOREIGN KEY (matiere_id) REFERENCES matiere(id),
                FOREIGN KEY (enseignant_id) REFERENCES utilisateur(id),
                UNIQUE(classe_id, matiere_id)
            """;

    /**
     * Les bases creees avant l'ajout de fiche_presence.enseignant_id n'ont pas cette colonne :
     * on l'ajoute et on la remplit a partir de l'affectation de chaque fiche.
     */
    private static void migrerFichePresenceEnseignantId(Connection conn, Statement stmt) throws SQLException {
        if (!colonneExiste(conn, "fiche_presence", "enseignant_id")) {
            stmt.execute("ALTER TABLE fiche_presence ADD COLUMN enseignant_id INTEGER");
            stmt.execute("""
                UPDATE fiche_presence SET enseignant_id =
                    (SELECT cm.enseignant_id FROM classe_matiere cm WHERE cm.id = fiche_presence.classe_matiere_id)
                WHERE enseignant_id IS NULL
            """);
        }
    }

    /** Ajoute la colonne actif (suppression logique) et renomme l'ancien profil ADMIN en ADMINISTRATEUR. */
    private static void migrerUtilisateur(Connection conn, Statement stmt) throws SQLException {
        if (!colonneExiste(conn, "utilisateur", "actif")) {
            stmt.execute("ALTER TABLE utilisateur ADD COLUMN actif INTEGER NOT NULL DEFAULT 1");
        }
        stmt.executeUpdate("UPDATE utilisateur SET profil='ADMINISTRATEUR' WHERE profil='ADMIN'");
    }

    /** Anciennes bases : classe_matiere.enseignant_id etait NOT NULL. SQLite ne sait pas modifier une colonne : on reconstruit la table. */
    private static void migrerClasseMatiereEnseignantFacultatif(Connection conn, Statement stmt) throws SQLException {
        if (colonneObligatoire(conn, "classe_matiere", "enseignant_id")) {
            reconstruire(conn, stmt, "classe_matiere", COLONNES_CLASSE_MATIERE,
                    "id, classe_id, matiere_id, enseignant_id");
        }
    }

    /**
     * Anciennes bases : etudiant.classe_id pouvait etre vide. La contrainte NOT NULL n'est posee que si tous
     * les etudiants ont une classe ; sinon la regle reste controlee par EtudiantService jusqu'a ce que
     * l'administrateur ait range les etudiants concernes (la migration est retentee a chaque demarrage).
     */
    private static void migrerEtudiantClasseObligatoire(Connection conn, Statement stmt) throws SQLException {
        if (!colonneObligatoire(conn, "etudiant", "classe_id")) {
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM etudiant WHERE classe_id IS NULL")) {
                if (rs.next() && rs.getInt(1) > 0) return;
            }
            reconstruire(conn, stmt, "etudiant", COLONNES_ETUDIANT,
                    "id, nom, prenom, numero_matricule, classe_id");
        }
    }

    /** Procedure SQLite de modification de table : nouvelle table, copie des lignes, remplacement, en une transaction. */
    private static void reconstruire(Connection conn, Statement stmt, String table, String colonnes, String listeColonnes)
            throws SQLException {
        stmt.execute("PRAGMA foreign_keys = OFF");
        boolean autoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            stmt.execute("CREATE TABLE " + table + "_nouv (" + colonnes + ")");
            stmt.execute("INSERT INTO " + table + "_nouv (" + listeColonnes + ") SELECT " + listeColonnes + " FROM " + table);
            stmt.execute("DROP TABLE " + table);
            stmt.execute("ALTER TABLE " + table + "_nouv RENAME TO " + table);
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommit);
            stmt.execute("PRAGMA foreign_keys = ON");
        }
    }

    private static boolean colonneExiste(Connection conn, String table, String colonne) throws SQLException {
        try (ResultSet rs = conn.getMetaData().getColumns(null, null, table, colonne)) {
            return rs.next();
        }
    }

    private static boolean colonneObligatoire(Connection conn, String table, String colonne) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) {
                if (colonne.equalsIgnoreCase(rs.getString("name"))) return rs.getInt("notnull") == 1;
            }
        }
        return false;
    }
}
