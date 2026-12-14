package com.gestionpresences.bean.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.Etudiant;
import com.gestionpresences.service.ClasseService;
import com.gestionpresences.service.EtudiantService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class EtudiantBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Etudiant> etudiants;
    private Etudiant etudiantCourant;
    private List<Classe> classes;
    private Long classeIdSelectionnee;
    private boolean modeEdition;

    @Inject
    private EtudiantService etudiantService;

    @Inject
    private ClasseService classeService;

    @PostConstruct
    public void init() {
        chargerEtudiants();
        classes = classeService.findAll();
        prepareNouvelEtudiant();
    }

    public void chargerEtudiants() {
        etudiants = etudiantService.findAll();
    }

    public void prepareNouvelEtudiant() {
        etudiantCourant = new Etudiant();
        classeIdSelectionnee = null;
        modeEdition = false;
    }

    public void prepareModification(Etudiant e) {
        this.etudiantCourant = e;
        this.classeIdSelectionnee = (e.getClasse() != null) ? e.getClasse().getId() : null;
        this.modeEdition = true;
    }

    public void sauvegarder() {
        try {
            if (classeIdSelectionnee != null) {
                Classe classe = classeService.findById(classeIdSelectionnee);
                etudiantCourant.setClasse(classe);
            }
            if (modeEdition) {
                etudiantService.mettreAJour(etudiantCourant);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Étudiant modifié avec succès"));
            } else {
                etudiantService.creerEtudiant(etudiantCourant);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Étudiant créé avec succès"));
            }
            chargerEtudiants();
            prepareNouvelEtudiant();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", e.getMessage()));
        }
    }

    public void supprimer(Etudiant e) {
        try {
            etudiantService.supprimer(e.getId());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Étudiant supprimé avec succès"));
            chargerEtudiants();
        } catch (Exception ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", ex.getMessage()));
        }
    }

    public List<Etudiant> getEtudiants() { return etudiants; }
    public Etudiant getEtudiantCourant() { return etudiantCourant; }
    public void setEtudiantCourant(Etudiant etudiantCourant) { this.etudiantCourant = etudiantCourant; }
    public List<Classe> getClasses() { return classes; }
    public Long getClasseIdSelectionnee() { return classeIdSelectionnee; }
    public void setClasseIdSelectionnee(Long classeIdSelectionnee) { this.classeIdSelectionnee = classeIdSelectionnee; }
    public boolean isModeEdition() { return modeEdition; }
}
