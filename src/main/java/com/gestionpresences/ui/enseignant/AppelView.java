package com.gestionpresences.ui.enseignant;

import atlantafx.base.controls.Spacer;
import atlantafx.base.theme.Styles;
import com.gestionpresences.dto.LigneAppelDTO;
import com.gestionpresences.model.*;
import com.gestionpresences.ui.Composants;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class AppelView extends VBox {

    private static final DateTimeFormatter DATE_SEANCE =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    private final Utilisateur enseignant;
    private final ServiceFactory sf;
    private final ComboBox<Classe> classeCombo = new ComboBox<>();
    private final ComboBox<Matiere> matiereCombo = new ComboBox<>();
    private final TableView<LigneAppel> table = new TableView<>();
    private final Label compteur = new Label();
    private final Label consigne = Composants.discret(CONSIGNE);
    private final BooleanProperty appelIndisponible = new SimpleBooleanProperty(false);

    private static final String CONSIGNE = "Cochez les étudiants présents, puis validez.";

    /** Une ligne du tableau d'appel : l'etudiant et sa case "Present". */
    private static class LigneAppel {
        final Etudiant etudiant;
        final BooleanProperty present = new SimpleBooleanProperty(false);

        LigneAppel(Etudiant etudiant) {
            this.etudiant = etudiant;
        }
    }

    public AppelView(Utilisateur enseignant, ServiceFactory sf) {
        this.enseignant = enseignant;
        this.sf = sf;
        setSpacing(18);

        // Carte 1 : la seance (classe, matiere, date)
        classeCombo.setPrefWidth(260);
        matiereCombo.setPrefWidth(260);
        classeCombo.setPromptText("Choisir une classe");
        matiereCombo.setPromptText("Choisir une matière");
        String date = LocalDate.now().format(DATE_SEANCE);
        VBox blocDate = new VBox(2, Composants.discret("Date de la séance"),
                new Label(date.substring(0, 1).toUpperCase() + date.substring(1)));
        HBox seance = new HBox(16, Composants.champ("Classe", classeCombo),
                Composants.champ("Matière", matiereCombo), new Spacer(), blocDate);
        seance.setAlignment(Pos.BOTTOM_LEFT);
        VBox carteSeance = Composants.carte(seance);

        // Carte 2 : la liste d'appel
        colonne("Matricule", l -> l.etudiant.getNumeroMatricule());
        colonne("Nom", l -> l.etudiant.getNom());
        colonne("Prénom", l -> l.etudiant.getPrenom());
        TableColumn<LigneAppel, Boolean> colPresent = new TableColumn<>("Présent");
        colPresent.setCellValueFactory(cd -> cd.getValue().present);
        colPresent.setCellFactory(CheckBoxTableCell.forTableColumn(colPresent));
        colPresent.setEditable(true);
        colPresent.setStyle("-fx-alignment: CENTER;");
        colPresent.setMaxWidth(140);
        colPresent.setMinWidth(100);
        table.getColumns().add(colPresent);
        table.setEditable(true);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(Composants.vide(Feather.USERS, "Choisissez une classe et une matière"));
        VBox.setVgrow(table, Priority.ALWAYS);

        compteur.getStyleClass().add("compteur-appel");
        Button tousPresents = Composants.bouton("Tous présents", Feather.CHECK, Styles.BUTTON_OUTLINED);
        Button tousAbsents = Composants.bouton("Tous absents", Feather.X, Styles.BUTTON_OUTLINED);
        tousPresents.setOnAction(e -> cocherTout(true));
        tousAbsents.setOnAction(e -> cocherTout(false));
        HBox barre = new HBox(8, compteur, new Spacer(), tousPresents, tousAbsents);
        barre.setAlignment(Pos.CENTER_LEFT);

        Button valider = Composants.bouton("Valider l'appel", Feather.SAVE, Styles.ACCENT);
        valider.setOnAction(e -> validerAppel());
        valider.disableProperty().bind(javafx.beans.binding.Bindings.isEmpty(table.getItems()).or(appelIndisponible));
        HBox pied = new HBox(consigne, new Spacer(), valider);
        pied.setAlignment(Pos.CENTER_LEFT);

        VBox carteAppel = Composants.carte(barre, table, pied);
        VBox.setVgrow(carteAppel, Priority.ALWAYS);
        getChildren().addAll(carteSeance, carteAppel);

        classeCombo.valueProperty().addListener((obs, ancien, classe) -> onClasseChange(classe));
        matiereCombo.valueProperty().addListener((obs, ancien, matiere) -> onMatiereChange());

        // Classes de cet enseignant
        classeCombo.getItems().setAll(sf.getClasseMatiereService().getClassesByEnseignant(enseignant.getId()));
        classeCombo.getSelectionModel().selectFirst();
        majCompteur();
    }

    private void colonne(String titre, Function<LigneAppel, String> valeur) {
        TableColumn<LigneAppel, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(cd -> new ReadOnlyStringWrapper(valeur.apply(cd.getValue())));
        c.setEditable(false);
        table.getColumns().add(c);
    }

    private void onClasseChange(Classe classe) {
        matiereCombo.setValue(null);
        matiereCombo.getItems().clear();
        table.getItems().clear();
        majCompteur();
        if (classe == null) return;

        matiereCombo.getItems().setAll(
                sf.getClasseMatiereService().getMatieresByEnseignantAndClasse(enseignant.getId(), classe.getId()));
        matiereCombo.getSelectionModel().selectFirst();
    }

    private void onMatiereChange() {
        table.getItems().clear();
        ClasseMatiere cm = affectationChoisie();
        if (cm != null) {
            // Le service verifie que ce couple classe-matiere est bien attribue a l'enseignant (RG8)
            UiUtils.executer(() -> {
                for (Etudiant e : sf.getFichePresenceService().listerEtudiants(enseignant, cm)) {
                    LigneAppel ligne = new LigneAppel(e);
                    ligne.present.addListener((obs, avant, apres) -> majCompteur());
                    table.getItems().add(ligne);
                }
            });
        }
        majDisponibilite();
        majCompteur();
    }

    /** Affectation correspondant a la classe et a la matiere choisies, ou null. */
    private ClasseMatiere affectationChoisie() {
        Classe classe = classeCombo.getValue();
        Matiere matiere = matiereCombo.getValue();
        if (classe == null || matiere == null) return null;
        return sf.getClasseMatiereService().findByClasseAndMatiere(classe.getId(), matiere.getId());
    }

    /** Grise la validation si un appel a deja ete fait pour cette classe il y a moins de 2 h. */
    private void majDisponibilite() {
        Classe classe = classeCombo.getValue();
        String motif = classe == null ? null
                : sf.getFichePresenceService().motifAppelIndisponible(classe, LocalDateTime.now());
        appelIndisponible.set(motif != null);
        consigne.setText(motif != null ? motif : CONSIGNE);
        if (motif != null) {
            if (!consigne.getStyleClass().contains(Styles.WARNING)) consigne.getStyleClass().add(Styles.WARNING);
        } else {
            consigne.getStyleClass().remove(Styles.WARNING);
        }
    }

    private void cocherTout(boolean present) {
        table.getItems().forEach(l -> l.present.set(present));
    }

    private void majCompteur() {
        long presents = table.getItems().stream().filter(l -> l.present.get()).count();
        compteur.setText("Présents : " + presents + " / " + table.getItems().size());
    }

    private void validerAppel() {
        Classe classe = classeCombo.getValue();
        Matiere matiere = matiereCombo.getValue();

        if (classe == null || matiere == null) {
            UiUtils.avertir("Sélectionnez une classe et une matière.");
            return;
        }
        if (table.getItems().isEmpty()) {
            UiUtils.avertir("Aucun étudiant dans cette classe.");
            return;
        }

        List<LigneAppelDTO> lignes = table.getItems().stream().map(l -> {
            Etudiant e = l.etudiant;
            LigneAppelDTO dto = new LigneAppelDTO(e.getId(), e.getNom(), e.getPrenom(), e.getNumeroMatricule());
            dto.setPresent(l.present.get());
            return dto;
        }).toList();
        long presents = lignes.stream().filter(LigneAppelDTO::isPresent).count();

        if (!UiUtils.confirmer("Enregistrer l'appel de " + classe.getNom() + " en " + matiere.getNom()
                + " ?\n" + presents + " présent(s) sur " + lignes.size() + ".")) {
            return;
        }

        ClasseMatiere cm = affectationChoisie();
        if (cm == null) {
            UiUtils.avertir("Cette matière n'est plus attribuée dans cette classe.");
            return;
        }
        if (!UiUtils.executer(() -> sf.getFichePresenceService().enregistrerAppel(enseignant, cm, lignes))) {
            return;
        }

        UiUtils.succes("Appel enregistré : " + presents + " présent(s) sur " + lignes.size() + ".");
        onMatiereChange(); // liste remise a zero pour un nouvel appel
    }
}
