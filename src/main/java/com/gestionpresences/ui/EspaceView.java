package com.gestionpresences.ui;

import atlantafx.base.controls.Spacer;
import com.gestionpresences.model.Utilisateur;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Structure commune aux espaces Admin et Enseignant :
 * menu lateral a gauche, en-tete de page et page courante a droite.
 */
abstract class EspaceView extends BorderPane {

    /** Une entree du menu et la page qu'elle ouvre (creee au premier affichage). */
    protected record Rubrique(String titre, String description, Ikon icone, Supplier<Node> fabrique) {}

    private final VBox menu = new VBox(2);
    private final ToggleGroup groupe = new ToggleGroup();
    private final Map<Rubrique, Node> pages = new HashMap<>();
    private final Label titrePage = new Label();
    private final Label descriptionPage = new Label();
    private final StackPane zonePage = new StackPane();

    protected EspaceView(Navigation navigation, Utilisateur utilisateur, String role) {
        setLeft(barreLaterale(navigation, utilisateur, role));

        titrePage.getStyleClass().add("page-titre");
        descriptionPage.getStyleClass().add("page-description");
        VBox entete = new VBox(2, titrePage, descriptionPage);
        VBox contenu = new VBox(entete, zonePage);
        contenu.getStyleClass().add("contenu");
        VBox.setVgrow(zonePage, Priority.ALWAYS);
        setCenter(contenu);

        // Un element du menu reste toujours selectionne
        groupe.selectedToggleProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau == null && ancien != null) groupe.selectToggle(ancien);
        });
    }

    private VBox barreLaterale(Navigation navigation, Utilisateur utilisateur, String role) {
        ImageView marque = new ImageView(new Image(getClass().getResourceAsStream("/images/logo-esatic-mark.png")));
        marque.setFitHeight(36);
        marque.setPreserveRatio(true);
        Label nom = new Label("ESATIC");
        nom.getStyleClass().add("marque-titre");
        Label sousTitre = new Label("Gestion des présences");
        sousTitre.getStyleClass().add("marque-sous-titre");
        HBox blocMarque = new HBox(marque, new VBox(1, nom, sousTitre));
        blocMarque.getStyleClass().add("marque");
        blocMarque.setAlignment(Pos.CENTER_LEFT);

        VBox barre = new VBox(blocMarque, menu, new Spacer(Orientation.VERTICAL),
                carteUtilisateur(navigation, utilisateur, role));
        barre.getStyleClass().add("sidebar");
        return barre;
    }

    private HBox carteUtilisateur(Navigation navigation, Utilisateur u, String role) {
        String initiales = initiale(u.getPrenom()) + initiale(u.getNom());
        StackPane avatar = new StackPane(new Label(initiales));
        avatar.getStyleClass().add("avatar");

        Label nom = new Label(u.getNomComplet());
        nom.getStyleClass().add("utilisateur-nom");
        nom.setWrapText(true); // les noms longs passent a la ligne au lieu d'etre tronques
        nom.setMinWidth(0);
        Label lblRole = new Label(role);
        lblRole.getStyleClass().add("utilisateur-role");
        VBox identite = new VBox(1, nom, lblRole);
        HBox.setHgrow(identite, Priority.ALWAYS);

        Button deconnexion = new Button(null, new FontIcon(Feather.LOG_OUT));
        deconnexion.getStyleClass().add("bouton-deconnexion");
        deconnexion.setTooltip(new Tooltip("Se déconnecter"));
        deconnexion.setOnAction(e -> {
            if (UiUtils.confirmer("Voulez-vous vous déconnecter ?")) navigation.afficherConnexion();
        });

        HBox carte = new HBox(avatar, identite, deconnexion);
        carte.getStyleClass().add("carte-utilisateur");
        carte.setAlignment(Pos.CENTER_LEFT);
        return carte;
    }

    private static String initiale(String texte) {
        return texte == null || texte.isBlank() ? "" : texte.substring(0, 1).toUpperCase();
    }

    protected void section(String nom) {
        Label label = new Label(nom.toUpperCase());
        label.getStyleClass().add("section");
        menu.getChildren().add(label);
    }

    protected void rubrique(Rubrique r) {
        ToggleButton item = new ToggleButton(r.titre(), new FontIcon(r.icone()));
        item.getStyleClass().setAll("nav-item");
        item.setMaxWidth(Double.MAX_VALUE);
        item.setToggleGroup(groupe);
        item.setUserData(r);
        item.selectedProperty().addListener((obs, avant, selectionne) -> {
            if (selectionne) afficher(r);
        });
        menu.getChildren().add(item);
    }

    /** Ouvre la premiere rubrique du menu. */
    protected void demarrer() {
        groupe.getToggles().stream().findFirst().ifPresent(t -> t.setSelected(true));
    }

    private void afficher(Rubrique r) {
        Node page = pages.get(r);
        if (page == null) {
            page = r.fabrique().get();
            pages.put(r, page);
        } else if (page instanceof Rechargeable rechargeable) {
            rechargeable.charger(); // donnees a jour quand on revient sur la page
        }
        titrePage.setText(r.titre());
        descriptionPage.setText(r.description());
        zonePage.getChildren().setAll(page);
    }

    /** Pour les tests visuels : selectionne la rubrique portant ce titre. */
    void ouvrir(String titre) {
        for (Toggle t : groupe.getToggles()) {
            if (((Rubrique) t.getUserData()).titre().equals(titre)) t.setSelected(true);
        }
    }
}
