package com.gestionpresences.service;

import com.gestionpresences.dao.ClasseMatiereDAO;
import com.gestionpresences.dao.EtudiantDAO;
import com.gestionpresences.dao.FichePresenceDAO;
import com.gestionpresences.dto.LigneAppelDTO;
import com.gestionpresences.model.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Appel et fiches de presence (F10 a F15).
 * Les regles d'acces (RG8, RG14, RG15) sont verifiees ici, et pas seulement par les ecrans :
 * un ecran ne peut pas les contourner.
 */
public class FichePresenceService {

    /** Apres un appel, la classe ne peut pas avoir de nouvel appel avant ce delai (une seance dure 2h30). */
    public static final Duration DELAI_ENTRE_APPELS = Duration.ofHours(2);

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH'h'mm");

    private final FichePresenceDAO fichePresenceDAO;
    private final ClasseMatiereDAO classeMatiereDAO;
    private final EtudiantDAO etudiantDAO;

    public FichePresenceService(FichePresenceDAO fichePresenceDAO, ClasseMatiereDAO classeMatiereDAO,
                                EtudiantDAO etudiantDAO) {
        this.fichePresenceDAO = fichePresenceDAO;
        this.classeMatiereDAO = classeMatiereDAO;
        this.etudiantDAO = etudiantDAO;
    }

    /**
     * Verifie que l'utilisateur est un enseignant actif (RG15) et que ce couple classe-matiere
     * lui est attribue (RG8). L'affectation est relue en base : une reaffectation faite entre-temps
     * par l'administrateur est donc prise en compte.
     * @return l'affectation a jour
     */
    public ClasseMatiere verifierAttribution(Utilisateur utilisateur, ClasseMatiere affectation) {
        if (!(utilisateur instanceof Enseignant enseignant) || !enseignant.isActif()) {
            throw new MetierException("Seul un enseignant peut faire l'appel.");
        }
        ClasseMatiere cm = affectation == null || affectation.getId() == null ? null
                : classeMatiereDAO.findById(affectation.getId());
        if (cm == null || !Objects.equals(cm.getEnseignantId(), enseignant.getId())) {
            throw new MetierException("Cette matière ne vous est pas attribuée dans cette classe.");
        }
        return cm;
    }

    /** Liste d'appel : les etudiants inscrits dans la classe au moment de l'appel (RG9), par ordre alphabetique. */
    public List<Etudiant> listerEtudiants(Utilisateur enseignant, ClasseMatiere affectation) {
        ClasseMatiere cm = verifierAttribution(enseignant, affectation);
        return etudiantDAO.findByClasse(cm.getClasseId());
    }

    /**
     * Heure a partir de laquelle un nouvel appel sera possible pour cette classe,
     * ou null si l'appel est possible maintenant (RG16).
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

    /**
     * Enregistre l'appel : fiche datee, libelles copies (RG12, RG13) et une ligne par etudiant,
     * present si coche, absent sinon (RG10). Fiche et lignes sont enregistrees en une transaction.
     */
    public FichePresence enregistrerAppel(Utilisateur enseignant, ClasseMatiere affectation, List<LigneAppelDTO> presences) {
        ClasseMatiere cm = verifierAttribution(enseignant, affectation);
        if (presences == null || presences.isEmpty()) {
            throw new MetierException("La liste d'appel est vide : aucun étudiant dans cette classe.");
        }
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

        for (LigneAppelDTO dto : presences) {
            LignePresence ligne = new LignePresence();
            ligne.setEtudiantNom(dto.getNom());
            ligne.setEtudiantPrenom(dto.getPrenom());
            ligne.setNumeroMatricule(dto.getMatricule());
            ligne.setStatut(dto.isPresent() ? StatutPresence.PRESENT : StatutPresence.ABSENT);
            fiche.ajouterLigne(ligne);
        }

        fichePresenceDAO.save(fiche);
        return fiche;
    }

    /** Historique : uniquement les fiches de cet enseignant (RG14). */
    public List<FichePresence> getFichesByEnseignant(Long enseignantId) {
        return fichePresenceDAO.findByEnseignant(enseignantId);
    }

    /** Detail d'une fiche, refuse si elle n'a pas ete faite par cet enseignant (RG14). */
    public FichePresence getFicheDetail(Utilisateur enseignant, Long ficheId) {
        FichePresence fiche = fichePresenceDAO.findByIdWithLignes(ficheId);
        if (fiche == null) return null;
        if (enseignant == null || !Objects.equals(fiche.getEnseignantId(), enseignant.getId())) {
            throw new MetierException("Vous ne pouvez consulter que vos propres fiches de présence.");
        }
        return fiche;
    }
}
