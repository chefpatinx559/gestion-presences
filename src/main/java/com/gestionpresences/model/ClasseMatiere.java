// src/main/java/com/gestionpresences/model/ClasseMatiere.java
package com.gestionpresences.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "classe_matiere", uniqueConstraints = @UniqueConstraint(columnNames = {"classe_id", "matiere_id"}))
public class ClasseMatiere implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "classe_id", nullable = false)
    private Classe classe;

    @ManyToOne
    @JoinColumn(name = "matiere_id", nullable = false)
    private Matiere matiere;

    @ManyToOne
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Utilisateur enseignant;

    @OneToMany(mappedBy = "classeMatiere", cascade = CascadeType.ALL)
    private List<FichePresence> fiches = new ArrayList<>();

    public ClasseMatiere() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Classe getClasse() { return classe; }
    public void setClasse(Classe classe) { this.classe = classe; }

    public Matiere getMatiere() { return matiere; }
    public void setMatiere(Matiere matiere) { this.matiere = matiere; }

    public Utilisateur getEnseignant() { return enseignant; }
    public void setEnseignant(Utilisateur enseignant) { this.enseignant = enseignant; }

    public List<FichePresence> getFiches() { return fiches; }
    public void setFiches(List<FichePresence> fiches) { this.fiches = fiches; }
}
