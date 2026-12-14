package com.gestionpresences.bean.admin;

import com.gestionpresences.model.Matiere;
import com.gestionpresences.service.MatiereService;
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
public class MatiereBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Matiere> matieres;
    private Matiere matiereCourante;
    private boolean modeEdition;

    @Inject
    private MatiereService matiereService;

    @PostConstruct
    public void init() {
        chargerMatieres();
        prepareNouvelle();
    }

    public void chargerMatieres() {
        matieres = matiereService.findAll();
    }

    public void prepareNouvelle() {
        matiereCourante = new Matiere();
        modeEdition = false;
    }

    public void prepareModification(Matiere m) {
        this.matiereCourante = m;
        this.modeEdition = true;
    }

    public void sauvegarder() {
        try {
            if (modeEdition) {
                matiereService.mettreAJour(matiereCourante);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Matière modifiée avec succès"));
            } else {
                matiereService.creer(matiereCourante);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Matière créée avec succès"));
            }
            chargerMatieres();
            prepareNouvelle();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", e.getMessage()));
        }
    }

    public void supprimer(Matiere m) {
        try {
            matiereService.supprimer(m.getId());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Matière supprimée avec succès"));
            chargerMatieres();
        } catch (Exception ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", ex.getMessage()));
        }
    }

    public List<Matiere> getMatieres() { return matieres; }
    public Matiere getMatiereCourante() { return matiereCourante; }
    public void setMatiereCourante(Matiere matiereCourante) { this.matiereCourante = matiereCourante; }
    public boolean isModeEdition() { return modeEdition; }
}
