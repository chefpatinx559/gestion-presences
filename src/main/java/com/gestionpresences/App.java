package com.gestionpresences;

import com.gestionpresences.ui.LoginFrame;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import com.gestionpresences.util.DataInitializer;
import com.gestionpresences.util.DatabaseManager;

import javax.swing.*;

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
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Utiliser le look and feel par defaut
            }
            new LoginFrame(sf.getAuthService(), sf).setVisible(true);
        });
    }
}
