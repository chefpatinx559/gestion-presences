package com.gestionpresences.bean.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.service.ClasseService;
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
public class ClasseBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Classe> classes;
    private Classe classeCourante;
    private boolean modeEdition;

    @Inject
    private ClasseService classeService;

    @PostConstruct
    public void init() {
        chargerClasses();
        prepareNouvelle();
    }

    public void chargerClasses() {
        classes = classeService.findAll();
    }

    public void prepareNouvelle() {
        classeCourante = new Classe();
        modeEdition = false;
    }

    public void prepareModification(Classe c) {
        this.classeCourante = c;
        this.modeEdition = true;
    }

    public void sauvegarder() {
        try {
            if (modeEdition) {
                classeService.mettreAJour(classeCourante);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Classe modifiée avec succès"));
            } else {
                classeService.creer(classeCourante);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Classe créée avec succès"));
            }
            chargerClasses();
            prepareNouvelle();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", e.getMessage()));
        }
    }

    public void supprimer(Classe c) {
        try {
            classeService.supprimer(c.getId());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Classe supprimée avec succès"));
            chargerClasses();
        } catch (Exception ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", ex.getMessage()));
        }
    }

    public List<Classe> getClasses() { return classes; }
    public Classe getClasseCourante() { return classeCourante; }
    public void setClasseCourante(Classe classeCourante) { this.classeCourante = classeCourante; }
    public boolean isModeEdition() { return modeEdition; }
}
