package com.gestionpresences.testutil;

import com.gestionpresences.util.DatabaseManager;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Fait pointer les tests vers une base SQLite temporaire, jamais vers presences.db.
 * A appeler dans le @BeforeAll de chaque test qui touche la base, avant de creer un DAO.
 */
public final class TestDatabase {

    private static String url;

    private TestDatabase() {}

    public static synchronized void init() {
        if (url == null) {
            try {
                Path fichier = Files.createTempFile("gestion-presences-test-", ".db");
                fichier.toFile().deleteOnExit();
                url = "jdbc:sqlite:" + fichier.toAbsolutePath();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            System.setProperty(DatabaseManager.DB_URL_PROPERTY, url);
        }
        DatabaseManager db = DatabaseManager.getInstance();
        if (!url.equals(db.getDbUrl())) {
            throw new IllegalStateException("DatabaseManager a ete initialise avant TestDatabase.init() : "
                    + db.getDbUrl());
        }
        db.initDatabase();
    }
}
