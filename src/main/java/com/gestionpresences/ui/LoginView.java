package com.gestionpresences.ui;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.PasswordTextField;
import atlantafx.base.controls.Spacer;
import atlantafx.base.theme.Styles;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.service.AuthService;
import com.gestionpresences.service.AuthentificationException;
import javafx.application.Platform;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

/** Ecran de connexion : panneau d'identite a gauche, formulaire a droite. */
public class LoginView extends HBox {

    private final Navigation navigation;
    private final AuthService authService;
    private final CustomTextField loginField = new CustomTextField();
    private final PasswordTextField passwordField = new PasswordTextField();
    private final Label erreur = new Label();

    public LoginView(Navigation navigation, AuthService authService) {
        this.navigation = navigation;
        this.authService = authService;
        getChildren().addAll(panneauIdentite(), formulaire());
        Platform.runLater(loginField::requestFocus);
    }

    private VBox panneauIdentite() {
        // Logo ESATIC en version claire (lettres blanches) pour le fond ardoise
        ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/images/logo-esatic-clair.png")));
        logo.setFitWidth(250);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);

        Label titre = new Label("Gestion des Présences");
        titre.getStyleClass().add("login-panneau-titre");
        Label texte = new Label("Suivi de l'assiduité des étudiants : appel en séance, "
                + "historique des fiches et exports.");
        texte.getStyleClass().add("login-panneau-texte");
        texte.setWrapText(true);

        VBox panneau = new VBox(logo, new Spacer(Orientation.VERTICAL), titre, texte,
                new Spacer(Orientation.VERTICAL));
        panneau.getStyleClass().add("login-panneau");
        return panneau;
    }

    private VBox formulaire() {
        Label titre = new Label("Connexion");
        titre.getStyleClass().add("login-titre");
        Label sousTitre = Composants.discret("Identifiez-vous pour accéder à votre espace.");

        loginField.setPromptText("Votre identifiant");
        loginField.setLeft(new FontIcon(Feather.USER));
        passwordField.setPromptText("Votre mot de passe");
        passwordField.setLeft(new FontIcon(Feather.LOCK));
        FontIcon oeil = new FontIcon(Feather.EYE_OFF);
        oeil.setCursor(Cursor.HAND);
        oeil.setOnMouseClicked(e -> {
            passwordField.setRevealPassword(!passwordField.getRevealPassword());
            oeil.setIconCode(passwordField.getRevealPassword() ? Feather.EYE : Feather.EYE_OFF);
        });
        passwordField.setRight(oeil);

        erreur.getStyleClass().add("message-erreur");
        erreur.setGraphic(new FontIcon(Feather.ALERT_CIRCLE));
        erreur.setVisible(false);
        erreur.setManaged(false);
        loginField.textProperty().addListener((o, a, n) -> masquerErreur());
        passwordField.passwordProperty().addListener((o, a, n) -> masquerErreur());

        Button btnConnexion = new Button("Se connecter");
        btnConnexion.getStyleClass().add(Styles.ACCENT);
        btnConnexion.setDefaultButton(true); // Entree dans n'importe quel champ = connexion
        btnConnexion.setMaxWidth(Double.MAX_VALUE);
        btnConnexion.setOnAction(e -> login());

        VBox entete = new VBox(6, titre, sousTitre);
        VBox champs = new VBox(22,
                Composants.champ("Identifiant", loginField),
                Composants.champ("Mot de passe", passwordField),
                erreur);
        VBox.setMargin(entete, new javafx.geometry.Insets(0, 0, 32, 0));
        VBox.setMargin(btnConnexion, new javafx.geometry.Insets(32, 0, 0, 0));

        VBox form = new VBox(entete, champs, btnConnexion);
        form.getStyleClass().add("login-formulaire");
        form.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(form, Priority.ALWAYS);
        return form;
    }

    private void login() {
        String login = loginField.getText().trim();
        String mdp = passwordField.getPassword();

        if (login.isEmpty() || mdp == null || mdp.isEmpty()) {
            afficherErreur("Veuillez saisir votre identifiant et votre mot de passe.");
            return;
        }

        Utilisateur u;
        try {
            u = authService.authentifier(login, mdp);
        } catch (AuthentificationException e) {
            afficherErreur(e.getMessage());
            passwordField.requestFocus();
            return;
        }
        navigation.ouvrirEspace(u);
    }

    private void afficherErreur(String message) {
        erreur.setText(message);
        erreur.setVisible(true);
        erreur.setManaged(true);
    }

    private void masquerErreur() {
        erreur.setVisible(false);
        erreur.setManaged(false);
    }
}
