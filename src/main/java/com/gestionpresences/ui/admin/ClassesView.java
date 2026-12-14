package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.ui.CrudView;
import com.gestionpresences.ui.FormulaireDialog;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;
import javafx.scene.control.TextField;

import java.util.List;

public class ClassesView extends CrudView<Classe> {

    private final ServiceFactory sf;

    public ClassesView(ServiceFactory sf) {
        this.sf = sf;
        colonne("Nom", Classe::getNom);
        colonne("Niveau", Classe::getNiveau);
        charger();
    }

    @Override protected String nomElement() { return "Classe"; }
    @Override protected boolean feminin() { return true; }
    @Override protected String description(Classe c) { return "la classe " + c.getNom(); }
    @Override protected List<Classe> chargerDonnees() { return sf.getClasseService().findAll(); }

    @Override
    protected boolean ajouter() {
        Classe c = new Classe();
        return formulaire("Ajouter une classe", c) && UiUtils.executer(() -> sf.getClasseService().creer(c));
    }

    @Override
    protected boolean modifier(Classe c) {
        return formulaire("Modifier la classe", c) && UiUtils.executer(() -> sf.getClasseService().mettreAJour(c));
    }

    @Override
    protected void supprimer(Classe c) {
        sf.getClasseService().supprimer(c.getId());
    }

    private boolean formulaire(String titre, Classe c) {
        FormulaireDialog f = new FormulaireDialog(titre);
        TextField nom = f.texte("Nom", c.getNom(), true);
        TextField niveau = f.texte("Niveau", c.getNiveau(), false);
        if (!f.afficher()) return false;
        c.setNom(FormulaireDialog.valeur(nom));
        c.setNiveau(FormulaireDialog.valeur(niveau));
        return true;
    }
}
