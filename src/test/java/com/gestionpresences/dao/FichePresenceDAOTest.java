package com.gestionpresences.dao;

import com.gestionpresences.dto.LigneAppelDTO;
import com.gestionpresences.model.*;
import com.gestionpresences.testutil.TestDatabase;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.util.PasswordUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FichePresenceDAOTest {

    private static ServiceFactory sf;

    private Classe classe;
    private Matiere matiere;
    private Enseignant prof1;
    private Enseignant prof2;
    private ClasseMatiere affectation;

    @BeforeAll
    static void setupDb() {
        TestDatabase.init();
        sf = new ServiceFactory();
    }

    @BeforeEach
    void setupDonnees() {
        String suffixe = String.valueOf(System.nanoTime());

        classe = new Classe();
        classe.setNom("Classe-" + suffixe);
        sf.getClasseService().creer(classe);

        matiere = new Matiere();
        matiere.setNom("Matiere");
        matiere.setCode("MAT-" + suffixe);
        sf.getMatiereService().creer(matiere);

        prof1 = creerProf("prof1-" + suffixe);
        prof2 = creerProf("prof2-" + suffixe);

        sf.getClasseMatiereService().affecter(classe.getId(), matiere.getId(), prof1.getId());
        affectation = sf.getClasseMatiereService().findByClasseAndMatiere(classe.getId(), matiere.getId());

        LigneAppelDTO a = new LigneAppelDTO(1L, "A", "Eleve", "M1");
        LigneAppelDTO b = new LigneAppelDTO(2L, "B", "Eleve", "M2");
        LigneAppelDTO c = new LigneAppelDTO(3L, "C", "Eleve", "M3");
        a.setPresent(true);
        c.setPresent(true);
        sf.getFichePresenceService().enregistrerFiche(affectation, prof1, List.of(a, b, c));
    }

    private Enseignant creerProf(String login) {
        Enseignant e = new Enseignant();
        e.setLogin(login);
        e.setNom("Nom");
        e.setPrenom("Prenom");
        sf.getEnseignantService().creerEnseignant(e, "mdp");
        return e;
    }

    @Test
    void historiqueContientLesTotaux() {
        List<FichePresence> fiches = sf.getFichePresenceService().getFichesByEnseignant(prof1.getId());
        assertEquals(1, fiches.size());
        assertEquals(2, fiches.get(0).getNombrePresents());
        assertEquals(3, fiches.get(0).getTotalEtudiants());
    }

    @Test
    void reaffectationNeDeplacePasLHistorique() {
        sf.getClasseMatiereService().affecter(classe.getId(), matiere.getId(), prof2.getId());

        assertEquals(1, sf.getFichePresenceService().getFichesByEnseignant(prof1.getId()).size());
        assertTrue(sf.getFichePresenceService().getFichesByEnseignant(prof2.getId()).isEmpty());
    }

    @Test
    void suppressionAffectationConserveLesFiches() {
        assertDoesNotThrow(() -> sf.getClasseMatiereService().supprimerAffectation(affectation.getId()));

        List<FichePresence> fiches = sf.getFichePresenceService().getFichesByEnseignant(prof1.getId());
        assertEquals(1, fiches.size());
        assertNull(fiches.get(0).getClasseMatiereId());
        assertEquals(3, fiches.get(0).getTotalEtudiants());
    }
}
