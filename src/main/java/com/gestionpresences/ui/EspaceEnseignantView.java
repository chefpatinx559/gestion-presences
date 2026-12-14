package com.gestionpresences.ui;

import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.ui.enseignant.AppelView;
import com.gestionpresences.ui.enseignant.HistoriqueView;
import org.kordamp.ikonli.feather.Feather;

public class EspaceEnseignantView extends EspaceView {

    public EspaceEnseignantView(Navigation navigation, Utilisateur utilisateur, ServiceFactory sf) {
        super(navigation, utilisateur, "Enseignant");

        section("Présences");
        rubrique(new Rubrique("Faire l'appel", "Enregistrez la présence des étudiants pour la séance en cours.",
                Feather.CHECK_SQUARE, () -> new AppelView(utilisateur, sf)));
        rubrique(new Rubrique("Historique", "Consultez et exportez les fiches de présence de vos séances.",
                Feather.CLOCK, () -> new HistoriqueView(utilisateur, sf)));

        demarrer();
    }
}
