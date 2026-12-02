package biblio.dao.jdbc;

import biblio.dao.AdherentDao;
import biblio.exception.DaoException;
import biblio.models.Adherent;
import biblio.models.Enseignant;
import biblio.models.Etudiant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Implémentation JDBC (sans ORM) du DAO adhérent sur la table unique `adherent`.
public class AdherentDaoJdbc implements AdherentDao {

    private static final String COLONNES = "matricule, type, nom, prenom, email, niveau, departement";
    private static final String SQL_PAR_ID = "SELECT " + COLONNES + " FROM adherent WHERE matricule = ?";
    private static final String SQL_TOUS = "SELECT " + COLONNES + " FROM adherent ORDER BY nom, prenom";
    private static final String SQL_INSERT = "INSERT INTO adherent (" + COLONNES + ") VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE adherent SET nom = ?, prenom = ?, email = ? WHERE matricule = ?";
    private static final String SQL_DELETE = "DELETE FROM adherent WHERE matricule = ?";

    private final FournisseurConnexion fournisseur;

    public AdherentDaoJdbc(FournisseurConnexion fournisseur) {
        this.fournisseur = fournisseur;
    }

    @Override
    public Optional<Adherent> trouverParId(String matricule) {
        // PreparedStatement protège contre les injections SQL en séparant la requête des valeurs
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_PAR_ID)) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versAdherent(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur de lecture de l'adhérent " + matricule, e);
        }
    }

    @Override
    public List<Adherent> trouverTous() {
        List<Adherent> resultat = new ArrayList<>();
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_TOUS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultat.add(versAdherent(rs));
            }
            return resultat;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des adhérents", e);
        }
    }

    @Override
    public void ajouter(Adherent a) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_INSERT)) {
            ps.setString(1, a.getMatricule());
            ps.setString(2, a.getType());
            ps.setString(3, a.getNom());
            ps.setString(4, a.getPrenom());
            ps.setString(5, a.getEmail());

            // Table unique : on renseigne uniquement la colonne qui correspond à la sous-classe
            if (a instanceof Etudiant etudiant) {
                ps.setString(6, etudiant.getNiveau());
                ps.setNull(7, Types.VARCHAR);
            } else if (a instanceof Enseignant enseignant) {
                ps.setNull(6, Types.VARCHAR);
                ps.setString(7, enseignant.getDepartement());
            } else {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout de l'adhérent " + a.getMatricule(), e);
        }
    }

    @Override
    public boolean modifier(Adherent a) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, a.getNom());
            ps.setString(2, a.getPrenom());
            ps.setString(3, a.getEmail());
            ps.setString(4, a.getMatricule());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la mise à jour de l'adhérent " + a.getMatricule(), e);
        }
    }

    @Override
    public boolean supprimer(String matricule) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_DELETE)) {
            ps.setString(1, matricule);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de l'adhérent " + matricule, e);
        }
    }

    // Reconstruit la bonne sous-classe Java à partir de la colonne discriminante `type`
    static Adherent versAdherent(ResultSet rs) throws SQLException {
        String type = rs.getString("type");
        String matricule = rs.getString("matricule");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");

        if ("ETUDIANT".equalsIgnoreCase(type)) {
            return new Etudiant(matricule, nom, prenom, email, rs.getString("niveau"));
        }
        if ("ENSEIGNANT".equalsIgnoreCase(type)) {
            return new Enseignant(matricule, nom, prenom, email, rs.getString("departement"));
        }
        throw new DaoException("Type d'adhérent inconnu en base : " + type);
    }
}
