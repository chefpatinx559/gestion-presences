package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Matiere;
import com.gestionpresences.ui.CrudView;
import com.gestionpresences.ui.FormulaireDialog;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import javafx.scene.control.TextField;

import java.util.List;

public class MatieresView extends CrudView<Matiere> {

    private final ServiceFactory sf;

    public MatieresView(ServiceFactory sf) {
        this.sf = sf;
        colonne("Nom", Matiere::getNom);
        colonne("Code", Matiere::getCode);
        charger();
    }

    @Override protected String nomElement() { return "Matière"; }
    @Override protected boolean feminin() { return true; }
    @Override protected String description(Matiere m) { return "la matière " + m.getNom(); }
    @Override protected List<Matiere> chargerDonnees() { return sf.getMatiereService().findAll(); }

    @Override
    protected boolean ajouter() {
        Matiere m = new Matiere();
        return formulaire("Ajouter une matière", m) && UiUtils.executer(() -> sf.getMatiereService().creer(m));
    }

    @Override
    protected boolean modifier(Matiere m) {
        return formulaire("Modifier la matière", m) && UiUtils.executer(() -> sf.getMatiereService().mettreAJour(m));
    }

    @Override
    protected void supprimer(Matiere m) {
        sf.getMatiereService().supprimer(m.getId());
    }

    private boolean formulaire(String titre, Matiere m) {
        FormulaireDialog f = new FormulaireDialog(titre);
        TextField nom = f.texte("Nom", m.getNom(), true);
        TextField code = f.texte("Code", m.getCode(), true);
        if (!f.afficher()) return false;
        m.setNom(FormulaireDialog.valeur(nom));
        m.setCode(FormulaireDialog.valeur(code));
        return true;
    }
}
