package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Enseignant;
import com.gestionpresences.ui.CrudView;
import com.gestionpresences.ui.FormulaireDialog;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.List;

public class EnseignantsView extends CrudView<Enseignant> {

    private final ServiceFactory sf;

    public EnseignantsView(ServiceFactory sf) {
        this.sf = sf;
        colonne("Login", Enseignant::getLogin);
        colonne("Nom", Enseignant::getNom);
        colonne("Prénom", Enseignant::getPrenom);
        colonne("Email", Enseignant::getEmail);
        colonne("Téléphone", Enseignant::getTelephone);
        charger();
    }

    @Override protected String nomElement() { return "Enseignant"; }
    @Override protected boolean feminin() { return false; }
    @Override protected String description(Enseignant e) { return "l'enseignant " + e.getFullName(); }
    @Override protected List<Enseignant> chargerDonnees() { return sf.getEnseignantService().findAll(); }

    @Override
    protected boolean ajouter() {
        Enseignant e = new Enseignant();
        FormulaireDialog f = new FormulaireDialog("Ajouter un enseignant");
        TextField login = f.texte("Login", null, true);
        PasswordField mdp = f.ajouter("Mot de passe", new PasswordField(), true);
        TextField[] champs = champsCommuns(f, e);
        if (!f.afficher()) return false;

        e.setLogin(FormulaireDialog.valeur(login));
        appliquer(e, champs);
        String motDePasse = mdp.getText();
        return UiUtils.executer(() -> sf.getEnseignantService().creerEnseignant(e, motDePasse));
    }

    @Override
    protected boolean modifier(Enseignant e) {
        FormulaireDialog f = new FormulaireDialog("Modifier l'enseignant");
        TextField login = f.texte("Login", e.getLogin(), true);
        TextField[] champs = champsCommuns(f, e);
        if (!f.afficher()) return false;

        e.setLogin(FormulaireDialog.valeur(login));
        appliquer(e, champs);
        return UiUtils.executer(() -> sf.getEnseignantService().mettreAJour(e));
    }

    @Override
    protected void supprimer(Enseignant e) {
        sf.getEnseignantService().supprimer(e.getId());
    }

    private TextField[] champsCommuns(FormulaireDialog f, Enseignant e) {
        return new TextField[]{
            f.texte("Nom", e.getNom(), true),
            f.texte("Prénom", e.getPrenom(), true),
            f.texte("Email", e.getEmail(), false),
            f.texte("Téléphone", e.getTelephone(), false)
        };
    }

    private void appliquer(Enseignant e, TextField[] champs) {
        e.setNom(FormulaireDialog.valeur(champs[0]));
        e.setPrenom(FormulaireDialog.valeur(champs[1]));
        e.setEmail(FormulaireDialog.valeur(champs[2]));
        e.setTelephone(FormulaireDialog.valeur(champs[3]));
    }
}
