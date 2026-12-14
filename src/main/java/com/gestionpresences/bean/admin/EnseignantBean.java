package com.gestionpresences.bean.admin;

import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Profil;
import com.gestionpresences.service.EnseignantService;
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
public class EnseignantBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Enseignant> enseignants;
    private Enseignant enseignantCourant;
    private String motDePasseInitial;
    private boolean modeEdition;

    @Inject
    private EnseignantService enseignantService;

    @PostConstruct
    public void init() {
        chargerEnseignants();
        prepareNouveau();
    }

    public void chargerEnseignants() {
        enseignants = enseignantService.findAll();
    }

    public void prepareNouveau() {
        enseignantCourant = new Enseignant();
        enseignantCourant.setProfil(Profil.ENSEIGNANT);
        motDePasseInitial = "";
        modeEdition = false;
    }

    public void prepareModification(Enseignant e) {
        this.enseignantCourant = e;
        this.motDePasseInitial = "";
        this.modeEdition = true;
    }

    public void sauvegarder() {
        try {
            if (modeEdition) {
                enseignantService.mettreAJour(enseignantCourant);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Enseignant modifié avec succès"));
            } else {
                enseignantService.creerEnseignant(enseignantCourant, motDePasseInitial);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Enseignant créé avec succès"));
            }
            chargerEnseignants();
            prepareNouveau();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", e.getMessage()));
        }
    }

    public void supprimer(Enseignant e) {
        try {
            enseignantService.supprimer(e.getId());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Enseignant supprimé avec succès"));
            chargerEnseignants();
        } catch (Exception ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", ex.getMessage()));
        }
    }

    public List<Enseignant> getEnseignants() { return enseignants; }
    public Enseignant getEnseignantCourant() { return enseignantCourant; }
    public void setEnseignantCourant(Enseignant enseignantCourant) { this.enseignantCourant = enseignantCourant; }
    public String getMotDePasseInitial() { return motDePasseInitial; }
    public void setMotDePasseInitial(String motDePasseInitial) { this.motDePasseInitial = motDePasseInitial; }
    public boolean isModeEdition() { return modeEdition; }
}
