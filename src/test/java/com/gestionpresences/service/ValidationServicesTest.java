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
    void etudiantSansClasseRefuse() {
        Etudiant e = new Etudiant();
        e.setNom("Nom");
        e.setPrenom("Prenom");
        e.setNumeroMatricule("SC-" + suffixe);
        MetierException ex = assertThrows(MetierException.class, () -> sf.getEtudiantService().creerEtudiant(e));
        assertTrue(ex.getMessage().contains("Classe"));

        Etudiant inscrit = etudiant("SC2-" + suffixe, classe("SC-" + suffixe));
        inscrit.setClasse(null);
        inscrit.setClasseId(null);
        assertThrows(MetierException.class, () -> sf.getEtudiantService().mettreAJour(inscrit));
    }

    @Test
    void matriculeDejaPrisRefuseMaisModificationDeSoiAcceptee() {
        Classe c = classe("Mat-" + suffixe);
        Etudiant e1 = etudiant("A-" + suffixe, c);
        Etudiant e2 = etudiant("B-" + suffixe, c);

        e2.setNumeroMatricule(e1.getNumeroMatricule());
        assertThrows(MetierException.class, () -> sf.getEtudiantService().mettreAJour(e2));

        e1.setNom("Renomme");
        assertDoesNotThrow(() -> sf.getEtudiantService().mettreAJour(e1));
    }

    private Enseignant prof(String login) {
        Enseignant prof = new Enseignant();
        prof.setLogin(login);
        prof.setNom("Nom");
        prof.setPrenom("Prenom");
        sf.getEnseignantService().creerEnseignant(prof, "mdp");
        return prof;
    }

    @Test
    void suppressionEnseignantLogiqueLibereSesMatieres() {
        Classe c = classe("Logique-" + suffixe);
        Matiere m = new Matiere();
        m.setNom("Matiere");
        m.setCode("LOG-" + suffixe);
        sf.getMatiereService().creer(m);
        Enseignant prof = prof("logique-" + suffixe);
        sf.getClasseMatiereService().affecter(c.getId(), m.getId(), prof.getId());

        assertEquals(1, sf.getEnseignantService().supprimer(prof.getId()));

        // compte conserve mais desactive, absent de la liste des enseignants
        Enseignant relu = sf.getEnseignantService().findById(prof.getId());
        assertNotNull(relu);
        assertFalse(relu.isActif());
        assertTrue(sf.getEnseignantService().findAll().stream().noneMatch(e -> e.getId().equals(prof.getId())));
        // la matiere reste definie pour la classe, avec un enseignant a designer
        ClasseMatiere cm = sf.getClasseMatiereService().findByClasseAndMatiere(c.getId(), m.getId());
        assertNotNull(cm);
        assertFalse(cm.estAttribue());
        // on ne peut pas lui redonner une matiere, ni reprendre son login
        assertThrows(MetierException.class,
                () -> sf.getClasseMatiereService().designerEnseignant(c.getId(), m.getId(), prof.getId()));
        assertThrows(MetierException.class, () -> prof("logique-" + suffixe));
    }

    @Test
    void matiereDefinieAvantDeDesignerSonEnseignant() {
        Classe c = classe("F8-" + suffixe);
        Matiere m = new Matiere();
        m.setNom("Matiere");
        m.setCode("F8-" + suffixe);
        sf.getMatiereService().creer(m);
        Enseignant prof = prof("f8-" + suffixe);

        // F8 : la matiere est definie sans enseignant, et n'apparait chez aucun enseignant
        ClasseMatiere cm = sf.getClasseMatiereService().definirMatiere(c.getId(), m.getId());
        assertFalse(sf.getClasseMatiereService().findById(cm.getId()).estAttribue());
        assertTrue(sf.getClasseMatiereService().getClassesByEnseignant(prof.getId()).isEmpty());
        assertThrows(MetierException.class, () -> sf.getClasseMatiereService().definirMatiere(c.getId(), m.getId()));

        // F9 : designation de l'enseignant
        sf.getClasseMatiereService().designerEnseignant(c.getId(), m.getId(), prof.getId());
        assertEquals(prof.getId(), sf.getClasseMatiereService().findById(cm.getId()).getEnseignantId());
        assertEquals(1, sf.getClasseMatiereService().getClassesByEnseignant(prof.getId()).size());
    }

    @Test
    void designerEnseignantSurMatiereNonDefinieRefuse() {
        Classe c = classe("NonDef-" + suffixe);
        Matiere m = new Matiere();
        m.setNom("Matiere");
        m.setCode("ND-" + suffixe);
        sf.getMatiereService().creer(m);
        Enseignant prof = prof("nondef-" + suffixe);
        assertThrows(MetierException.class,
                () -> sf.getClasseMatiereService().designerEnseignant(c.getId(), m.getId(), prof.getId()));
    }

    @Test
    void suppressionMatiereAffecteeRefusee() {
        Classe c = classe("Aff-" + suffixe);
        Matiere m = new Matiere();
        m.setNom("Matiere");
        m.setCode("CODE-" + suffixe);
        sf.getMatiereService().creer(m);
        Enseignant prof = prof("prof-" + suffixe);
        sf.getClasseMatiereService().affecter(c.getId(), m.getId(), prof.getId());

        assertThrows(MetierException.class, () -> sf.getMatiereService().supprimer(m.getId()));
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
