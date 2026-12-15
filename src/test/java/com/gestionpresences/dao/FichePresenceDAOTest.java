package com.gestionpresences.dao;

import com.gestionpresences.dto.LigneAppelDTO;
import com.gestionpresences.model.*;
import com.gestionpresences.testutil.TestDatabase;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.util.PasswordUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gestionpresences.service.MetierException;

import java.time.LocalDateTime;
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
        sf.getFichePresenceService().enregistrerAppel(prof1, affectation, List.of(a, b, c));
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
    void secondAppelDeLaClasseRefuseAvantDeuxHeures() {
        LigneAppelDTO a = new LigneAppelDTO(1L, "A", "Eleve", "M1");
        assertThrows(MetierException.class,
                () -> sf.getFichePresenceService().enregistrerAppel(prof1, affectation, List.of(a)));
        assertEquals(1, sf.getFichePresenceService().getFichesByEnseignant(prof1.getId()).size());
    }

    @Test
    void autreMatiereDeLaMemeClasseAussiBloquee() {
        Matiere autre = new Matiere();
        autre.setNom("Autre");
        autre.setCode("AUT-" + System.nanoTime());
        sf.getMatiereService().creer(autre);
        sf.getClasseMatiereService().affecter(classe.getId(), autre.getId(), prof2.getId());
        ClasseMatiere cm = sf.getClasseMatiereService().findByClasseAndMatiere(classe.getId(), autre.getId());

        LigneAppelDTO a = new LigneAppelDTO(1L, "A", "Eleve", "M1");
        assertThrows(MetierException.class,
                () -> sf.getFichePresenceService().enregistrerAppel(prof2, cm, List.of(a)));
    }

    @Test
    void appelPossibleDeuxHeuresApres() {
        LocalDateTime maintenant = LocalDateTime.now();
        assertNotNull(sf.getFichePresenceService().prochainAppelPossible(classe, maintenant));
        assertNotNull(sf.getFichePresenceService().prochainAppelPossible(classe, maintenant.plusMinutes(119)));
        assertNull(sf.getFichePresenceService().prochainAppelPossible(classe, maintenant.plusHours(2).plusSeconds(1)));
    }

    @Test
    void appelRefusePourUneMatiereNonAttribuee() {
        // RG8 controle par le service : prof2 ne peut ni lister ni enregistrer l'appel de prof1
        Matiere autre = new Matiere();
        autre.setNom("Autre");
        autre.setCode("NA-" + System.nanoTime());
        sf.getMatiereService().creer(autre);
        Classe autreClasse = new Classe();
        autreClasse.setNom("Autre-" + System.nanoTime());
        sf.getClasseService().creer(autreClasse);
        sf.getClasseMatiereService().affecter(autreClasse.getId(), autre.getId(), prof1.getId());
        ClasseMatiere cm = sf.getClasseMatiereService().findByClasseAndMatiere(autreClasse.getId(), autre.getId());

        LigneAppelDTO a = new LigneAppelDTO(1L, "A", "Eleve", "M1");
        assertThrows(MetierException.class, () -> sf.getFichePresenceService().listerEtudiants(prof2, cm));
        assertThrows(MetierException.class,
                () -> sf.getFichePresenceService().enregistrerAppel(prof2, cm, List.of(a)));
        assertTrue(sf.getFichePresenceService().getFichesByEnseignant(prof2.getId()).isEmpty());
        assertDoesNotThrow(() -> sf.getFichePresenceService().listerEtudiants(prof1, cm));
    }

    @Test
    void appelRefuseApresReaffectation() {
        // l'ecran de prof1 est reste ouvert, mais l'administrateur a donne la matiere a prof2
        sf.getClasseMatiereService().designerEnseignant(classe.getId(), matiere.getId(), prof2.getId());
        assertThrows(MetierException.class, () -> sf.getFichePresenceService().listerEtudiants(prof1, affectation));
    }

    @Test
    void administrateurNePeutPasFaireLAppel() {
        // RG15 : seul un enseignant realise un appel
        Administrateur admin = new Administrateur();
        admin.setId(prof1.getId());
        admin.setNom("Admin");
        admin.setPrenom("Test");
        LigneAppelDTO a = new LigneAppelDTO(1L, "A", "Eleve", "M1");
        assertThrows(MetierException.class,
                () -> sf.getFichePresenceService().enregistrerAppel(admin, affectation, List.of(a)));
    }

    @Test
    void ficheDUnAutreEnseignantNonConsultable() {
        // RG14 : un enseignant ne consulte et n'exporte que ses propres fiches
        Long ficheId = sf.getFichePresenceService().getFichesByEnseignant(prof1.getId()).get(0).getId();
        FichePresence fiche = sf.getFichePresenceService().getFicheDetail(prof1, ficheId);
        assertEquals(3, fiche.getTotalEtudiants());
        assertEquals(1, fiche.getNombreAbsents());
        assertThrows(MetierException.class, () -> sf.getFichePresenceService().getFicheDetail(prof2, ficheId));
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
