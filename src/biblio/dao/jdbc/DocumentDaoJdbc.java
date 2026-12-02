package biblio.dao.jdbc;

import biblio.dao.DocumentDao;
import biblio.exception.DaoException;
import biblio.models.Document;
import biblio.models.Livre;
import biblio.models.Memoire;
import biblio.models.Revue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Implémentation JDBC du DAO document sur la table polymorphe `document`.
public class DocumentDaoJdbc implements DocumentDao {

    private static final String COLONNES =
            "code, type, titre, annee, auteur, isbn, filiere, numero, nb_exemplaires, exemplaires_disponibles";
    private static final String SQL_PAR_ID = "SELECT " + COLONNES + " FROM document WHERE code = ?";
    private static final String SQL_TOUS = "SELECT " + COLONNES + " FROM document";
    private static final String SQL_RECHERCHE = "SELECT " + COLONNES + " FROM document WHERE titre LIKE ?";
    private static final String SQL_INSERT =
            "INSERT INTO document (" + COLONNES + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE document SET titre = ?, annee = ?, nb_exemplaires = ?, exemplaires_disponibles = ? WHERE code = ?";
    private static final String SQL_DELETE = "DELETE FROM document WHERE code = ?";

    private final FournisseurConnexion fournisseur;

    public DocumentDaoJdbc(FournisseurConnexion fournisseur) {
        this.fournisseur = fournisseur;
    }

    @Override
    public Optional<Document> trouverParId(String code) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_PAR_ID)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versDocument(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur de lecture du document " + code, e);
        }
    }

    @Override
    public List<Document> trouverTous() {
        List<Document> liste = new ArrayList<>();
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_TOUS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(versDocument(rs));
            }
            return liste;
        } catch (SQLException e) {
            throw new DaoException("Erreur de récupération des documents", e);
        }
    }

    @Override
    public List<Document> rechercherParTitre(String motCle) {
        List<Document> liste = new ArrayList<>();
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_RECHERCHE)) {
            ps.setString(1, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(versDocument(rs));
                }
            }
            return liste;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche sur le titre : " + motCle, e);
        }
    }

    @Override
    public void ajouter(Document d) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_INSERT)) {
            ps.setString(1, d.getCode());
            ps.setString(2, d.getType());
            ps.setString(3, d.getTitre());
            ps.setInt(4, d.getAnnee());

            // On laisse à NULL les colonnes propres aux autres sous-types
            if (d instanceof Livre livre) {
                ps.setString(5, livre.getAuteur());
                ps.setString(6, livre.getIsbn());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
            } else if (d instanceof Memoire memoire) {
                ps.setString(5, memoire.getAuteur());
                ps.setNull(6, Types.VARCHAR);
                ps.setString(7, memoire.getFiliere());
                ps.setNull(8, Types.INTEGER);
            } else if (d instanceof Revue revue) {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setInt(8, revue.getNumero());
            } else {
                throw new DaoException("Type de document non supporté : " + d.getClass().getSimpleName());
            }

            ps.setInt(9, d.getNbExemplaires());
            ps.setInt(10, d.getExemplairesDisponibles());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'insertion du document " + d.getCode(), e);
        }
    }

    @Override
    public boolean modifier(Document d) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, d.getTitre());
            ps.setInt(2, d.getAnnee());
            ps.setInt(3, d.getNbExemplaires());
            ps.setInt(4, d.getExemplairesDisponibles());
            ps.setString(5, d.getCode());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur de mise à jour du document " + d.getCode(), e);
        }
    }

    @Override
    public boolean supprimer(String code) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_DELETE)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression du document " + code, e);
        }
    }

    // Recrée l'objet Livre / Memoire / Revue et restaure son nombre exact d'exemplaires disponibles
    static Document versDocument(ResultSet rs) throws SQLException {
        String type = rs.getString("type");
        String code = rs.getString("code");
        String titre = rs.getString("titre");
        int annee = rs.getInt("annee");
        int nbExemplaires = rs.getInt("nb_exemplaires");
        int disponibles = rs.getInt("exemplaires_disponibles");

        Document doc = switch (type.toUpperCase()) {
            case "LIVRE" -> new Livre(code, titre, annee, rs.getString("auteur"), rs.getString("isbn"), nbExemplaires);
            case "MEMOIRE" -> new Memoire(code, titre, annee, rs.getString("auteur"), rs.getString("filiere"));
            case "REVUE" -> new Revue(code, titre, annee, rs.getInt("numero"), nbExemplaires);
            default -> throw new DaoException("Type de document inconnu en base : " + type);
        };
        doc.setExemplairesDisponibles(disponibles);
        return doc;
    }
}
