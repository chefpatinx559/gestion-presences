// src/main/java/com/gestionpresences/model/Administrateur.java
package com.gestionpresences.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class Administrateur extends Utilisateur {

    private static final long serialVersionUID = 1L;

    public Administrateur() {
        setProfil(Profil.ADMIN);
    }
}
