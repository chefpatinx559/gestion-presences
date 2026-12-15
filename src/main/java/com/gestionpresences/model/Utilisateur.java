package com.gestionpresences.model;

import com.gestionpresences.util.PasswordUtil;

/**
 * Utilisateur de l'application. Classe abstraite, comme dans le diagramme de classes :
 * on ne cree que des Administrateur ou des Enseignant, et chacun donne son profil (RG1).
 */
public abstract class Utilisateur {

    private Long id;
    private String login;
    private String motDePasseHash;
    private String sel;
    private String nom;
    private String prenom;

    protected Utilisateur() {}

    /** Profil de l'utilisateur, fixe par la sous-classe (polymorphisme). */
    public abstract Profil getProfil();

    /** Compare le hachage du mot de passe saisi avec le hachage stocke (PBKDF2). */
    public boolean verifierMotDePasse(String motDePasse) {
        return PasswordUtil.checkPassword(motDePasse, motDePasseHash, sel);
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String motDePasseHash) { this.motDePasseHash = motDePasseHash; }

    public String getSel() { return sel; }
    public void setSel(String sel) { this.sel = sel; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
}
