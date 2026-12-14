package com.gestionpresences.ui;

import atlantafx.base.theme.Styles;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;

/** Petites briques d'interface communes a tous les ecrans. */
public final class Composants {

    private Composants() {}

    /** Carte blanche bordee qui regroupe un bloc de contenu. */
    public static VBox carte(Node... contenu) {
        VBox carte = new VBox(contenu);
        carte.getStyleClass().add("carte");
        return carte;
    }

    public static Label titreCarte(String texte) {
        Label label = new Label(texte);
        label.getStyleClass().add("carte-titre");
        return label;
    }

    public static Label discret(String texte) {
        Label label = new Label(texte);
        label.getStyleClass().add("texte-discret");
        return label;
    }

    /** Bouton avec icone ; styles = classes AtlantaFX (Styles.ACCENT, Styles.BUTTON_OUTLINED...). */
    public static Button bouton(String texte, Ikon icone, String... styles) {
        Button b = new Button(texte, new FontIcon(icone));
        b.getStyleClass().addAll(styles);
        return b;
    }

    /** Bouton compose uniquement d'une icone, avec une info-bulle. */
    public static Button boutonIcone(Ikon icone, String infoBulle) {
        Button b = new Button(null, new FontIcon(icone));
        b.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.FLAT);
        b.setTooltip(new Tooltip(infoBulle));
        return b;
    }

    /** Champ precede de son libelle. */
    public static VBox champ(String libelle, Control controle) {
        Label label = new Label(libelle);
        label.getStyleClass().add("libelle-champ");
        label.setLabelFor(controle);
        return new VBox(5, label, controle);
    }

    /** Contenu affiche par un tableau vide. */
    public static Node vide(Ikon icone, String texte) {
        VBox box = new VBox(new FontIcon(icone), new Label(texte));
        box.getStyleClass().add("vide");
        return box;
    }
}
