package com.gestionpresences.ui;

import com.gestionpresences.dao.*;
import com.gestionpresences.service.*;

public class ServiceFactory {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final ClasseDAO classeDAO = new ClasseDAO();
    private final MatiereDAO matiereDAO = new MatiereDAO();
    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final ClasseMatiereDAO classeMatiereDAO = new ClasseMatiereDAO();
    private final FichePresenceDAO fichePresenceDAO = new FichePresenceDAO();

    private final AuthService authService = new AuthService(utilisateurDAO);
    private final ClasseService classeService = new ClasseService(classeDAO, etudiantDAO, classeMatiereDAO);
    private final MatiereService matiereService = new MatiereService(matiereDAO, classeMatiereDAO);
    private final EtudiantService etudiantService = new EtudiantService(etudiantDAO);
    private final EnseignantService enseignantService = new EnseignantService(utilisateurDAO, classeMatiereDAO);
    private final ClasseMatiereService classeMatiereService = new ClasseMatiereService(classeMatiereDAO, utilisateurDAO);
    private final FichePresenceService fichePresenceService = new FichePresenceService(fichePresenceDAO, classeMatiereDAO, etudiantDAO);
    private final ExportService exportService = new ExportService();

    public AuthService getAuthService() { return authService; }
    public ClasseService getClasseService() { return classeService; }
    public MatiereService getMatiereService() { return matiereService; }
    public EtudiantService getEtudiantService() { return etudiantService; }
    public EnseignantService getEnseignantService() { return enseignantService; }
    public ClasseMatiereService getClasseMatiereService() { return classeMatiereService; }
    public FichePresenceService getFichePresenceService() { return fichePresenceService; }
    public ExportService getExportService() { return exportService; }

    public UtilisateurDAO getUtilisateurDAO() { return utilisateurDAO; }
    public ClasseDAO getClasseDAO() { return classeDAO; }
    public MatiereDAO getMatiereDAO() { return matiereDAO; }
    public EtudiantDAO getEtudiantDAO() { return etudiantDAO; }
    public ClasseMatiereDAO getClasseMatiereDAO() { return classeMatiereDAO; }
}
