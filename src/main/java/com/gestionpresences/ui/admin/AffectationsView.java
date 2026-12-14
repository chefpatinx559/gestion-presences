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

import java.util.List;

public class AffectationsView extends CrudView<ClasseMatiere> {

    private final ServiceFactory sf;

    public AffectationsView(ServiceFactory sf) {
        this.sf = sf;
        colonne("Classe", cm -> cm.getClasse().getNom());
        colonne("Matière", cm -> cm.getMatiere().getNom());
        colonne("Code", cm -> cm.getMatiere().getCode());
        colonne("Enseignant", cm -> cm.getEnseignant().getFullName());
        charger();
    }

    @Override protected String nomElement() { return "Affectation"; }
    @Override protected boolean feminin() { return true; }
    @Override protected List<ClasseMatiere> chargerDonnees() { return sf.getClasseMatiereService().findAll(); }

    @Override
    protected String description(ClasseMatiere cm) {
        return "l'affectation " + cm.getMatiere().getNom() + " (" + cm.getClasse().getNom() + ")";
    }

    @Override
    protected boolean ajouter() {
        FormulaireDialog f = new FormulaireDialog("Nouvelle affectation");
        ComboBox<Classe> classe = f.ajouter("Classe", combo(sf.getClasseService().findAll()), true);
        ComboBox<Matiere> matiere = f.ajouter("Matière", combo(sf.getMatiereService().findAll()), true);
        ComboBox<Enseignant> enseignant = f.ajouter("Enseignant", combo(sf.getEnseignantService().findAll()), true);
        f.aide("Si la matière est déjà affectée dans cette classe, l'enseignant sera remplacé.");
        if (!f.afficher()) return false;

        ClasseMatiere existante = sf.getClasseMatiereService()
                .findByClasseAndMatiere(classe.getValue().getId(), matiere.getValue().getId());
        if (existante != null && !existante.getEnseignantId().equals(enseignant.getValue().getId())
                && !UiUtils.confirmer(matiere.getValue().getNom() + " est déjà affectée à "
                        + existante.getEnseignant().getFullName() + " en " + classe.getValue().getNom()
                        + ".\nLa réaffecter à " + enseignant.getValue() + " ?")) {
            return false;
        }
        return enregistrer(classe.getValue(), matiere.getValue(), enseignant.getValue());
    }

    @Override
    protected boolean modifier(ClasseMatiere cm) {
        FormulaireDialog f = new FormulaireDialog("Changer d'enseignant");
        ComboBox<Classe> classe = f.ajouter("Classe", combo(List.of(cm.getClasse())), true);
        ComboBox<Matiere> matiere = f.ajouter("Matière", combo(List.of(cm.getMatiere())), true);
        classe.setDisable(true);
        matiere.setDisable(true);
        List<Enseignant> enseignants = sf.getEnseignantService().findAll();
        ComboBox<Enseignant> enseignant = f.ajouter("Enseignant", combo(enseignants), true);
        enseignants.stream().filter(e -> e.getId().equals(cm.getEnseignantId())).findFirst()
                .ifPresent(enseignant::setValue);
        if (!f.afficher()) return false;
        return enregistrer(cm.getClasse(), cm.getMatiere(), enseignant.getValue());
    }

    @Override
    protected void supprimer(ClasseMatiere cm) {
        sf.getClasseMatiereService().supprimerAffectation(cm.getId());
    }

    private boolean enregistrer(Classe classe, Matiere matiere, Enseignant enseignant) {
        return UiUtils.executer(() ->
                sf.getClasseMatiereService().affecter(classe.getId(), matiere.getId(), enseignant.getId()));
    }

    private static <V> ComboBox<V> combo(List<V> valeurs) {
        ComboBox<V> combo = new ComboBox<>();
        combo.getItems().setAll(valeurs);
        if (valeurs.size() == 1) combo.setValue(valeurs.get(0));
        return combo;
    }
}
