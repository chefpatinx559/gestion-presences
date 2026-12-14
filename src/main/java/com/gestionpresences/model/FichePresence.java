// src/main/java/com/gestionpresences/model/FichePresence.java
package com.gestionpresences.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fiche_presence")
public class FichePresence implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    private String enseignantNom;
    private String enseignantPrenom;
    private String classeNom;
    private String matiereNom;

    @Column(nullable = false)
    private Boolean validee = true;

    @ManyToOne
    @JoinColumn(name = "classe_matiere_id")
    private ClasseMatiere classeMatiere;

    @OneToMany(mappedBy = "fichePresence", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LignePresence> lignesPresence = new ArrayList<>();

    public FichePresence() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public String getEnseignantNom() { return enseignantNom; }
    public void setEnseignantNom(String enseignantNom) { this.enseignantNom = enseignantNom; }

    public String getEnseignantPrenom() { return enseignantPrenom; }
    public void setEnseignantPrenom(String enseignantPrenom) { this.enseignantPrenom = enseignantPrenom; }

    public String getClasseNom() { return classeNom; }
    public void setClasseNom(String classeNom) { this.classeNom = classeNom; }

    public String getMatiereNom() { return matiereNom; }
    public void setMatiereNom(String matiereNom) { this.matiereNom = matiereNom; }

    public Boolean getValidee() { return validee; }
    public void setValidee(Boolean validee) { this.validee = validee; }

    public ClasseMatiere getClasseMatiere() { return classeMatiere; }
    public void setClasseMatiere(ClasseMatiere classeMatiere) { this.classeMatiere = classeMatiere; }

    public List<LignePresence> getLignesPresence() { return lignesPresence; }
    public void setLignesPresence(List<LignePresence> lignesPresence) { this.lignesPresence = lignesPresence; }

    public long getNombrePresents() {
        return lignesPresence.stream().filter(l -> l.getStatut() == StatutPresence.PRESENT).count();
    }

    public int getTotalEtudiants() {
        return lignesPresence.size();
    }
}
