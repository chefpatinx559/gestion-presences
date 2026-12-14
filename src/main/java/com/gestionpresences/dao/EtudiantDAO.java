package com.gestionpresences.dao;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.Etudiant;
import com.gestionpresences.util.DatabaseManager;

import java.sql.*;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class EtudiantDAO {

    /**
     * Ordre alphabetique francais : nom puis prenom, sans tenir compte des accents,
     * des majuscules ni des apostrophes (N'Guessan se range comme NGuessan).
     * SQLite trie octet par octet, d'ou le tri fait en Java.
     */
    public static final Comparator<Etudiant> ORDRE_ALPHABETIQUE;
    static {
        Collator fr = Collator.getInstance(Locale.FRENCH);
        fr.setStrength(Collator.PRIMARY);
        Comparator<String> texte = Comparator.comparing(
                (String s) -> s == null ? "" : s.replace("'", "").replace("’", ""), fr);
        ORDRE_ALPHABETIQUE = Comparator.comparing(Etudiant::getNom, texte)
                .thenComparing(Etudiant::getPrenom, texte);
    }

    private final DatabaseManager db = DatabaseManager.getInstance();

    private Etudiant mapRow(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setId(rs.getLong("id"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setNumeroMatricule(rs.getString("numero_matricule"));
        e.setClasseId(JdbcUtils.getNullableLong(rs, "classe_id"));
        return e;
    }

    private Etudiant mapRowWithClasse(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setId(rs.getLong("e_id"));
        e.setNom(rs.getString("e_nom"));
        e.setPrenom(rs.getString("e_prenom"));
        e.setNumeroMatricule(rs.getString("e_matricule"));
        e.setClasseId(JdbcUtils.getNullableLong(rs, "e_classe_id"));
        Long classeId = JdbcUtils.getNullableLong(rs, "c_id");
        if (classeId != null) {
            Classe c = new Classe();
            c.setId(classeId);
            c.setNom(rs.getString("c_nom"));
            c.setNiveau(rs.getString("c_niveau"));
            e.setClasse(c);
        }
        return e;
    }

    private static final String SELECT_WITH_CLASSE = """
        SELECT e.id AS e_id, e.nom AS e_nom, e.prenom AS e_prenom,
               e.numero_matricule AS e_matricule, e.classe_id AS e_classe_id,
               c.id AS c_id, c.nom AS c_nom, c.niveau AS c_niveau
        FROM etudiant e LEFT JOIN classe c ON e.classe_id=c.id
    """;

    public void save(Etudiant e) {
        String sql = "INSERT INTO etudiant (nom, prenom, numero_matricule, classe_id) VALUES (?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getNumeroMatricule());
            if (e.getClasseId() != null) ps.setLong(4, e.getClasseId());
            else ps.setNull(4, Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setId(keys.getLong(1));
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void update(Etudiant e) {
        String sql = "UPDATE etudiant SET nom=?, prenom=?, numero_matricule=?, classe_id=? WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getNumeroMatricule());
            if (e.getClasseId() != null) ps.setLong(4, e.getClasseId());
            else ps.setNull(4, Types.INTEGER);
            ps.setLong(5, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void delete(Long id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM etudiant WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Etudiant findById(Long id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_WITH_CLASSE + " WHERE e.id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRowWithClasse(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Etudiant> findByClasse(Long classeId) {
        List<Etudiant> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_WITH_CLASSE + " WHERE e.classe_id=?")) {
            ps.setLong(1, classeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowWithClasse(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        list.sort(ORDRE_ALPHABETIQUE);
        return list;
    }

    public List<Etudiant> findAll() {
        List<Etudiant> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_WITH_CLASSE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRowWithClasse(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        list.sort(ORDRE_ALPHABETIQUE);
        return list;
    }

    public int countByClasse(Long classeId) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM etudiant WHERE classe_id=?")) {
            ps.setLong(1, classeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Etudiant findByMatricule(String matricule) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_WITH_CLASSE + " WHERE e.numero_matricule=?")) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRowWithClasse(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
