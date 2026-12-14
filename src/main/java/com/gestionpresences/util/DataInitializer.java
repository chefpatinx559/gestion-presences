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
            {"Abletto", "David", "26-ESATIC0291KK"},
            {"Bossomtchy", "Kouakou Sylvain", "26-ESATIC0230MP"},
            {"Coulibaly", "Ami Grâce Pauline", "26-ESATIC0223HJ"},
            {"Coulibaly", "Yenin Mariam", "26-ESATIC0280GV"},
            {"Diaby", "Aminat Massonoura", "26-ESATIC0212WL"},
            {"Didia", "Dem Aminata", "26-ESATIC0282IC"},
            {"Dohi", "Kelani Jaurès David", "26-ESATIC0297TT"},
            {"Doho", "Beh Samira Erica", "26-ESATIC0245CV"},
            {"Doumbia", "Mohamed", "26-ESATIC0220XF"},
            {"Gawa", "Daurone Ashley Priscille", "26-ESATIC0213OP"},
            {"Kassamba", "Ben Idriss Diaby", "26-ESATIC0203SG"},
            {"Kogoulin", "Touakeusseu Yannick Nathan", "26-ESATIC0274ZD"},
            {"Konaré", "Habib", "26-ESATIC0268UP"},
            {"Koné", "Kignelman Grâce Emmanuella", "26-ESATIC0264NC"},
            {"Kuyo", "Obrou Jean-Marie Junior", "26-ESATIC0275VX"},
            {"Nda", "Kouassi Marc", "26-ESATIC0237HR"},
            {"Ndia", "Emmanuel", "26-ESATIC0228LJ"},
            {"N'Guessan", "Kouadio Junior", "26-ESATIC0298WJ"},
            {"Okou", "Konan Christ Kurtis", "26-ESATIC0278AK"},
            {"Sanhin", "Koffi Marc Junior", "26-ESATIC0287SI"},
            {"Sekongo", "Dotana Moussa", "26-ESATIC0295QS"},
            {"Soro", "Dodjo Raphaël", "26-ESATIC0210VI"},
            {"Soumahoro", "Fatim Désirée Donalde Roxane", "26-ESATIC0254EG"},
            {"Tiehi", "Ella Michelle Désirée", "26-ESATIC0273UP"},
            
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
