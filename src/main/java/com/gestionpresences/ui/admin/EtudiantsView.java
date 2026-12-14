package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.Etudiant;
import com.gestionpresences.ui.CrudView;
import com.gestionpresences.ui.FormulaireDialog;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;

import java.util.List;

public class EtudiantsView extends CrudView<Etudiant> {

    private static final String AUCUNE = "(aucune)";
    private final ServiceFactory sf;

    public EtudiantsView(ServiceFactory sf) {
        this.sf = sf;
        colonne("Nom", Etudiant::getNom);
        colonne("Prénom", Etudiant::getPrenom);
        colonne("Matricule", Etudiant::getNumeroMatricule);
        colonne("Classe", e -> e.getClasse() != null ? e.getClasse().getNom() : "");
        charger();
    }

    @Override protected String nomElement() { return "Étudiant"; }
    @Override protected boolean feminin() { return false; }
    @Override protected String description(Etudiant e) { return "l'étudiant " + e.getFullName(); }
    @Override protected List<Etudiant> chargerDonnees() { return sf.getEtudiantService().findAll(); }

    @Override
    protected boolean ajouter() {
        Etudiant e = new Etudiant();
        return formulaire("Ajouter un étudiant", e) && UiUtils.executer(() -> sf.getEtudiantService().creerEtudiant(e));
    }

    @Override
    protected boolean modifier(Etudiant e) {
        return formulaire("Modifier l'étudiant", e) && UiUtils.executer(() -> sf.getEtudiantService().mettreAJour(e));
    }

    @Override
    protected void supprimer(Etudiant e) {
        sf.getEtudiantService().supprimer(e.getId());
    }

    private boolean formulaire(String titre, Etudiant e) {
        FormulaireDialog f = new FormulaireDialog(titre);
        TextField nom = f.texte("Nom", e.getNom(), true);
        TextField prenom = f.texte("Prénom", e.getPrenom(), true);
        TextField matricule = f.texte("Matricule", e.getNumeroMatricule(), true);
        ComboBox<Classe> classe = f.ajouter("Classe", comboClasses(e.getClasseId()), false);
        if (!f.afficher()) return false;

        e.setNom(FormulaireDialog.valeur(nom));
        e.setPrenom(FormulaireDialog.valeur(prenom));
        e.setNumeroMatricule(FormulaireDialog.valeur(matricule));
        Classe choisie = classe.getValue();
        if (choisie != null) {
            e.setClasse(choisie);
        } else {
            e.setClasse(null);
            e.setClasseId(null);
        }
        return true;
    }

    /** Liste des classes avec une premiere option "(aucune)", pre-selectionnee sur la classe actuelle. */
    private ComboBox<Classe> comboClasses(Long classeActuelleId) {
        ComboBox<Classe> combo = new ComboBox<>();
        combo.getItems().add(null);
        combo.getItems().addAll(sf.getClasseService().findAll());
        combo.setCellFactory(lv -> new ClasseCell());
        combo.setButtonCell(new ClasseCell());
        combo.setPromptText(AUCUNE);
        combo.getItems().stream()
                .filter(c -> c != null && c.getId().equals(classeActuelleId))
                .findFirst()
                .ifPresent(combo::setValue);
        return combo;
    }

    private static class ClasseCell extends ListCell<Classe> {
        @Override
        protected void updateItem(Classe c, boolean empty) {
            super.updateItem(c, empty);
            setText(c == null ? AUCUNE : c.getNom());
        }
    }
}
