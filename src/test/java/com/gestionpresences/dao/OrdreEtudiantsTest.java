package com.gestionpresences.dao;

import com.gestionpresences.model.Etudiant;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifie l'ordre alphabetique francais des listes d'etudiants. */
class OrdreEtudiantsTest {

    private static Etudiant etudiant(String nom, String prenom) {
        Etudiant e = new Etudiant();
        e.setNom(nom);
        e.setPrenom(prenom);
        return e;
    }

    @Test
    void trieParNomPuisPrenomSansAccentsNiApostrophes() {
        List<Etudiant> liste = new ArrayList<>(List.of(
                etudiant("N'Guessan", "Kouadio"),
                etudiant("Koné", "Grâce"),
                etudiant("Coulibaly", "Yenin"),
                etudiant("Nda", "Marc"),
                etudiant("Kogoulin", "Yannick"),
                etudiant("Konaré", "Habib"),
                etudiant("Coulibaly", "Ami")));

        liste.sort(EtudiantDAO.ORDRE_ALPHABETIQUE);

        List<String> attendu = List.of("Coulibaly Ami", "Coulibaly Yenin", "Kogoulin Yannick",
                "Konaré Habib", "Koné Grâce", "Nda Marc", "N'Guessan Kouadio");
        assertEquals(attendu, liste.stream().map(e -> e.getNom() + " " + e.getPrenom()).toList());
    }
}
