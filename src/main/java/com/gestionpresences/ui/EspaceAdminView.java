package com.gestionpresences.ui;

import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.ui.admin.*;
import org.kordamp.ikonli.feather.Feather;

public class EspaceAdminView extends EspaceView {

    public EspaceAdminView(Navigation navigation, Utilisateur utilisateur, ServiceFactory sf) {
        super(navigation, utilisateur, "Administrateur");

        section("Général");
        rubrique(new Rubrique("Tableau de bord", "Vue d'ensemble des effectifs et des affectations.",
                Feather.HOME, () -> new TableauDeBordView(sf)));

        section("Gestion");
        rubrique(new Rubrique("Étudiants", "Inscription des étudiants et rattachement à une classe.",
                Feather.USERS, () -> new EtudiantsView(sf)));
        rubrique(new Rubrique("Classes", "Classes et niveaux de l'établissement.",
                Feather.LAYERS, () -> new ClassesView(sf)));
        rubrique(new Rubrique("Matières", "Matières enseignées et leurs codes.",
                Feather.BOOK_OPEN, () -> new MatieresView(sf)));
        rubrique(new Rubrique("Enseignants", "Comptes des enseignants et coordonnées.",
                Feather.BRIEFCASE, () -> new EnseignantsView(sf)));
        rubrique(new Rubrique("Affectations", "Matières de chaque classe et désignation de leur enseignant.",
                Feather.LINK, () -> new AffectationsView(sf)));

        demarrer();
    }
}
