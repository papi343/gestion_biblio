package biblio.dao.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

// Abstraction qui fournit une connexion JDBC.
// Permet aux DAO de ne pas dépendre directement de DriverManager (on pourrait brancher un pool sans rien casser).
@FunctionalInterface
public interface FournisseurConnexion {
    Connection getConnexion() throws SQLException;
}
