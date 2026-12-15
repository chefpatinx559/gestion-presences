package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.Etudiant;
import com.gestionpresences.ui.CrudView;
import com.gestionpresences.ui.FormulaireDialog;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import java.util.List;

public class EtudiantsView extends CrudView<Etudiant> {

    private static final String SANS_CLASSE = "(sans classe)";
    private final ServiceFactory sf;

    public EtudiantsView(ServiceFactory sf) {
        this.sf = sf;
        colonne("Nom", Etudiant::getNom);
        colonne("Prénom", Etudiant::getPrenom);
        colonne("Matricule", Etudiant::getNumeroMatricule);
        // Seuls les etudiants d'une base ancienne peuvent encore etre sans classe
        colonne("Classe", e -> e.getClasse() != null ? e.getClasse().getNom() : SANS_CLASSE);
        charger();
    }

    @Override protected String nomElement() { return "Étudiant"; }
    @Override protected boolean feminin() { return false; }
    @Override protected String description(Etudiant e) { return "l'étudiant " + e.getNomComplet(); }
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
        // RG4 : la classe est obligatoire, Enregistrer reste grise tant qu'elle n'est pas choisie
        ComboBox<Classe> classe = f.ajouter("Classe", comboClasses(e.getClasseId()), true);
        if (classe.getItems().isEmpty()) f.aide("Aucune classe enregistrée : créez d'abord une classe.");
        if (!f.afficher()) return false;

        e.setNom(FormulaireDialog.valeur(nom));
        e.setPrenom(FormulaireDialog.valeur(prenom));
        e.setNumeroMatricule(FormulaireDialog.valeur(matricule));
        e.setClasse(classe.getValue());
        return true;
    }

    /** Liste des classes, pre-selectionnee sur la classe actuelle (ou la seule classe existante). */
    private ComboBox<Classe> comboClasses(Long classeActuelleId) {
        ComboBox<Classe> combo = new ComboBox<>();
        combo.getItems().setAll(sf.getClasseService().findAll());
        combo.setPromptText("Choisir une classe");
        combo.getItems().stream()
                .filter(c -> c.getId().equals(classeActuelleId))
                .findFirst()
                .ifPresent(combo::setValue);
        if (combo.getValue() == null && combo.getItems().size() == 1) combo.setValue(combo.getItems().get(0));
        return combo;
    }
}
