package com.gestionpresences.ui;

import atlantafx.base.theme.Styles;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Boite de dialogue de saisie reutilisable (libelle au-dessus du champ).
 * Le bouton Enregistrer reste grise tant qu'un champ obligatoire (*) est vide.
 */
public class FormulaireDialog {

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final VBox champs = new VBox(12);
    private final List<Observable> dependances = new ArrayList<>();
    private final List<BooleanSupplier> manquants = new ArrayList<>();
    private Control premierChamp;

    private static final ButtonType ENREGISTRER = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
    private static final ButtonType ANNULER = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);

    public FormulaireDialog(String titre) {
        dialog.setTitle(titre);
        dialog.setHeaderText(null);
        UiUtils.styliser(dialog);

        Label lblTitre = new Label(titre);
        lblTitre.getStyleClass().add("titre-formulaire");
        VBox contenu = new VBox(lblTitre, champs);
        contenu.getStyleClass().add("formulaire");
        contenu.setPrefWidth(400);

        dialog.getDialogPane().setContent(contenu);
        dialog.getDialogPane().getButtonTypes().setAll(ANNULER, ENREGISTRER);
        ((Button) dialog.getDialogPane().lookupButton(ENREGISTRER)).getStyleClass().add(Styles.ACCENT);
    }

    public <T extends Control> T ajouter(String libelle, T champ, boolean obligatoire) {
        Label label = new Label(libelle + (obligatoire ? " *" : ""));
        label.getStyleClass().add("libelle-champ");
        label.setLabelFor(champ);
        champ.setMaxWidth(Double.MAX_VALUE);
        champs.getChildren().add(new VBox(5, label, champ));
        if (premierChamp == null) premierChamp = champ;

        if (obligatoire) {
            if (champ instanceof TextInputControl texte) {
                dependances.add(texte.textProperty());
                manquants.add(() -> texte.getText() == null || texte.getText().trim().isEmpty());
            } else if (champ instanceof ComboBoxBase<?> combo) {
                dependances.add(combo.valueProperty());
                manquants.add(() -> combo.getValue() == null);
            }
        }
        return champ;
    }

    public TextField texte(String libelle, String valeur, boolean obligatoire) {
        return ajouter(libelle, new TextField(valeur == null ? "" : valeur), obligatoire);
    }

    /** Ajoute une ligne d'aide sous les champs. */
    public void aide(String texte) {
        Label aide = new Label(texte);
        aide.getStyleClass().add("texte-discret");
        aide.setWrapText(true);
        champs.getChildren().add(aide);
    }

    /** Affiche la boite et renvoie true si l'utilisateur a enregistre. */
    public boolean afficher() {
        Node ok = dialog.getDialogPane().lookupButton(ENREGISTRER);
        if (!manquants.isEmpty()) {
            ok.disableProperty().bind(Bindings.createBooleanBinding(
                    () -> manquants.stream().anyMatch(BooleanSupplier::getAsBoolean),
                    dependances.toArray(Observable[]::new)));
        }
        if (premierChamp != null) dialog.setOnShown(e -> premierChamp.requestFocus());
        return dialog.showAndWait().orElse(ANNULER) == ENREGISTRER;
    }

    public static String valeur(TextInputControl champ) {
        return champ.getText() == null ? "" : champ.getText().trim();
    }
}
