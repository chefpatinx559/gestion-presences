package com.gestionpresences.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FichePresence {

    private Long id;
    private LocalDateTime dateHeure;
    private String enseignantNom;
    private String enseignantPrenom;
    private String classeNom;
    private String matiereNom;
    private Boolean validee = true;
    private Long enseignantId;
    private Long classeMatiereId;
    private ClasseMatiere classeMatiere;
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

    public Long getEnseignantId() { return enseignantId; }
    public void setEnseignantId(Long enseignantId) { this.enseignantId = enseignantId; }

    public Long getClasseMatiereId() { return classeMatiereId; }
    public void setClasseMatiereId(Long classeMatiereId) { this.classeMatiereId = classeMatiereId; }

    public ClasseMatiere getClasseMatiere() { return classeMatiere; }
    public void setClasseMatiere(ClasseMatiere classeMatiere) {
        this.classeMatiere = classeMatiere;
        if (classeMatiere != null) this.classeMatiereId = classeMatiere.getId();
    }

    public List<LignePresence> getLignesPresence() { return lignesPresence; }
    public void setLignesPresence(List<LignePresence> lignesPresence) { this.lignesPresence = lignesPresence; }

    /** Ajoute une ligne a la fiche (composition : la ligne appartient a cette fiche). */
    public void ajouterLigne(LignePresence ligne) {
        ligne.setFichePresenceId(id);
        lignesPresence.add(ligne);
    }

    public int getNombrePresents() {
        return (int) lignesPresence.stream().filter(l -> l.getStatut() == StatutPresence.PRESENT).count();
    }

    public int getNombreAbsents() {
        return getTotalEtudiants() - getNombrePresents();
    }

    public int getTotalEtudiants() {
        return lignesPresence.size();
    }
}
