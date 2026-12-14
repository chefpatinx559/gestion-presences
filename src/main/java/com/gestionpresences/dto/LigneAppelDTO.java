package com.gestionpresences.dto;

import java.io.Serializable;

public class LigneAppelDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String nom;
    private String prenom;
    private String matricule;
    private boolean present;

    public LigneAppelDTO() {}

    public LigneAppelDTO(Long id, String nom, String prenom, String matricule) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.matricule = matricule;
        this.present = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public boolean isPresent() { return present; }
    public void setPresent(boolean present) { this.present = present; }
}
