package com.gestionpresences.service;

import com.gestionpresences.model.*;
import com.gestionpresences.testutil.TestDatabase;
import com.gestionpresences.ui.ServiceFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationServicesTest {

    private static ServiceFactory sf;
    private String suffixe;

    @BeforeAll
    static void setupDb() {
        TestDatabase.init();
        sf = new ServiceFactory();
    }

    @BeforeEach
    void nouveauSuffixe() {
        suffixe = String.valueOf(System.nanoTime());
    }

    private Classe classe(String nom) {
        Classe c = new Classe();
        c.setNom(nom);
        sf.getClasseService().creer(c);
        return c;
    }

    private Etudiant etudiant(String matricule, Classe classe) {
        Etudiant e = new Etudiant();
        e.setNom("Nom");
        e.setPrenom("Prenom");
        e.setNumeroMatricule(matricule);
        e.setClasse(classe);
        sf.getEtudiantService().creerEtudiant(e);
        return e;
    }

    @Test
    void modificationAvecNomVideRefusee() {
        Classe c = classe("C-" + suffixe);
        c.setNom("  ");
        assertThrows(MetierException.class, () -> sf.getClasseService().mettreAJour(c));
    }

    @Test
    void nomDeClasseEnDoubleRefuse() {
        classe("Doublon-" + suffixe);
        Classe copie = new Classe();
        copie.setNom("Doublon-" + suffixe);
        assertThrows(MetierException.class, () -> sf.getClasseService().creer(copie));
    }

    @Test
    void suppressionClasseAvecEtudiantsRefusee() {
        Classe c = classe("Pleine-" + suffixe);
        etudiant("MAT-" + suffixe, c);
        assertThrows(MetierException.class, () -> sf.getClasseService().supprimer(c.getId()));
        assertNotNull(sf.getClasseService().findById(c.getId()));
    }

    @Test
    void matriculeDejaPrisRefuseMaisModificationDeSoiAcceptee() {
        Etudiant e1 = etudiant("A-" + suffixe, null);
        Etudiant e2 = etudiant("B-" + suffixe, null);

        e2.setNumeroMatricule(e1.getNumeroMatricule());
        assertThrows(MetierException.class, () -> sf.getEtudiantService().mettreAJour(e2));

        e1.setNom("Renomme");
        assertDoesNotThrow(() -> sf.getEtudiantService().mettreAJour(e1));
    }

    @Test
    void suppressionMatiereEtEnseignantAffectesRefusee() {
        Classe c = classe("Aff-" + suffixe);
        Matiere m = new Matiere();
        m.setNom("Matiere");
        m.setCode("CODE-" + suffixe);
        sf.getMatiereService().creer(m);
        Enseignant prof = new Enseignant();
        prof.setLogin("prof-" + suffixe);
        prof.setNom("Nom");
        prof.setPrenom("Prenom");
        sf.getEnseignantService().creerEnseignant(prof, "mdp");
        sf.getClasseMatiereService().affecter(c.getId(), m.getId(), prof.getId());

        assertThrows(MetierException.class, () -> sf.getMatiereService().supprimer(m.getId()));
        assertThrows(MetierException.class, () -> sf.getEnseignantService().supprimer(prof.getId()));
    }

    @Test
    void loginEnDoubleRefuse() {
        Enseignant p1 = new Enseignant();
        p1.setLogin("login-" + suffixe);
        p1.setNom("Nom");
        p1.setPrenom("Prenom");
        sf.getEnseignantService().creerEnseignant(p1, "mdp");

        Enseignant p2 = new Enseignant();
        p2.setLogin("login-" + suffixe);
        p2.setNom("Autre");
        p2.setPrenom("Prof");
        assertThrows(MetierException.class, () -> sf.getEnseignantService().creerEnseignant(p2, "mdp"));
    }
}
