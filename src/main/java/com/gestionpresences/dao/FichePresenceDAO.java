package com.gestionpresences.dao;

import com.gestionpresences.model.FichePresence;
import com.gestionpresences.model.LignePresence;
import com.gestionpresences.model.StatutPresence;
import com.gestionpresences.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FichePresenceDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private FichePresence mapRow(ResultSet rs) throws SQLException {
        FichePresence f = new FichePresence();
        f.setId(rs.getLong("id"));
        f.setDateHeure(LocalDateTime.parse(rs.getString("date_heure"), FORMATTER));
        f.setEnseignantNom(rs.getString("enseignant_nom"));
        f.setEnseignantPrenom(rs.getString("enseignant_prenom"));
        f.setClasseNom(rs.getString("classe_nom"));
        f.setMatiereNom(rs.getString("matiere_nom"));
        f.setValidee(rs.getInt("validee") == 1);
        f.setClasseMatiereId(rs.getLong("classe_matiere_id"));
        return f;
    }

    private LignePresence mapLigneRow(ResultSet rs) throws SQLException {
        LignePresence l = new LignePresence();
        l.setId(rs.getLong("id"));
        l.setEtudiantNom(rs.getString("etudiant_nom"));
        l.setEtudiantPrenom(rs.getString("etudiant_prenom"));
        l.setNumeroMatricule(rs.getString("numero_matricule"));
        l.setStatut(StatutPresence.valueOf(rs.getString("statut")));
        l.setFichePresenceId(rs.getLong("fiche_presence_id"));
        return l;
    }

    public void save(FichePresence fiche) {
        String sqlFiche = "INSERT INTO fiche_presence (date_heure, enseignant_nom, enseignant_prenom, classe_nom, matiere_nom, validee, classe_matiere_id) VALUES (?,?,?,?,?,?,?)";
        String sqlLigne = "INSERT INTO ligne_presence (etudiant_nom, etudiant_prenom, numero_matricule, statut, fiche_presence_id) VALUES (?,?,?,?,?)";

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlFiche, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, fiche.getDateHeure().format(FORMATTER));
                ps.setString(2, fiche.getEnseignantNom());
                ps.setString(3, fiche.getEnseignantPrenom());
                ps.setString(4, fiche.getClasseNom());
                ps.setString(5, fiche.getMatiereNom());
                ps.setInt(6, fiche.getValidee() ? 1 : 0);
                if (fiche.getClasseMatiereId() != null) ps.setLong(7, fiche.getClasseMatiereId());
                else ps.setNull(7, Types.INTEGER);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) fiche.setId(keys.getLong(1));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlLigne, Statement.RETURN_GENERATED_KEYS)) {
                for (LignePresence ligne : fiche.getLignesPresence()) {
                    ps.setString(1, ligne.getEtudiantNom());
                    ps.setString(2, ligne.getEtudiantPrenom());
                    ps.setString(3, ligne.getNumeroMatricule());
                    ps.setString(4, ligne.getStatut().name());
                    ps.setLong(5, fiche.getId());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) ligne.setId(keys.getLong(1));
                    }
                    ligne.setFichePresenceId(fiche.getId());
                }
            }
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<FichePresence> findByEnseignant(Long enseignantId) {
        List<FichePresence> list = new ArrayList<>();
        String sql = """
            SELECT f.* FROM fiche_presence f
            JOIN classe_matiere cm ON f.classe_matiere_id=cm.id
            WHERE cm.enseignant_id=?
            ORDER BY f.date_heure DESC
        """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, enseignantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public FichePresence findByIdWithLignes(Long ficheId) {
        FichePresence fiche = null;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM fiche_presence WHERE id=?")) {
            ps.setLong(1, ficheId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) fiche = mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        if (fiche != null) {
            try (Connection conn = db.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM ligne_presence WHERE fiche_presence_id=?")) {
                ps.setLong(1, ficheId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) fiche.getLignesPresence().add(mapLigneRow(rs));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return fiche;
    }
}
