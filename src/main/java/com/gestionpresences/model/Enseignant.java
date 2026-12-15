package com.gestionpresences.model;

public class Enseignant extends Utilisateur {

    private String email;
    private String telephone;
    /** Faux quand l'administrateur a supprime le compte : suppression logique, les fiches restent. */
    private boolean actif = true;

    @Override
    public Profil getProfil() {
        return Profil.ENSEIGNANT;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    @Override
    public String toString() { return getNomComplet(); }
}
