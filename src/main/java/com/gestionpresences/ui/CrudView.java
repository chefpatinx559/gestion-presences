package com.gestionpresences.ui;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.Spacer;
import atlantafx.base.theme.Styles;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

/**
 * Ecran de gestion generique : recherche, tableau triable et actions Ajouter / Modifier / Supprimer.
 * Double-clic sur une ligne = Modifier. Modifier et Supprimer sont grises sans selection.
 */
public abstract class CrudView<T> extends VBox implements Rechargeable {

    protected final TableView<T> table = new TableView<>();
    private final ObservableList<T> donnees = FXCollections.observableArrayList();
    private final FilteredList<T> filtrees = new FilteredList<>(donnees);
    private final List<Function<T, ?>> valeursColonnes = new ArrayList<>();
    private final CustomTextField recherche = new CustomTextField();
    private final Label compteur = Composants.discret("");

    protected CrudView() {
        SortedList<T> triees = new SortedList<>(filtrees);
        triees.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(triees);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(Composants.vide(Feather.INBOX, "Aucun élément à afficher"));
        table.setRowFactory(tv -> {
            TableRow<T> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) onModifier();
            });
            return row;
        });
        VBox.setVgrow(table, Priority.ALWAYS);

        recherche.setPromptText("Rechercher...");
        recherche.setLeft(new FontIcon(Feather.SEARCH));
        recherche.setPrefWidth(280);
        recherche.textProperty().addListener((obs, avant, texte) -> filtrer(texte));

        Button btnAjouter = Composants.bouton(libelleAjouter(), Feather.PLUS, Styles.ACCENT);
        Button btnModifier = Composants.bouton(libelleModifier(), Feather.EDIT_2, Styles.BUTTON_OUTLINED);
        Button btnSupprimer = Composants.bouton(libelleSupprimer(), Feather.TRASH_2, Styles.BUTTON_OUTLINED, Styles.DANGER);
        Button btnActualiser = Composants.boutonIcone(Feather.REFRESH_CW, "Actualiser");
        btnModifier.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        btnSupprimer.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        btnAjouter.setOnAction(e -> {
            if (ajouter()) {
                charger();
                UiUtils.succes(nomElement() + (feminin() ? " ajoutée." : " ajouté."));
            }
        });
        btnModifier.setOnAction(e -> onModifier());
        btnSupprimer.setOnAction(e -> onSupprimer());
        btnActualiser.setOnAction(e -> charger());

        HBox barre = new HBox(8, recherche, btnActualiser, new Spacer(), btnModifier, btnSupprimer, btnAjouter);
        barre.setAlignment(Pos.CENTER_LEFT);

        VBox carte = Composants.carte(barre, table, compteur);
        VBox.setVgrow(carte, Priority.ALWAYS);
        getChildren().add(carte);
    }

    protected <V> TableColumn<T, V> colonne(String titre, Function<T, V> valeur) {
        TableColumn<T, V> c = new TableColumn<>(titre);
        c.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(valeur.apply(cd.getValue())));
        table.getColumns().add(c);
        valeursColonnes.add(valeur);
        return c;
    }

    @Override
    public void charger() {
        donnees.setAll(chargerDonnees());
        majCompteur();
    }

    private void filtrer(String texte) {
        String recherche = texte == null ? "" : texte.trim().toLowerCase(Locale.ROOT);
        filtrees.setPredicate(recherche.isEmpty() ? null : element -> valeursColonnes.stream()
                .map(f -> f.apply(element))
                .filter(Objects::nonNull)
                .anyMatch(v -> v.toString().toLowerCase(Locale.ROOT).contains(recherche)));
        majCompteur();
    }

    private void majCompteur() {
        int total = donnees.size();
        int affiches = filtrees.size();
        String nom = nomElement().toLowerCase(Locale.ROOT) + (total > 1 ? "s" : "");
        compteur.setText(affiches == total
                ? total + " " + nom
                : affiches + " résultat(s) sur " + total + " " + nom);
    }

    private void onModifier() {
        T element = table.getSelectionModel().getSelectedItem();
        if (element == null) return;
        boolean ok = modifier(element);
        charger(); // recharge aussi en cas d'echec pour ne pas afficher de valeurs non enregistrees
        if (ok) UiUtils.succes(nomElement() + (feminin() ? " modifiée." : " modifié."));
    }

    private void onSupprimer() {
        T element = table.getSelectionModel().getSelectedItem();
        if (element == null || !UiUtils.confirmer(questionSuppression(element))) return;
        boolean ok = UiUtils.executer(() -> supprimer(element));
        charger();
        if (ok) UiUtils.succes(messageSuppression(element));
    }

    /** Libelles des boutons, modifiables par un ecran (ex : « Designer l'enseignant »). */
    protected String libelleAjouter() { return "Ajouter"; }
    protected String libelleModifier() { return "Modifier"; }
    protected String libelleSupprimer() { return "Supprimer"; }

    /** Question posee avant la suppression. */
    protected String questionSuppression(T element) {
        return "Supprimer " + description(element) + " ?";
    }

    /** Message affiche apres la suppression. */
    protected String messageSuppression(T element) {
        return nomElement() + (feminin() ? " supprimée." : " supprimé.");
    }

    /** Nom affiche dans les messages, ex : "Classe". */
    protected abstract String nomElement();

    /** Accord des messages : "Classe ajoutee" / "Etudiant ajoute". */
    protected abstract boolean feminin();

    /** Description courte pour la confirmation de suppression, ex : "la classe L3 DASI". */
    protected abstract String description(T element);

    protected abstract List<T> chargerDonnees();

    /** Affiche le formulaire d'ajout et enregistre. @return true si un element a ete ajoute */
    protected abstract boolean ajouter();

    /** Affiche le formulaire de modification et enregistre. @return true si l'element a ete modifie */
    protected abstract boolean modifier(T element);

    protected abstract void supprimer(T element);
}
