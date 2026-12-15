package com.gestionpresences.dao;

import com.gestionpresences.model.*;
import com.gestionpresences.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    /** Heritage : une seule table, la colonne profil indique la sous-classe a creer. */
    private Utilisateur mapRow(ResultSet rs) throws SQLException {
        Profil profil = Profil.valueOf(rs.getString("profil"));
        Utilisateur u;
        if (profil == Profil.ENSEIGNANT) {
            Enseignant e = new Enseignant();
            e.setEmail(rs.getString("email"));
            e.setTelephone(rs.getString("telephone"));
            e.setActif(rs.getInt("actif") == 1);
            u = e;
        } else {
            u = new Administrateur();
        }
        u.setId(rs.getLong("id"));
        u.setLogin(rs.getString("login"));
        u.setMotDePasseHash(rs.getString("mot_de_passe"));
        u.setSel(rs.getString("sel"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        return u;
    }

    /** Renseigne les colonnes 1 a 9 communes a l'insertion et a la mise a jour. */
    private void remplir(PreparedStatement ps, Utilisateur u) throws SQLException {
        ps.setString(1, u.getLogin());
        ps.setString(2, u.getMotDePasseHash());
        ps.setString(3, u.getSel());
        ps.setString(4, u.getNom());
        ps.setString(5, u.getPrenom());
        ps.setString(6, u.getProfil().name());
        if (u instanceof Enseignant e) {
            ps.setString(7, e.getEmail());
            ps.setString(8, e.getTelephone());
            ps.setInt(9, e.isActif() ? 1 : 0);
        } else {
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
            ps.setInt(9, 1);
        }
    }

    public void save(Utilisateur u) {
        String sql = "INSERT INTO utilisateur (login, mot_de_passe, sel, nom, prenom, profil, email, telephone, actif) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, u);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) u.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new DAOException(e);
        }
    }

    public void update(Utilisateur u) {
        String sql = "UPDATE utilisateur SET login=?, mot_de_passe=?, sel=?, nom=?, prenom=?, profil=?, email=?, telephone=?, actif=? WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            remplir(ps, u);
            ps.setLong(10, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException(e);
        }
    }

    /** Suppression physique : reservee aux tests. L'application desactive les enseignants (voir EnseignantService). */
    public void delete(Long id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM utilisateur WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException(e);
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
            throw new DAOException(e);
        }
    }

    /** Recherche par login (requete preparee). Renvoie aussi les comptes desactives. */
    public Utilisateur findByLogin(String login) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateur WHERE login=?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException(e);
        }
    }

    /** Enseignants dont le compte est actif, par ordre alphabetique. */
    public List<Enseignant> findEnseignantsActifs() {
        List<Enseignant> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM utilisateur WHERE profil='ENSEIGNANT' AND actif=1 ORDER BY nom, prenom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add((Enseignant) mapRow(rs));
        } catch (SQLException e) {
            throw new DAOException(e);
        }
        return list;
    }
}
