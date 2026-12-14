package com.gestionpresences.bean.enseignant;

import com.gestionpresences.bean.AuthBean;
import com.gestionpresences.model.FichePresence;
import com.gestionpresences.service.ExportService;
import com.gestionpresences.service.FichePresenceService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class HistoriqueBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<FichePresence> fiches;
    private FichePresence ficheSelectionnee;

    @Inject
    private AuthBean authBean;

    @Inject
    private FichePresenceService fichePresenceService;

    @Inject
    private ExportService exportService;

    @PostConstruct
    public void init() {
        Long enseignantId = authBean.getUtilisateurConnecte().getId();
        fiches = fichePresenceService.getFichesByEnseignant(enseignantId);
    }

    public void voirFiche(FichePresence fiche) {
        this.ficheSelectionnee = fichePresenceService.getFicheDetail(fiche.getId());
    }

    public void exporterPDF(FichePresence fiche) throws IOException {
        FichePresence ficheComplete = fichePresenceService.getFicheDetail(fiche.getId());
        byte[] bytes = exportService.exportPDF(ficheComplete);

        FacesContext fc = FacesContext.getCurrentInstance();
        HttpServletResponse response = (HttpServletResponse) fc.getExternalContext().getResponse();
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=fiche_" + fiche.getId() + ".pdf");
        response.setContentLength(bytes.length);
        response.getOutputStream().write(bytes);
        response.getOutputStream().flush();
        fc.responseComplete();
    }

    public void exporterExcel(FichePresence fiche) throws IOException {
        FichePresence ficheComplete = fichePresenceService.getFicheDetail(fiche.getId());
        byte[] bytes = exportService.exportExcel(ficheComplete);

        FacesContext fc = FacesContext.getCurrentInstance();
        HttpServletResponse response = (HttpServletResponse) fc.getExternalContext().getResponse();
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=fiche_" + fiche.getId() + ".xlsx");
        response.setContentLength(bytes.length);
        response.getOutputStream().write(bytes);
        response.getOutputStream().flush();
        fc.responseComplete();
    }

    public List<FichePresence> getFiches() { return fiches; }
    public FichePresence getFicheSelectionnee() { return ficheSelectionnee; }
    public void setFicheSelectionnee(FichePresence ficheSelectionnee) { this.ficheSelectionnee = ficheSelectionnee; }
}
