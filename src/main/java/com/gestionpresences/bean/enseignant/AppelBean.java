package com.gestionpresences.bean.enseignant;

import com.gestionpresences.bean.AuthBean;
import com.gestionpresences.dto.LigneAppelDTO;
import com.gestionpresences.model.*;
import com.gestionpresences.service.ClasseMatiereService;
import com.gestionpresences.service.EtudiantService;
import com.gestionpresences.service.FichePresenceService;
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
public class AppelBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Classe> classesAttribuees;
    private List<Matiere> matieresAttribuees;
    private List<LigneAppelDTO> lignesAppel;

    private Long classeIdSelectionnee;
    private Long matiereIdSelectionnee;

    @Inject
    private AuthBean authBean;

    @Inject
    private ClasseMatiereService classeMatiereService;

    @Inject
    private EtudiantService etudiantService;

    @Inject
    private FichePresenceService fichePresenceService;

    @PostConstruct
    public void init() {
        Long enseignantId = authBean.getUtilisateurConnecte().getId();
        classesAttribuees = classeMatiereService.getClassesByEnseignant(enseignantId);
        matieresAttribuees = new ArrayList<>();
        lignesAppel = new ArrayList<>();
    }

    public void onClasseChange() {
        if (classeIdSelectionnee != null) {
            Long enseignantId = authBean.getUtilisateurConnecte().getId();
            matieresAttribuees = classeMatiereService.getMatieresByEnseignantAndClasse(enseignantId, classeIdSelectionnee);
        } else {
            matieresAttribuees = new ArrayList<>();
        }
        lignesAppel = new ArrayList<>();
        matiereIdSelectionnee = null;
    }

    public void onMatiereChange() {
        if (classeIdSelectionnee != null && matiereIdSelectionnee != null) {
            List<Etudiant> etudiants = etudiantService.getEtudiantsByClasse(classeIdSelectionnee);
            lignesAppel = new ArrayList<>();
            for (Etudiant e : etudiants) {
                lignesAppel.add(new LigneAppelDTO(e.getId(), e.getNom(), e.getPrenom(), e.getNumeroMatricule()));
            }
        } else {
            lignesAppel = new ArrayList<>();
        }
    }

    public void validerAppel() {
        try {
            if (classeIdSelectionnee == null || matiereIdSelectionnee == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Attention",
                                "Veuillez sélectionner une classe et une matière"));
                return;
            }

            ClasseMatiere cm = classeMatiereService.findByClasseAndMatiere(classeIdSelectionnee, matiereIdSelectionnee);
            if (cm == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Affectation introuvable"));
                return;
            }

            fichePresenceService.enregistrerFiche(cm, authBean.getUtilisateurConnecte(), lignesAppel);

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Succès", "Appel enregistré avec succès"));

            classeIdSelectionnee = null;
            matiereIdSelectionnee = null;
            matieresAttribuees = new ArrayList<>();
            lignesAppel = new ArrayList<>();

        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", e.getMessage()));
        }
    }

    public List<Classe> getClassesAttribuees() { return classesAttribuees; }
    public List<Matiere> getMatieresAttribuees() { return matieresAttribuees; }
    public List<LigneAppelDTO> getLignesAppel() { return lignesAppel; }
    public Long getClasseIdSelectionnee() { return classeIdSelectionnee; }
    public void setClasseIdSelectionnee(Long classeIdSelectionnee) { this.classeIdSelectionnee = classeIdSelectionnee; }
    public Long getMatiereIdSelectionnee() { return matiereIdSelectionnee; }
    public void setMatiereIdSelectionnee(Long matiereIdSelectionnee) { this.matiereIdSelectionnee = matiereIdSelectionnee; }
}
