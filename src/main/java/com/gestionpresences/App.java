package com.gestionpresences;

import atlantafx.base.theme.PrimerLight;
import com.gestionpresences.ui.Navigation;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import com.gestionpresences.util.DataInitializer;
import com.gestionpresences.util.DatabaseManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class App extends Application {

    private ServiceFactory sf;

    @Override
    public void init() {
        // Initialiser la base de donnees SQLite et les donnees par defaut
        DatabaseManager.getInstance().initDatabase();
        sf = new ServiceFactory();
        new DataInitializer(
            sf.getUtilisateurDAO(),
            sf.getClasseDAO(),
            sf.getMatiereDAO(),
            sf.getEtudiantDAO(),
            sf.getClasseMatiereDAO()
        ).init();
    }

    @Override
    public void start(Stage stage) {
        // Filet de securite : toute erreur non prevue est affichee au lieu de rester invisible
        Thread.setDefaultUncaughtExceptionHandler((thread, e) -> {
            e.printStackTrace();
            if (Platform.isFxApplicationThread()) UiUtils.erreurInattendue(e);
            else Platform.runLater(() -> UiUtils.erreurInattendue(e));
        });

        // Theme AtlantaFX ; les couleurs ESATIC sont appliquees par css/style.css
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        new Navigation(stage, sf).afficherConnexion();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
