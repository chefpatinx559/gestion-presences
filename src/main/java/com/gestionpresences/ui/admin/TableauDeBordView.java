package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.ClasseMatiere;
import com.gestionpresences.model.Etudiant;
import com.gestionpresences.ui.Composants;
import com.gestionpresences.ui.Rechargeable;
import com.gestionpresences.ui.ServiceFactory;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.*;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Chiffres cles de l'etablissement et effectifs par classe. */
public class TableauDeBordView extends VBox implements Rechargeable {

    /** Une ligne du tableau des effectifs. */
    private record Effectif(String classe, String niveau, long etudiants, long matieres) {}

    private final ServiceFactory sf;
    private final Label nbEtudiants = valeur();
    private final Label nbClasses = valeur();
    private final Label nbMatieres = valeur();
    private final Label nbEnseignants = valeur();
    private final TableView<Effectif> effectifs = new TableView<>();

    public TableauDeBordView(ServiceFactory sf) {
        this.sf = sf;
        setSpacing(18);

        GridPane chiffres = new GridPane();
        chiffres.setHgap(16);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            chiffres.getColumnConstraints().add(col);
        }
        chiffres.addRow(0,
                stat(Feather.USERS, nbEtudiants, "Étudiants inscrits"),
                stat(Feather.LAYERS, nbClasses, "Classes"),
                stat(Feather.BOOK_OPEN, nbMatieres, "Matières"),
                stat(Feather.BRIEFCASE, nbEnseignants, "Enseignants"));

        colonne("Classe", Effectif::classe);
        colonne("Niveau", Effectif::niveau);
        colonne("Étudiants", Effectif::etudiants);
        colonne("Matières affectées", Effectif::matieres);
        effectifs.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        effectifs.setPlaceholder(Composants.vide(Feather.LAYERS, "Aucune classe enregistrée"));
        // Hauteur ajustee au nombre de classes (entre 3 et 8 lignes visibles), sans grand vide
        effectifs.setFixedCellSize(42);
        effectifs.prefHeightProperty().bind(Bindings.createDoubleBinding(
                () -> 44 + 42.0 * Math.max(3, Math.min(8, effectifs.getItems().size())),
                effectifs.getItems()));
        effectifs.setMinHeight(Region.USE_PREF_SIZE);

        VBox carteEffectifs = Composants.carte(
                new VBox(2, Composants.titreCarte("Effectifs par classe"),
                        Composants.discret("Nombre d'étudiants inscrits et de matières affectées dans chaque classe.")),
                effectifs);

        getChildren().addAll(chiffres, carteEffectifs);
        charger();
    }

    @Override
    public void charger() {
        List<Classe> classes = sf.getClasseService().findAll();
        List<Etudiant> etudiants = sf.getEtudiantService().findAll();
        List<ClasseMatiere> affectations = sf.getClasseMatiereService().findAll();

        nbEtudiants.setText(String.valueOf(etudiants.size()));
        nbClasses.setText(String.valueOf(classes.size()));
        nbMatieres.setText(String.valueOf(sf.getMatiereService().findAll().size()));
        nbEnseignants.setText(String.valueOf(sf.getEnseignantService().findAll().size()));

        Map<Long, Long> etudiantsParClasse = etudiants.stream()
                .filter(e -> e.getClasseId() != null)
                .collect(Collectors.groupingBy(Etudiant::getClasseId, Collectors.counting()));
        Map<Long, Long> matieresParClasse = affectations.stream()
                .collect(Collectors.groupingBy(ClasseMatiere::getClasseId, Collectors.counting()));
        effectifs.getItems().setAll(classes.stream()
                .map(c -> new Effectif(c.getNom(), Objects.toString(c.getNiveau(), ""),
                        etudiantsParClasse.getOrDefault(c.getId(), 0L),
                        matieresParClasse.getOrDefault(c.getId(), 0L)))
                .toList());
    }

    private <V> void colonne(String titre, Function<Effectif, V> valeur) {
        TableColumn<Effectif, V> c = new TableColumn<>(titre);
        c.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(valeur.apply(cd.getValue())));
        effectifs.getColumns().add(c);
    }

    private static Label valeur() {
        Label label = new Label("0");
        label.getStyleClass().add("stat-valeur");
        return label;
    }

    private static VBox stat(Ikon icone, Label valeur, String libelle) {
        StackPane pastille = new StackPane(new FontIcon(icone));
        pastille.getStyleClass().add("stat-icone");
        HBox contenu = new HBox(pastille, new VBox(0, valeur, Composants.discret(libelle)));
        contenu.getStyleClass().add("stat");
        return Composants.carte(contenu);
    }
}
