package com.gestionpresences.service;

import com.gestionpresences.dao.FichePresenceDAO;
import com.gestionpresences.dto.LigneAppelDTO;
import com.gestionpresences.model.*;

import java.time.LocalDateTime;
import java.util.List;

public class FichePresenceService {

    private final FichePresenceDAO fichePresenceDAO;

    public FichePresenceService(FichePresenceDAO fichePresenceDAO) {
        this.fichePresenceDAO = fichePresenceDAO;
    }

    public FichePresence enregistrerFiche(ClasseMatiere cm, Utilisateur enseignant, List<LigneAppelDTO> lignes) {
        FichePresence fiche = new FichePresence();
        fiche.setDateHeure(LocalDateTime.now());
        fiche.setEnseignantNom(enseignant.getNom());
        fiche.setEnseignantPrenom(enseignant.getPrenom());
        fiche.setEnseignantId(enseignant.getId());
        fiche.setClasseNom(cm.getClasse().getNom());
        fiche.setMatiereNom(cm.getMatiere().getNom());
        fiche.setClasseMatiere(cm);
        fiche.setValidee(true);

        for (LigneAppelDTO dto : lignes) {
            LignePresence ligne = new LignePresence();
            ligne.setEtudiantNom(dto.getNom());
            ligne.setEtudiantPrenom(dto.getPrenom());
            ligne.setNumeroMatricule(dto.getMatricule());
            ligne.setStatut(dto.isPresent() ? StatutPresence.PRESENT : StatutPresence.ABSENT);
            fiche.getLignesPresence().add(ligne);
        }

        fichePresenceDAO.save(fiche);
        return fiche;
    }

    public List<FichePresence> getFichesByEnseignant(Long enseignantId) {
        return fichePresenceDAO.findByEnseignant(enseignantId);
    }

    public FichePresence getFicheDetail(Long ficheId) {
        return fichePresenceDAO.findByIdWithLignes(ficheId);
    }
}
