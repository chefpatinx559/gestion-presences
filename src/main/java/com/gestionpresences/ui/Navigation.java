package com.gestionpresences.ui;

import com.gestionpresences.model.Profil;
import com.gestionpresences.model.Utilisateur;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Gere l'unique fenetre de l'application et passe d'un ecran a l'autre. */
public class Navigation {

    private final Stage stage;
    private final ServiceFactory sf;

    public Navigation(Stage stage, ServiceFactory sf) {
        this.stage = stage;
        this.sf = sf;
        UiUtils.setFenetrePrincipale(stage);
        stage.getIcons().add(new Image(Navigation.class.getResourceAsStream("/images/logo-esatic-mark.png")));
    }

    public void afficherConnexion() {
        afficher(new LoginView(this, sf.getAuthService()), "Gestion des Présences - Connexion", 940, 580, false);
    }

    public void ouvrirEspace(Utilisateur u) {
        Parent espace = u.getProfil() == Profil.ADMINISTRATEUR
                ? new EspaceAdminView(this, u, sf)
                : new EspaceEnseignantView(this, u, sf);
        afficher(espace, "Gestion des Présences - " + u.getNomComplet(), 1200, 760, true);
    }

    private void afficher(Parent contenu, String titre, double largeur, double hauteur, boolean redimensionnable) {
        // La racine superpose le contenu et les notifications
        StackPane racine = new StackPane(contenu);
        UiUtils.setZoneNotifications(racine);

        Scene scene = new Scene(racine, largeur, hauteur);
        scene.getStylesheets().add(UiUtils.CSS);
        stage.setScene(scene);
        stage.setTitle(titre);
        stage.setResizable(redimensionnable);
        stage.setMinWidth(redimensionnable ? 1000 : largeur);
        stage.setMinHeight(redimensionnable ? 640 : hauteur);
        stage.centerOnScreen();
        stage.show();
    }
}
