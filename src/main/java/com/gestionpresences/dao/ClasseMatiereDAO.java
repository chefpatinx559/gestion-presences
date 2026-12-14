package com.gestionpresences.dao;

import com.gestionpresences.model.*;
import com.gestionpresences.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClasseMatiereDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    private ClasseMatiere mapRow(ResultSet rs) throws SQLException {
        ClasseMatiere cm = new ClasseMatiere();
        cm.setId(rs.getLong("cm_id"));
        cm.setClasseId(rs.getLong("classe_id"));
        cm.setMatiereId(rs.getLong("matiere_id"));
        cm.setEnseignantId(rs.getLong("enseignant_id"));

        Classe c = new Classe();
        c.setId(rs.getLong("c_id"));
        c.setNom(rs.getString("c_nom"));
        c.setNiveau(rs.getString("c_niveau"));
        cm.setClasse(c);

        Matiere m = new Matiere();
        m.setId(rs.getLong("m_id"));
        m.setNom(rs.getString("m_nom"));
        m.setCode(rs.getString("m_code"));
        cm.setMatiere(m);

        Utilisateur u;
        String profil = rs.getString("u_profil");
        if ("ENSEIGNANT".equals(profil)) {
            Enseignant e = new Enseignant();
            e.setEmail(rs.getString("u_email"));
            e.setTelephone(rs.getString("u_telephone"));
            u = e;
        } else {
            u = new Administrateur();
        }
        u.setId(rs.getLong("u_id"));
        u.setLogin(rs.getString("u_login"));
        u.setNom(rs.getString("u_nom"));
        u.setPrenom(rs.getString("u_prenom"));
        u.setProfil(Profil.valueOf(profil));
        cm.setEnseignant(u);

        return cm;
    }

    private static final String SELECT_FULL = """
        SELECT cm.id AS cm_id, cm.classe_id, cm.matiere_id, cm.enseignant_id,
               c.id AS c_id, c.nom AS c_nom, c.niveau AS c_niveau,
               m.id AS m_id, m.nom AS m_nom, m.code AS m_code,
               u.id AS u_id, u.login AS u_login, u.nom AS u_nom, u.prenom AS u_prenom,
               u.profil AS u_profil, u.email AS u_email, u.telephone AS u_telephone
        FROM classe_matiere cm
        JOIN classe c ON cm.classe_id=c.id
        JOIN matiere m ON cm.matiere_id=m.id
        JOIN utilisateur u ON cm.enseignant_id=u.id
    """;

    public void save(ClasseMatiere cm) {
        String sql = "INSERT INTO classe_matiere (classe_id, matiere_id, enseignant_id) VALUES (?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cm.getClasseId());
            ps.setLong(2, cm.getMatiereId());
            ps.setLong(3, cm.getEnseignantId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) cm.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(ClasseMatiere cm) {
        String sql = "UPDATE classe_matiere SET classe_id=?, matiere_id=?, enseignant_id=? WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cm.getClasseId());
            ps.setLong(2, cm.getMatiereId());
            ps.setLong(3, cm.getEnseignantId());
            ps.setLong(4, cm.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Supprime l'affectation. Les fiches de presence deja faites sont conservees :
     * elles gardent leurs informations (classe, matiere, enseignant) mais ne pointent plus
     * vers l'affectation supprimee.
     */
    public void delete(Long id) {
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement detach = conn.prepareStatement(
                         "UPDATE fiche_presence SET classe_matiere_id=NULL WHERE classe_matiere_id=?");
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM classe_matiere WHERE id=?")) {
                detach.setLong(1, id);
                detach.executeUpdate();
                ps.setLong(1, id);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int countByClasse(Long classeId) {
        return count("SELECT COUNT(*) FROM classe_matiere WHERE classe_id=?", classeId);
    }

    public int countByMatiere(Long matiereId) {
        return count("SELECT COUNT(*) FROM classe_matiere WHERE matiere_id=?", matiereId);
    }

    public int countByEnseignant(Long enseignantId) {
        return count("SELECT COUNT(*) FROM classe_matiere WHERE enseignant_id=?", enseignantId);
    }

    private int count(String sql, Long id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public ClasseMatiere findById(Long id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_FULL + " WHERE cm.id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public ClasseMatiere findByClasseAndMatiere(Long classeId, Long matiereId) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_FULL + " WHERE cm.classe_id=? AND cm.matiere_id=?")) {
            ps.setLong(1, classeId);
            ps.setLong(2, matiereId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<ClasseMatiere> findByEnseignant(Long enseignantId) {
        List<ClasseMatiere> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_FULL + " WHERE cm.enseignant_id=?")) {
            ps.setLong(1, enseignantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<ClasseMatiere> findByClasseAndEnseignant(Long classeId, Long enseignantId) {
        List<ClasseMatiere> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_FULL + " WHERE cm.classe_id=? AND cm.enseignant_id=?")) {
            ps.setLong(1, classeId);
            ps.setLong(2, enseignantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<ClasseMatiere> findByClasseId(Long classeId) {
        List<ClasseMatiere> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_FULL + " WHERE cm.classe_id=?")) {
            ps.setLong(1, classeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<ClasseMatiere> findAll() {
        List<ClasseMatiere> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_FULL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}
