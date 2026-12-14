package com.gestionpresences;

import com.gestionpresences.ui.LoginFrame;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import com.gestionpresences.util.DataInitializer;
import com.gestionpresences.util.DatabaseManager;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class App {

    public static void main(String[] args) {
        // Filet de securite : toute erreur non prevue est affichee au lieu de rester invisible
        Thread.setDefaultUncaughtExceptionHandler((thread, e) -> {
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> UiUtils.afficherErreurInattendue(null, e));
        });

        // Initialiser la base de donnees SQLite
        DatabaseManager.getInstance().initDatabase();

        // Creer les services
        ServiceFactory sf = new ServiceFactory();

        // Initialiser les donnees par defaut
        DataInitializer initializer = new DataInitializer(
            sf.getUtilisateurDAO(),
            sf.getClasseDAO(),
            sf.getMatiereDAO(),
            sf.getEtudiantDAO(),
            sf.getClasseMatiereDAO()
        );
        initializer.init();

        // Lancer l'interface Swing
        SwingUtilities.invokeLater(() -> {
            installerTheme();
            new LoginFrame(sf.getAuthService(), sf).setVisible(true);
        });
    }

    /** Theme FlatLaf clair, avec le vert de l'application comme couleur d'accent. */
    private static void installerTheme() {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#27AE60"));
        if (!FlatLightLaf.setup()) {
            System.err.println("FlatLaf indisponible, utilisation du theme Swing par defaut.");
        }
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Table.rowHeight", 26);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("TableHeader.height", 28);
        UIManager.put("TabbedPane.showTabSeparators", true);
        UIManager.put("ScrollBar.showButtons", false);
    }
}
