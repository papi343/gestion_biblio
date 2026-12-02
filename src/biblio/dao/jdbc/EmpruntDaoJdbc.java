package biblio.dao.jdbc;

import biblio.dao.EmpruntDao;
import biblio.exception.DaoException;
import biblio.models.Adherent;
import biblio.models.Document;
import biblio.models.Emprunt;
import biblio.models.Enseignant;
import biblio.models.Etudiant;
import biblio.models.Livre;
import biblio.models.Memoire;
import biblio.models.Revue;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Implémentation JDBC du DAO emprunt avec gestion manuelle des transactions (RG9)
// et jointures SQL directes pour éviter le problème des requêtes N+1.
public class EmpruntDaoJdbc implements EmpruntDao {

    // Une seule requête avec double JOIN récupère l'emprunt, son adhérent et son document d'un coup
    private static final String SQL_SELECT_BASE =
            "SELECT e.id, e.date_emprunt, e.date_retour_prevue, e.date_retour_effective, " +
            "a.matricule, a.type AS a_type, a.nom, a.prenom, a.email, a.niveau, a.departement, " +
            "d.code, d.type AS d_type, d.titre, d.annee, d.auteur, d.isbn, d.filiere, d.numero, " +
            "d.nb_exemplaires, d.exemplaires_disponibles " +
            "FROM emprunt e " +
            "JOIN adherent a ON e.matricule = a.matricule " +
            "JOIN document d ON e.code_document = d.code ";

    private static final String SQL_INSERT =
            "INSERT INTO emprunt (matricule, code_document, date_emprunt, date_retour_prevue) VALUES (?, ?, ?, ?)";

    // La condition `exemplaires_disponibles > 0` empêche deux emprunts simultanés de faire passer le stock en négatif
    private static final String SQL_STOCK_MOINS =
            "UPDATE document SET exemplaires_disponibles = exemplaires_disponibles - 1 " +
            "WHERE code = ? AND exemplaires_disponibles > 0";

    private static final String SQL_RETOUR_UPDATE =
            "UPDATE emprunt SET date_retour_effective = ? WHERE id = ? AND date_retour_effective IS NULL";

    private static final String SQL_STOCK_PLUS =
            "UPDATE document SET exemplaires_disponibles = exemplaires_disponibles + 1 " +
            "WHERE code = ? AND exemplaires_disponibles < nb_exemplaires";

    private final FournisseurConnexion fournisseur;

    public EmpruntDaoJdbc(FournisseurConnexion fournisseur) {
        this.fournisseur = fournisseur;
    }

    @Override
    public void enregistrerEmprunt(Emprunt e) {
        try (Connection cx = fournisseur.getConnexion()) {
            // On désactive l'auto-commit pour que l'INSERT et la baisse de stock soient atomiques
            cx.setAutoCommit(false);
            try (PreparedStatement ins = cx.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement stock = cx.prepareStatement(SQL_STOCK_MOINS)) {

                ins.setString(1, e.getAdherent().getMatricule());
                ins.setString(2, e.getDocument().getCode());
                ins.setDate(3, Date.valueOf(e.getDateEmprunt()));
                ins.setDate(4, Date.valueOf(e.getDateRetourPrevue()));
                ins.executeUpdate();

                stock.setString(1, e.getDocument().getCode());
                int lignesModifiees = stock.executeUpdate();
                if (lignesModifiees == 0) {
                    throw new DaoException("Stock épuisé pour le document " + e.getDocument().getCode());
                }

                // On récupère l'ID auto-incrémenté par MySQL pour le reporter dans l'objet Java
                try (ResultSet cles = ins.getGeneratedKeys()) {
                    if (cles.next()) {
                        e.setId(cles.getInt(1));
                    }
                }

                cx.commit();
                // On synchronise aussi l'état de l'objet Document en mémoire après le commit réussi
                e.getDocument().sortirExemplaire();
            } catch (SQLException | RuntimeException ex) {
                cx.rollback();
                throw ex;
            } finally {
                cx.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DaoException("Échec de l'enregistrement de l'emprunt", ex);
        }
    }

    @Override
    public void enregistrerRetour(Emprunt e) {
        try (Connection cx = fournisseur.getConnexion()) {
            cx.setAutoCommit(false);
            try (PreparedStatement upd = cx.prepareStatement(SQL_RETOUR_UPDATE);
                 PreparedStatement stock = cx.prepareStatement(SQL_STOCK_PLUS)) {

                upd.setDate(1, Date.valueOf(e.getDateRetourEffective()));
                upd.setInt(2, e.getId());
                if (upd.executeUpdate() == 0) {
                    throw new DaoException("Emprunt introuvable ou déjà retourné : ID " + e.getId());
                }

                stock.setString(1, e.getDocument().getCode());
                if (stock.executeUpdate() == 0) {
                    throw new DaoException("Impossible de réincrémenter le stock du document " + e.getDocument().getCode());
                }

                cx.commit();
                e.getDocument().rentrerExemplaire();
            } catch (SQLException | RuntimeException ex) {
                cx.rollback();
                throw ex;
            } finally {
                cx.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DaoException("Échec de l'enregistrement du retour", ex);
        }
    }

    @Override
    public Optional<Emprunt> trouverParId(int id) {
        String sql = SQL_SELECT_BASE + "WHERE e.id = ?";
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versEmprunt(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la lecture de l'emprunt n°" + id, e);
        }
    }

    @Override
    public List<Emprunt> trouverEnCoursParAdherent(String matricule) {
        String sql = SQL_SELECT_BASE + "WHERE e.matricule = ? AND e.date_retour_effective IS NULL";
        return executerRequeteListe(sql, matricule);
    }

    @Override
    public List<Emprunt> trouverEnCours() {
        String sql = SQL_SELECT_BASE + "WHERE e.date_retour_effective IS NULL";
        return executerRequeteListe(sql, null);
    }

    @Override
    public List<Emprunt> trouverTous() {
        return executerRequeteListe(SQL_SELECT_BASE, null);
    }

    private List<Emprunt> executerRequeteListe(String sql, String parametre) {
        List<Emprunt> liste = new ArrayList<>();
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            if (parametre != null) {
                ps.setString(1, parametre);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(versEmprunt(rs));
                }
            }
            return liste;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des emprunts", e);
        }
    }

    private Emprunt versEmprunt(ResultSet rs) throws SQLException {
        // Reconstruction de l'adhérent à partir des colonnes aliasées
        String aType = rs.getString("a_type");
        Adherent adherent = "ETUDIANT".equalsIgnoreCase(aType)
                ? new Etudiant(rs.getString("matricule"), rs.getString("nom"),
                        rs.getString("prenom"), rs.getString("email"), rs.getString("niveau"))
                : new Enseignant(rs.getString("matricule"), rs.getString("nom"),
                        rs.getString("prenom"), rs.getString("email"), rs.getString("departement"));

        // Reconstruction du document et de son stock actuel
        String dType = rs.getString("d_type");
        int nbEx = rs.getInt("nb_exemplaires");
        int dispo = rs.getInt("exemplaires_disponibles");
        Document document = switch (dType.toUpperCase()) {
            case "LIVRE" -> new Livre(rs.getString("code"), rs.getString("titre"), rs.getInt("annee"),
                    rs.getString("auteur"), rs.getString("isbn"), nbEx);
            case "MEMOIRE" -> new Memoire(rs.getString("code"), rs.getString("titre"), rs.getInt("annee"),
                    rs.getString("auteur"), rs.getString("filiere"));
            case "REVUE" -> new Revue(rs.getString("code"), rs.getString("titre"), rs.getInt("annee"),
                    rs.getInt("numero"), nbEx);
            default -> throw new DaoException("Type de document inconnu : " + dType);
        };
        document.setExemplairesDisponibles(dispo);

        Date dateRetourSql = rs.getDate("date_retour_effective");
        LocalDate dateRetourEffective = dateRetourSql != null ? dateRetourSql.toLocalDate() : null;

        return new Emprunt(
                rs.getInt("id"),
                adherent,
                document,
                rs.getDate("date_emprunt").toLocalDate(),
                rs.getDate("date_retour_prevue").toLocalDate(),
                dateRetourEffective
        );
    }
}
