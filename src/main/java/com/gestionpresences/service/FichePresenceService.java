package com.gestionpresences.service;

import com.gestionpresences.dao.FichePresenceDAO;
import com.gestionpresences.dto.LigneAppelDTO;
import com.gestionpresences.model.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FichePresenceService {

    /** Apres un appel, la classe ne peut pas avoir de nouvel appel avant ce delai (une seance dure 2h30). */
    public static final Duration DELAI_ENTRE_APPELS = Duration.ofHours(2);

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH'h'mm");

    private final FichePresenceDAO fichePresenceDAO;

    public FichePresenceService(FichePresenceDAO fichePresenceDAO) {
        this.fichePresenceDAO = fichePresenceDAO;
    }

    /**
     * Heure a partir de laquelle un nouvel appel sera possible pour cette classe,
     * ou null si l'appel est possible maintenant.
     */
    public LocalDateTime prochainAppelPossible(Classe classe, LocalDateTime maintenant) {
        LocalDateTime dernier = fichePresenceDAO.findDernierAppelClasseDepuis(
                classe.getId(), classe.getNom(), maintenant.minus(DELAI_ENTRE_APPELS));
        if (dernier == null) return null;
        LocalDateTime prochain = dernier.plus(DELAI_ENTRE_APPELS);
        return prochain.isAfter(maintenant) ? prochain : null;
    }

    /** Message expliquant pourquoi l'appel est indisponible, ou null s'il est possible. */
    public String motifAppelIndisponible(Classe classe, LocalDateTime maintenant) {
        LocalDateTime prochain = prochainAppelPossible(classe, maintenant);
        if (prochain == null) return null;
        return "L'appel de la classe " + classe.getNom() + " a déjà été fait à "
                + prochain.minus(DELAI_ENTRE_APPELS).format(HEURE)
                + ". Prochain appel possible à " + prochain.format(HEURE) + ".";
    }

    public FichePresence enregistrerFiche(ClasseMatiere cm, Utilisateur enseignant, List<LigneAppelDTO> lignes) {
        LocalDateTime maintenant = LocalDateTime.now();
        String motif = motifAppelIndisponible(cm.getClasse(), maintenant);
        if (motif != null) throw new MetierException(motif);

        FichePresence fiche = new FichePresence();
        fiche.setDateHeure(maintenant);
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
