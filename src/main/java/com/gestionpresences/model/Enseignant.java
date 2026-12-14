// src/main/java/com/gestionpresences/model/Enseignant.java
package com.gestionpresences.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("ENSEIGNANT")
public class Enseignant extends Utilisateur {

    private static final long serialVersionUID = 1L;

    private String email;
    private String telephone;

    @OneToMany(mappedBy = "enseignant")
    private List<ClasseMatiere> classesMatieres = new ArrayList<>();

    public Enseignant() {
        setProfil(Profil.ENSEIGNANT);
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public List<ClasseMatiere> getClassesMatieres() { return classesMatieres; }
    public void setClassesMatieres(List<ClasseMatiere> classesMatieres) { this.classesMatieres = classesMatieres; }
}
