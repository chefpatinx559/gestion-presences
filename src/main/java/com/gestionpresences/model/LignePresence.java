// src/main/java/com/gestionpresences/model/LignePresence.java
package com.gestionpresences.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "ligne_presence")
public class LignePresence implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String etudiantNom;
    private String etudiantPrenom;
    private String numeroMatricule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPresence statut;

    @ManyToOne
    @JoinColumn(name = "fiche_presence_id")
    private FichePresence fichePresence;

    public LignePresence() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEtudiantNom() { return etudiantNom; }
    public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }

    public String getEtudiantPrenom() { return etudiantPrenom; }
    public void setEtudiantPrenom(String etudiantPrenom) { this.etudiantPrenom = etudiantPrenom; }

    public String getNumeroMatricule() { return numeroMatricule; }
    public void setNumeroMatricule(String numeroMatricule) { this.numeroMatricule = numeroMatricule; }

    public StatutPresence getStatut() { return statut; }
    public void setStatut(StatutPresence statut) { this.statut = statut; }

    public FichePresence getFichePresence() { return fichePresence; }
    public void setFichePresence(FichePresence fichePresence) { this.fichePresence = fichePresence; }
}
