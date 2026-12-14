package com.gestionpresences.model;

public class Utilisateur {

    private Long id;
    private String login;
    private String motDePasse;
    private String sel;
    private String nom;
    private String prenom;
    private Profil profil;

    public Utilisateur() {}

    public String getFullName() {
        return prenom + " " + nom;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getSel() { return sel; }
    public void setSel(String sel) { this.sel = sel; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public Profil getProfil() { return profil; }
    public void setProfil(Profil profil) { this.profil = profil; }
}
