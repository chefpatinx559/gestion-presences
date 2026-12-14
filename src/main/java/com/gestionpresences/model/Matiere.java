// src/main/java/com/gestionpresences/model/Matiere.java
package com.gestionpresences.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "matiere")
public class Matiere implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(unique = true, nullable = false)
    private String code;

    @OneToMany(mappedBy = "matiere")
    private List<ClasseMatiere> classesMatieres = new ArrayList<>();

    public Matiere() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public List<ClasseMatiere> getClassesMatieres() { return classesMatieres; }
    public void setClassesMatieres(List<ClasseMatiere> classesMatieres) { this.classesMatieres = classesMatieres; }
}
