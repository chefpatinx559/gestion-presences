package com.gestionpresences.model;

public class LignePresence {

    private Long id;
    private String etudiantNom;
    private String etudiantPrenom;
    private String numeroMatricule;
    private StatutPresence statut;
    private Long fichePresenceId;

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

    public Long getFichePresenceId() { return fichePresenceId; }
    public void setFichePresenceId(Long fichePresenceId) { this.fichePresenceId = fichePresenceId; }
}
