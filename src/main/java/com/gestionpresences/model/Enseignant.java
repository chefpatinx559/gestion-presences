package com.gestionpresences.model;

public class Enseignant extends Utilisateur {

    private String email;
    private String telephone;

    public Enseignant() {
        setProfil(Profil.ENSEIGNANT);
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    @Override
    public String toString() { return getPrenom() + " " + getNom(); }
}
