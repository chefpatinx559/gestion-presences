package com.gestionpresences.ui.enseignant;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.Spacer;
import atlantafx.base.theme.Styles;
import com.gestionpresences.model.FichePresence;
import com.gestionpresences.model.LignePresence;
import com.gestionpresences.model.StatutPresence;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.ui.Composants;
import com.gestionpresences.ui.Rechargeable;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;

public class HistoriqueView extends VBox implements Rechargeable {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Utilisateur enseignant;
    private final ServiceFactory sf;
    private final ObservableList<FichePresence> fiches = FXCollections.observableArrayList();
    private final FilteredList<FichePresence> fichesFiltrees = new FilteredList<>(fiches);
    private final TableView<FichePresence> fichesTable = new TableView<>();
    private final TableView<LignePresence> detailTable = new TableView<>();
    private final Label resumeDetail = Composants.discret("Sélectionnez une fiche pour afficher la liste des étudiants.");

    public HistoriqueView(Utilisateur enseignant, ServiceFactory sf) {
        this.enseignant = enseignant;
        this.sf = sf;

        // Liste des fiches
        SortedList<FichePresence> triees = new SortedList<>(fichesFiltrees);
        triees.comparatorProperty().bind(fichesTable.comparatorProperty());
        fichesTable.setItems(triees);
        TableColumn<FichePresence, String> colDate = colonne(fichesTable, "Date", f -> f.getDateHeure().format(DATE_FORMAT));
        colDate.setComparator((a, b) -> 0); // l'ordre chronologique (du plus recent) vient de la base
        colDate.setSortable(false);
        colonne(fichesTable, "Classe", FichePresence::getClasseNom);
        colonne(fichesTable, "Matière", FichePresence::getMatiereNom);
        colonne(fichesTable, "Présents", f -> f.getNombrePresents() + " / " + f.getTotalEtudiants());
        colonne(fichesTable, "Taux de présence", HistoriqueView::taux);
        fichesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        fichesTable.setPlaceholder(Composants.vide(Feather.CLOCK, "Aucune fiche de présence pour le moment"));
        fichesTable.getSelectionModel().selectedItemProperty().addListener((obs, a, fiche) -> afficherDetail(fiche));
        VBox.setVgrow(fichesTable, Priority.ALWAYS);

        CustomTextField recherche = new CustomTextField();
        recherche.setPromptText("Rechercher une classe ou une matière...");
        recherche.setLeft(new FontIcon(Feather.SEARCH));
        recherche.setPrefWidth(300);
        recherche.textProperty().addListener((obs, a, texte) -> filtrer(texte));

        Button btnPDF = Composants.bouton("Exporter PDF", Feather.FILE_TEXT, Styles.BUTTON_OUTLINED);
        Button btnExcel = Composants.bouton("Exporter Excel", Feather.GRID, Styles.BUTTON_OUTLINED);
        Button btnActualiser = Composants.boutonIcone(Feather.REFRESH_CW, "Actualiser");
        btnPDF.disableProperty().bind(fichesTable.getSelectionModel().selectedItemProperty().isNull());
        btnExcel.disableProperty().bind(fichesTable.getSelectionModel().selectedItemProperty().isNull());
        btnPDF.setOnAction(e -> exporter("PDF", "pdf"));
        btnExcel.setOnAction(e -> exporter("Excel", "xlsx"));
        btnActualiser.setOnAction(e -> charger());
        HBox barre = new HBox(8, recherche, btnActualiser, new Spacer(), btnPDF, btnExcel);
        barre.setAlignment(Pos.CENTER_LEFT);
        VBox carteFiches = Composants.carte(barre, fichesTable);

        // Detail de la fiche selectionnee
        colonne(detailTable, "N°", l -> detailTable.getItems().indexOf(l) + 1).setMaxWidth(70);
        colonne(detailTable, "Nom", LignePresence::getEtudiantNom);
        colonne(detailTable, "Prénom", LignePresence::getEtudiantPrenom);
        colonne(detailTable, "Matricule", LignePresence::getNumeroMatricule);
        TableColumn<LignePresence, StatutPresence> colStatut = colonne(detailTable, "Statut", LignePresence::getStatut);
        colStatut.setCellFactory(col -> new CelluleStatut());
        detailTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        detailTable.setPlaceholder(Composants.vide(Feather.FILE_TEXT, "Aucune fiche sélectionnée"));
        VBox.setVgrow(detailTable, Priority.ALWAYS);
        VBox carteDetail = Composants.carte(new VBox(2, Composants.titreCarte("Détail de la fiche"), resumeDetail), detailTable);

        SplitPane split = new SplitPane(carteFiches, carteDetail);
        split.setOrientation(Orientation.VERTICAL);
        split.setDividerPositions(0.48);
        VBox.setVgrow(split, Priority.ALWAYS);
        getChildren().add(split);

        charger();
    }

    private static String taux(FichePresence f) {
        if (f.getTotalEtudiants() == 0) return "-";
        return Math.round(100.0 * f.getNombrePresents() / f.getTotalEtudiants()) + " %";
    }

    private static <T, V> TableColumn<T, V> colonne(TableView<T> table, String titre, Function<T, V> valeur) {
        TableColumn<T, V> c = new TableColumn<>(titre);
        c.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(valeur.apply(cd.getValue())));
        table.getColumns().add(c);
        return c;
    }

    /** Statut affiche sous forme de pastille coloree. */
    private static class CelluleStatut extends TableCell<LignePresence, StatutPresence> {
        @Override
        protected void updateItem(StatutPresence statut, boolean empty) {
            super.updateItem(statut, empty);
            setText(null);
            if (empty || statut == null) {
                setGraphic(null);
                return;
            }
            Label badge = new Label(statut.getLibelle());
            badge.getStyleClass().addAll("badge",
                    statut == StatutPresence.PRESENT ? "badge-present" : "badge-absent");
            StackPane conteneur = new StackPane(badge);
            conteneur.setAlignment(Pos.CENTER_LEFT);
            setGraphic(conteneur);
        }
    }

    @Override
    public void charger() {
        detailTable.getItems().clear();
        fiches.setAll(sf.getFichePresenceService().getFichesByEnseignant(enseignant.getId()));
    }

    private void filtrer(String texte) {
        String r = texte == null ? "" : texte.trim().toLowerCase(Locale.ROOT);
        fichesFiltrees.setPredicate(r.isEmpty() ? null : f ->
                (f.getClasseNom() + " " + f.getMatiereNom()).toLowerCase(Locale.ROOT).contains(r));
    }

    private void afficherDetail(FichePresence fiche) {
        detailTable.getItems().clear();
        if (fiche == null) {
            resumeDetail.setText("Sélectionnez une fiche pour afficher la liste des étudiants.");
            return;
        }
        FichePresence complete = chargerFiche(fiche.getId());
        if (complete == null) return;
        detailTable.getItems().setAll(complete.getLignesPresence());
        resumeDetail.setText(complete.getMatiereNom() + "  ·  " + complete.getClasseNom() + "  ·  "
                + complete.getDateHeure().format(DATE_FORMAT) + "  ·  "
                + complete.getNombrePresents() + " présent(s) sur " + complete.getTotalEtudiants());
    }

    /** Fiche complete, lue par le service qui verifie qu'elle appartient a l'enseignant (RG14). */
    private FichePresence chargerFiche(Long id) {
        FichePresence[] resultat = new FichePresence[1];
        UiUtils.executer(() -> resultat[0] = sf.getFichePresenceService().getFicheDetail(enseignant, id));
        return resultat[0];
    }

    private void exporter(String format, String extension) {
        FichePresence selection = fichesTable.getSelectionModel().getSelectedItem();
        if (selection == null) {
            UiUtils.avertir("Sélectionnez une fiche.");
            return;
        }
        FichePresence fiche = chargerFiche(selection.getId());
        if (fiche == null) return;

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exporter en " + format);
        chooser.setInitialFileName("fiche_presence_" + fiche.getId() + "." + extension);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(format, "*." + extension));
        File fichier = chooser.showSaveDialog(getScene().getWindow());
        if (fichier == null) return;

        try {
            byte[] data = extension.equals("pdf")
                    ? sf.getExportService().exportPDF(fiche)
                    : sf.getExportService().exportExcel(fiche);
            Files.write(fichier.toPath(), data);
            UiUtils.succes("Fiche exportée en " + format + " : " + fichier.getName());
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            UiUtils.erreurInattendue(e);
        }
    }
}
