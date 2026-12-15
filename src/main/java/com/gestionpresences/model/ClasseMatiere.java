package com.gestionpresences.model;

public class ClasseMatiere {

    private Long id;
    private Long classeId;
    private Long matiereId;
    /** Enseignant designe (0..1) : null tant que la matiere n'a pas encore d'enseignant. */
    private Long enseignantId;
    private Classe classe;
    private Matiere matiere;
    private Enseignant enseignant;

    public ClasseMatiere() {}

    /** Vrai si un enseignant est designe pour cette matiere dans cette classe. */
    public boolean estAttribue() {
        return enseignantId != null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getClasseId() { return classeId; }
    public void setClasseId(Long classeId) { this.classeId = classeId; }

    public Long getMatiereId() { return matiereId; }
    public void setMatiereId(Long matiereId) { this.matiereId = matiereId; }

    public Long getEnseignantId() { return enseignantId; }
    public void setEnseignantId(Long enseignantId) { this.enseignantId = enseignantId; }

    public Classe getClasse() { return classe; }
    public void setClasse(Classe classe) {
        this.classe = classe;
        if (classe != null) this.classeId = classe.getId();
    }

    public Matiere getMatiere() { return matiere; }
    public void setMatiere(Matiere matiere) {
        this.matiere = matiere;
        if (matiere != null) this.matiereId = matiere.getId();
    }

    public Enseignant getEnseignant() { return enseignant; }
    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
        this.enseignantId = enseignant == null ? null : enseignant.getId();
    }
}
