package com.gestionpresences.model;

public class Etudiant {

    private Long id;
    private String nom;
    private String prenom;
    private String numeroMatricule;
    /** Classe de l'etudiant : obligatoire (multiplicite 1, RG4). */
    private Long classeId;
    private Classe classe;

    public Etudiant() {}

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNumeroMatricule() { return numeroMatricule; }
    public void setNumeroMatricule(String numeroMatricule) { this.numeroMatricule = numeroMatricule; }

    public Long getClasseId() { return classeId; }
    public void setClasseId(Long classeId) { this.classeId = classeId; }

    public Classe getClasse() { return classe; }
    public void setClasse(Classe classe) {
        this.classe = classe;
        if (classe != null) this.classeId = classe.getId();
    }
}
