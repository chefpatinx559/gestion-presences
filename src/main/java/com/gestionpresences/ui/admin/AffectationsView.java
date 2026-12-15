package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.ClasseMatiere;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Matiere;
import com.gestionpresences.ui.CrudView;
import com.gestionpresences.ui.FormulaireDialog;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;

import java.util.List;
import java.util.Objects;

/**
 * Matieres des classes et leur enseignant.
 * « Definir une matiere » (F8) ajoute une matiere a une classe, avec ou sans enseignant ;
 * « Designer l'enseignant » (F9) choisit ou remplace son enseignant (RG6).
 */
public class AffectationsView extends CrudView<ClasseMatiere> {

    static final String A_DESIGNER = "À désigner";
    private final ServiceFactory sf;

    public AffectationsView(ServiceFactory sf) {
        this.sf = sf;
        colonne("Classe", cm -> cm.getClasse().getNom());
        colonne("Matière", cm -> cm.getMatiere().getNom());
        colonne("Code", cm -> cm.getMatiere().getCode());
        colonne("Enseignant", cm -> cm.estAttribue() ? cm.getEnseignant().getNomComplet() : A_DESIGNER);
        charger();
    }

    @Override protected String nomElement() { return "Affectation"; }
    @Override protected boolean feminin() { return true; }
    @Override protected List<ClasseMatiere> chargerDonnees() { return sf.getClasseMatiereService().findAll(); }

    @Override protected String libelleAjouter() { return "Définir une matière"; }
    @Override protected String libelleModifier() { return "Désigner l'enseignant"; }
    @Override protected String libelleSupprimer() { return "Retirer"; }

    @Override
    protected String description(ClasseMatiere cm) {
        return "la matière " + cm.getMatiere().getNom() + " de la classe " + cm.getClasse().getNom();
    }

    @Override
    protected String questionSuppression(ClasseMatiere cm) {
        return "Retirer " + description(cm) + " ?\nLes fiches de présence déjà faites sont conservées.";
    }

    @Override
    protected String messageSuppression(ClasseMatiere cm) {
        return cm.getMatiere().getNom() + " retirée de " + cm.getClasse().getNom() + ".";
    }

    /** F8 : definir une matiere pour une classe, l'enseignant pouvant etre designe tout de suite ou plus tard. */
    @Override
    protected boolean ajouter() {
        FormulaireDialog f = new FormulaireDialog("Définir une matière pour une classe");
        ComboBox<Classe> classe = f.ajouter("Classe", combo(sf.getClasseService().findAll()), true);
        ComboBox<Matiere> matiere = f.ajouter("Matière", combo(sf.getMatiereService().findAll()), true);
        ComboBox<Enseignant> enseignant = f.ajouter("Enseignant", comboEnseignants(null), false);
        f.aide("L'enseignant peut être désigné plus tard : la matière apparaît alors « " + A_DESIGNER + " ».");
        if (!f.afficher()) return false;

        Long classeId = classe.getValue().getId();
        Long matiereId = matiere.getValue().getId();
        Enseignant choisi = enseignant.getValue();
        return UiUtils.executer(() -> {
            sf.getClasseMatiereService().definirMatiere(classeId, matiereId);
            if (choisi != null) sf.getClasseMatiereService().designerEnseignant(classeId, matiereId, choisi.getId());
        });
    }

    /** F9 : designer l'enseignant de la matiere selectionnee, avec confirmation s'il en remplace un autre. */
    @Override
    protected boolean modifier(ClasseMatiere cm) {
        FormulaireDialog f = new FormulaireDialog("Désigner l'enseignant");
        ComboBox<Classe> classe = f.ajouter("Classe", combo(List.of(cm.getClasse())), true);
        ComboBox<Matiere> matiere = f.ajouter("Matière", combo(List.of(cm.getMatiere())), true);
        classe.setDisable(true);
        matiere.setDisable(true);
        ComboBox<Enseignant> enseignant = f.ajouter("Enseignant", comboEnseignants(cm.getEnseignantId()), true);
        if (!f.afficher()) return false;

        Enseignant choisi = enseignant.getValue();
        if (cm.estAttribue() && !Objects.equals(cm.getEnseignantId(), choisi.getId())
                && !UiUtils.confirmer(cm.getMatiere().getNom() + " est déjà attribuée à "
                        + cm.getEnseignant().getNomComplet() + " en " + cm.getClasse().getNom()
                        + ".\nRemplacer l'enseignant actuel par " + choisi.getNomComplet() + " ?")) {
            return false;
        }
        return UiUtils.executer(() -> sf.getClasseMatiereService()
                .designerEnseignant(cm.getClasseId(), cm.getMatiereId(), choisi.getId()));
    }

    @Override
    protected void supprimer(ClasseMatiere cm) {
        sf.getClasseMatiereService().supprimerAffectation(cm.getId());
    }

    /** Enseignants actifs, pre-selectionnes sur l'enseignant actuel. */
    private ComboBox<Enseignant> comboEnseignants(Long actuelId) {
        ComboBox<Enseignant> combo = new ComboBox<>();
        combo.getItems().setAll(sf.getEnseignantService().findAll());
        combo.setPromptText(A_DESIGNER);
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Enseignant e, boolean empty) {
                super.updateItem(e, empty);
                setText(empty || e == null ? A_DESIGNER : e.getNomComplet());
            }
        });
        combo.getItems().stream().filter(e -> e.getId().equals(actuelId)).findFirst().ifPresent(combo::setValue);
        return combo;
    }

    private static <V> ComboBox<V> combo(List<V> valeurs) {
        ComboBox<V> combo = new ComboBox<>();
        combo.getItems().setAll(valeurs);
        if (valeurs.size() == 1) combo.setValue(valeurs.get(0));
        return combo;
    }
}
