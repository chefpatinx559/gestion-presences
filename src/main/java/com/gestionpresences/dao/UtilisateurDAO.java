package com.gestionpresences.dao;

import com.gestionpresences.model.*;
import com.gestionpresences.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    private Utilisateur mapRow(ResultSet rs) throws SQLException {
        String profil = rs.getString("profil");
        Utilisateur u;
        if ("ENSEIGNANT".equals(profil)) {
            Enseignant e = new Enseignant();
            e.setEmail(rs.getString("email"));
            e.setTelephone(rs.getString("telephone"));
            u = e;
        } else {
            u = new Administrateur();
        }
        u.setId(rs.getLong("id"));
        u.setLogin(rs.getString("login"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setSel(rs.getString("sel"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setProfil(Profil.valueOf(profil));
        return u;
    }

    public void save(Utilisateur u) {
        String sql = "INSERT INTO utilisateur (login, mot_de_passe, sel, nom, prenom, profil, email, telephone) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getMotDePasse());
            ps.setString(3, u.getSel());
            ps.setString(4, u.getNom());
            ps.setString(5, u.getPrenom());
            ps.setString(6, u.getProfil().name());
            if (u instanceof Enseignant e) {
                ps.setString(7, e.getEmail());
                ps.setString(8, e.getTelephone());
            } else {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) u.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Utilisateur u) {
        String sql = "UPDATE utilisateur SET login=?, mot_de_passe=?, sel=?, nom=?, prenom=?, profil=?, email=?, telephone=? WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getMotDePasse());
            ps.setString(3, u.getSel());
            ps.setString(4, u.getNom());
            ps.setString(5, u.getPrenom());
            ps.setString(6, u.getProfil().name());
            if (u instanceof Enseignant e) {
                ps.setString(7, e.getEmail());
                ps.setString(8, e.getTelephone());
            } else {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
            }
            ps.setLong(9, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(Long id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM utilisateur WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Utilisateur findById(Long id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateur WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Utilisateur findByLogin(String login) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateur WHERE login=?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Utilisateur> findAllEnseignants() {
        List<Utilisateur> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateur WHERE profil='ENSEIGNANT'");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}
