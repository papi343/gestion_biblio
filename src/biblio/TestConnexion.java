package biblio;

import biblio.dao.jdbc.ConnexionMySql;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Petit programme autonome pour vérifier rapidement que MySQL répond et que le driver JDBC est bien chargé.
public class TestConnexion {

    public static void main(String[] args) {
        ConnexionMySql fournisseur = ConnexionMySql.depuisFichier("db.properties");

        // try-with-resources ferme automatiquement ResultSet, Statement puis Connection (ordre inverse)
        try (Connection cx = fournisseur.getConnexion();
             Statement st = cx.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM document")) {

            if (rs.next()) {
                System.out.println("Connexion réussie : " + rs.getInt(1) + " documents en base.");
            }
            System.out.println("Pilote : " + cx.getMetaData().getDriverName()
                    + " " + cx.getMetaData().getDriverVersion());

        } catch (SQLException e) {
            System.err.println("Échec de connexion : " + e.getMessage());
            System.err.println("SQLState = " + e.getSQLState() + ", code = " + e.getErrorCode());
        }
    }
}
