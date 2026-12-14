package com.gestionpresences.util;

import com.gestionpresences.dao.*;
import com.gestionpresences.model.*;

public class DataInitializer {

    private final UtilisateurDAO utilisateurDAO;
    private final ClasseDAO classeDAO;
    private final MatiereDAO matiereDAO;
    private final EtudiantDAO etudiantDAO;
    private final ClasseMatiereDAO classeMatiereDAO;

    public DataInitializer(UtilisateurDAO utilisateurDAO, ClasseDAO classeDAO,
                           MatiereDAO matiereDAO, EtudiantDAO etudiantDAO,
                           ClasseMatiereDAO classeMatiereDAO) {
        this.utilisateurDAO = utilisateurDAO;
        this.classeDAO = classeDAO;
        this.matiereDAO = matiereDAO;
        this.etudiantDAO = etudiantDAO;
        this.classeMatiereDAO = classeMatiereDAO;
    }

    public void init() {
        if (utilisateurDAO.findByLogin("admin") != null) return;

        // 1. Administrateur par defaut
        String selAdmin = PasswordUtil.generateSalt();
        Administrateur admin = new Administrateur();
        admin.setLogin("admin");
        admin.setMotDePasse(PasswordUtil.hashPassword("admin123", selAdmin));
        admin.setSel(selAdmin);
        admin.setNom("Administrateur");
        admin.setPrenom("Système");
        admin.setProfil(Profil.ADMIN);
        utilisateurDAO.save(admin);

        // 2. Classes
        Classe l3dasi = new Classe();
        l3dasi.setNom("L3 DASI");
        l3dasi.setNiveau("Licence 3");
        classeDAO.save(l3dasi);

        Classe l2info = new Classe();
        l2info.setNom("L2 INFO");
        l2info.setNiveau("Licence 2");
        classeDAO.save(l2info);

        // 3. Matieres
        Matiere uml = new Matiere();
        uml.setNom("UML");
        uml.setCode("UML-301");
        matiereDAO.save(uml);

        Matiere java = new Matiere();
        java.setNom("Java");
        java.setCode("JAVA-301");
        matiereDAO.save(java);

        Matiere bdd = new Matiere();
        bdd.setNom("Base de données");
        bdd.setCode("BDD-201");
        matiereDAO.save(bdd);

        // 4. Enseignants
        String selProf1 = PasswordUtil.generateSalt();
        Enseignant prof1 = new Enseignant();
        prof1.setLogin("prof.martin");
        prof1.setNom("Martin");
        prof1.setPrenom("Jean");
        prof1.setMotDePasse(PasswordUtil.hashPassword("prof123", selProf1));
        prof1.setSel(selProf1);
        prof1.setProfil(Profil.ENSEIGNANT);
        prof1.setEmail("j.martin@ecole.ci");
        prof1.setTelephone("0101010101");
        utilisateurDAO.save(prof1);

        String selProf2 = PasswordUtil.generateSalt();
        Enseignant prof2 = new Enseignant();
        prof2.setLogin("prof.dupont");
        prof2.setNom("Dupont");
        prof2.setPrenom("Marie");
        prof2.setMotDePasse(PasswordUtil.hashPassword("prof123", selProf2));
        prof2.setSel(selProf2);
        prof2.setProfil(Profil.ENSEIGNANT);
        prof2.setEmail("m.dupont@ecole.ci");
        prof2.setTelephone("0202020202");
        utilisateurDAO.save(prof2);

        // 5. Etudiants dans L3 DASI
        String[][] etudiantsL3 = {
            {"Abletto", "David", "L3-001"},
            {"Bossomtchy", "Kouakou Sylvain", "L3-002"},
            {"Coulibaly", "Ami Grâce Pauline", "L3-003"},
            {"Coulibaly", "Yenin Mariam", "L3-004"},
            {"Diaby", "Aminat Massonoura", "L3-005"},
            {"Didia", "Dem Aminata", "L3-006"},
            {"Dohi", "Kelani Jaurès David", "L3-007"},
            {"Doho", "Beh Samira Erica", "L3-008"},
            {"Doumbia", "Mohamed", "L3-009"},
            {"Gawa", "Daurone Ashley Priscille", "L3-010"},
            {"Kassamba", "Ben Idriss Diaby", "L3-011"},
            {"Konaré", "Habib", "L3-012"},
            {"Koné", "Kignelman Grâce Emmanuella", "L3-013"},
            {"Kuyo", "Obrou Jean-Marie Junior", "L3-014"},
            {"Nda", "Kouassi Marc", "L3-015"},
            {"Ndia", "Emmanuel", "L3-016"},
            {"N'Guessan", "Kouadio Junior", "L3-017"},
            {"Okou", "Konan Christ Kurtis", "L3-018"},
            {"Sanhin", "Koffi Marc Junior", "L3-019"},
            {"Sekongo", "Dotana Moussa", "L3-020"},
            {"Soro", "Dodjo Raphaël", "L3-021"},
            {"Soumahoro", "Fatim Désirée Donalde Roxane", "L3-022"},
            {"Tiehi", "Ella Michelle Désirée", "L3-023"},
            {"Kogoulin", "Touakeusseu Yannick Nathan", "L3-024"}
        };
        for (String[] e : etudiantsL3) {
            Etudiant et = new Etudiant();
            et.setNom(e[0]);
            et.setPrenom(e[1]);
            et.setNumeroMatricule(e[2]);
            et.setClasse(l3dasi);
            etudiantDAO.save(et);
        }

        // 6. Affectations ClasseMatiere
        ClasseMatiere cm1 = new ClasseMatiere();
        cm1.setClasse(l3dasi);
        cm1.setMatiere(uml);
        cm1.setEnseignant(prof1);
        classeMatiereDAO.save(cm1);

        ClasseMatiere cm2 = new ClasseMatiere();
        cm2.setClasse(l3dasi);
        cm2.setMatiere(java);
        cm2.setEnseignant(prof1);
        classeMatiereDAO.save(cm2);

        ClasseMatiere cm3 = new ClasseMatiere();
        cm3.setClasse(l3dasi);
        cm3.setMatiere(bdd);
        cm3.setEnseignant(prof2);
        classeMatiereDAO.save(cm3);
    }
}
