package com.gestionpresences.model;

public class Administrateur extends Utilisateur {

    @Override
    public Profil getProfil() {
        return Profil.ADMINISTRATEUR;
    }
}
