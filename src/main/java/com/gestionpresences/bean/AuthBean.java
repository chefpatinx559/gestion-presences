package com.gestionpresences.bean;

import com.gestionpresences.model.Profil;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.service.AuthService;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class AuthBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String login;
    private String motDePasse;
    private Utilisateur utilisateurConnecte;

    @Inject
    private AuthService authService;

    public String login() {
        Utilisateur u = authService.authentifier(login, motDePasse);
        if (u == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur",
                            "Identifiant ou mot de passe incorrect"));
            return null;
        }
        this.utilisateurConnecte = u;
        if (u.getProfil() == Profil.ADMIN) {
            return "/admin/dashboard?faces-redirect=true";
        } else {
            return "/enseignant/dashboard?faces-redirect=true";
        }
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login?faces-redirect=true";
    }

    public boolean isAdmin() {
        return utilisateurConnecte != null && utilisateurConnecte.getProfil() == Profil.ADMIN;
    }

    public boolean isEnseignant() {
        return utilisateurConnecte != null && utilisateurConnecte.getProfil() == Profil.ENSEIGNANT;
    }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public Utilisateur getUtilisateurConnecte() { return utilisateurConnecte; }
    public void setUtilisateurConnecte(Utilisateur utilisateurConnecte) { this.utilisateurConnecte = utilisateurConnecte; }
}
