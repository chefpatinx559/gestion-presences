package com.gestionpresences.util;

import com.gestionpresences.model.*;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Startup
@Singleton
public class DataInitializer {

    @PersistenceContext(unitName = "gestionPresencesPU")
    private EntityManager em;

    @PostConstruct
    public void init() {
        Long count = em.createQuery("SELECT COUNT(u) FROM Utilisateur u WHERE u.profil = :p", Long.class)
                .setParameter("p", Profil.ADMIN)
                .getSingleResult();
        if (count > 0) return;

        // 1. Administrateur par défaut
        Administrateur admin = new Administrateur();
        admin.setLogin("admin");
        admin.setMotDePasse(BCryptUtil.hashPassword("admin123"));
        admin.setNom("Administrateur");
        admin.setPrenom("Système");
        admin.setProfil(Profil.ADMIN);
        em.persist(admin);

        // 2. Classes
        Classe l3dasi = new Classe();
        l3dasi.setNom("L3 DASI");
        l3dasi.setNiveau("Licence 3");
        em.persist(l3dasi);

        Classe l2info = new Classe();
        l2info.setNom("L2 INFO");
        l2info.setNiveau("Licence 2");
        em.persist(l2info);

        // 3. Matières
        Matiere uml = new Matiere();
        uml.setNom("UML");
        uml.setCode("UML-301");
        em.persist(uml);

        Matiere java = new Matiere();
        java.setNom("Java");
        java.setCode("JAVA-301");
        em.persist(java);

        Matiere bdd = new Matiere();
        bdd.setNom("Base de données");
        bdd.setCode("BDD-201");
        em.persist(bdd);

        // 4. Enseignants
        Enseignant prof1 = new Enseignant();
        prof1.setLogin("prof.martin");
        prof1.setNom("Martin");
        prof1.setPrenom("Jean");
        prof1.setMotDePasse(BCryptUtil.hashPassword("prof123"));
        prof1.setProfil(Profil.ENSEIGNANT);
        prof1.setEmail("j.martin@ecole.ci");
        prof1.setTelephone("0101010101");
        em.persist(prof1);

        Enseignant prof2 = new Enseignant();
        prof2.setLogin("prof.dupont");
        prof2.setNom("Dupont");
        prof2.setPrenom("Marie");
        prof2.setMotDePasse(BCryptUtil.hashPassword("prof123"));
        prof2.setProfil(Profil.ENSEIGNANT);
        prof2.setEmail("m.dupont@ecole.ci");
        prof2.setTelephone("0202020202");
        em.persist(prof2);

        // 5. Étudiants dans L3 DASI
        String[][] etudiantsL3 = {
            {"Kouassi", "Ama", "L3-001"},
            {"Traoré", "Ibrahima", "L3-002"},
            {"Bamba", "Fatou", "L3-003"},
            {"Koné", "Moussa", "L3-004"},
            {"Diallo", "Aminata", "L3-005"},
            {"Ouédraogo", "Seydou", "L3-006"},
            {"N'Guessan", "Marie", "L3-007"},
            {"Coulibaly", "Lamine", "L3-008"},
            {"Yao", "Éric", "L3-009"},
            {"Touré", "Hawa", "L3-010"}
        };
        for (String[] e : etudiantsL3) {
            Etudiant et = new Etudiant();
            et.setNom(e[0]);
            et.setPrenom(e[1]);
            et.setNumeroMatricule(e[2]);
            et.setClasse(l3dasi);
            em.persist(et);
        }

        // 6. Affectations ClasseMatiere
        ClasseMatiere cm1 = new ClasseMatiere();
        cm1.setClasse(l3dasi);
        cm1.setMatiere(uml);
        cm1.setEnseignant(prof1);
        em.persist(cm1);

        ClasseMatiere cm2 = new ClasseMatiere();
        cm2.setClasse(l3dasi);
        cm2.setMatiere(java);
        cm2.setEnseignant(prof1);
        em.persist(cm2);

        ClasseMatiere cm3 = new ClasseMatiere();
        cm3.setClasse(l3dasi);
        cm3.setMatiere(bdd);
        cm3.setEnseignant(prof2);
        em.persist(cm3);
    }
}
