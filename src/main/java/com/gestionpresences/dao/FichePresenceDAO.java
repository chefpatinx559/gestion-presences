package com.gestionpresences.dao;

import com.gestionpresences.model.FichePresence;
import com.gestionpresences.model.LignePresence;
import com.gestionpresences.model.StatutPresence;
import com.gestionpresences.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        f.setEnseignantId(JdbcUtils.getNullableLong(rs, "enseignant_id"));
        f.setClasseMatiereId(JdbcUtils.getNullableLong(rs, "classe_matiere_id"));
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
        String sqlFiche = "INSERT INTO fiche_presence (date_heure, enseignant_nom, enseignant_prenom, classe_nom, matiere_nom, validee, enseignant_id, classe_matiere_id) VALUES (?,?,?,?,?,?,?,?)";
        String sqlLigne = "INSERT INTO ligne_presence (etudiant_nom, etudiant_prenom, numero_matricule, statut, fiche_presence_id) VALUES (?,?,?,?,?)";

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlFiche, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, fiche.getDateHeure().format(FORMATTER));
                    ps.setString(2, fiche.getEnseignantNom());
                    ps.setString(3, fiche.getEnseignantPrenom());
                    ps.setString(4, fiche.getClasseNom());
                    ps.setString(5, fiche.getMatiereNom());
                    ps.setInt(6, fiche.getValidee() ? 1 : 0);
                    if (fiche.getEnseignantId() != null) ps.setLong(7, fiche.getEnseignantId());
                    else ps.setNull(7, Types.INTEGER);
                    if (fiche.getClasseMatiereId() != null) ps.setLong(8, fiche.getClasseMatiereId());
                    else ps.setNull(8, Types.INTEGER);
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
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Date du dernier appel fait pour cette classe (toutes matieres confondues) depuis {@code depuis},
     * ou null s'il n'y en a pas. Les fiches dont l'affectation a ete supprimee sont retrouvees par le nom de classe.
     */
    public LocalDateTime findDernierAppelClasseDepuis(Long classeId, String classeNom, LocalDateTime depuis) {
        String sql = """
            SELECT MAX(f.date_heure) FROM fiche_presence f
            LEFT JOIN classe_matiere cm ON f.classe_matiere_id=cm.id
            WHERE (cm.classe_id=? OR f.classe_nom=?) AND f.date_heure>=?
        """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, classeId);
            ps.setString(2, classeNom);
            ps.setString(3, depuis.format(FORMATTER));
            try (ResultSet rs = ps.executeQuery()) {
                String max = rs.next() ? rs.getString(1) : null;
                return max == null ? null : LocalDateTime.parse(max, FORMATTER);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Fiches de l'enseignant qui a fait l'appel, avec leurs lignes
     * (necessaires pour les totaux presents / total affiches dans l'historique).
     */
    public List<FichePresence> findByEnseignant(Long enseignantId) {
        List<FichePresence> list = new ArrayList<>();
        Map<Long, FichePresence> parId = new HashMap<>();
        String sqlFiches = "SELECT * FROM fiche_presence WHERE enseignant_id=? ORDER BY date_heure DESC";
        String sqlLignes = """
            SELECT l.* FROM ligne_presence l
            JOIN fiche_presence f ON l.fiche_presence_id=f.id
            WHERE f.enseignant_id=?
            ORDER BY l.id
        """;
        try (Connection conn = db.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlFiches)) {
                ps.setLong(1, enseignantId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        FichePresence f = mapRow(rs);
                        list.add(f);
                        parId.put(f.getId(), f);
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlLignes)) {
                ps.setLong(1, enseignantId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LignePresence l = mapLigneRow(rs);
                        FichePresence f = parId.get(l.getFichePresenceId());
                        if (f != null) f.getLignesPresence().add(l);
                    }
                }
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
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM ligne_presence WHERE fiche_presence_id=? ORDER BY id")) {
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
