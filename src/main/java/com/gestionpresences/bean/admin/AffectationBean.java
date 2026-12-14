package com.gestionpresences.bean.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.ClasseMatiere;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Matiere;
import com.gestionpresences.service.ClasseMatiereService;
import com.gestionpresences.service.ClasseService;
import com.gestionpresences.service.EnseignantService;
import com.gestionpresences.service.MatiereService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named
@ViewScoped
public class AffectationBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<ClasseMatiere> affectations;
    private List<Classe> classes;
    private List<Matiere> matieres;
    private List<Enseignant> enseignants;

    private Long classeIdSelectionnee;
    private Long matiereIdSelectionnee;
    private Long enseignantIdSelectionne;

    @Inject
    private ClasseMatiereService classeMatiereService;

    @Inject
    private ClasseService classeService;

    @Inject
    private MatiereService matiereService;

    @Inject
    private EnseignantService enseignantService;

    @PostConstruct
    public void init() {
        chargerAffectations();
        classes = classeService.findAll();
        matieres = new ArrayList<>();
        enseignants = enseignantService.findAll();
    }

    public void chargerAffectations() {
        affectations = classeMatiereService.findAll();
    }

    public void onClasseChange() {
        if (classeIdSelectionnee != null) {
            matieres = matiereService.findAll();
        } else {
            matieres = new ArrayList<>();
        }
    }

    public void affecter() {
        try {
            classeMatiereService.affecter(classeIdSelectionnee, matiereIdSelectionnee, enseignantIdSelectionne);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Affectation enregistrée"));
            chargerAffectations();
            classeIdSelectionnee = null;
            matiereIdSelectionnee = null;
            enseignantIdSelectionne = null;
            matieres = new ArrayList<>();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", e.getMessage()));
        }
    }

    public void supprimerAffectation(ClasseMatiere cm) {
        try {
            classeMatiereService.supprimerAffectation(cm.getId());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Affectation supprimée"));
            chargerAffectations();
        } catch (Exception ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", ex.getMessage()));
        }
    }

    public List<ClasseMatiere> getAffectations() { return affectations; }
    public List<Classe> getClasses() { return classes; }
    public List<Matiere> getMatieres() { return matieres; }
    public List<Enseignant> getEnseignants() { return enseignants; }
    public Long getClasseIdSelectionnee() { return classeIdSelectionnee; }
    public void setClasseIdSelectionnee(Long classeIdSelectionnee) { this.classeIdSelectionnee = classeIdSelectionnee; }
    public Long getMatiereIdSelectionnee() { return matiereIdSelectionnee; }
    public void setMatiereIdSelectionnee(Long matiereIdSelectionnee) { this.matiereIdSelectionnee = matiereIdSelectionnee; }
    public Long getEnseignantIdSelectionne() { return enseignantIdSelectionne; }
    public void setEnseignantIdSelectionne(Long enseignantIdSelectionne) { this.enseignantIdSelectionne = enseignantIdSelectionne; }
}
