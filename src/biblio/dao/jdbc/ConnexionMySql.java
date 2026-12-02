package biblio.dao.jdbc;

import biblio.exception.DaoException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Ouvre des connexions JDBC vers MySQL à partir de paramètres externalisés (db.properties).
public class ConnexionMySql implements FournisseurConnexion {

    private final String url;
    private final String utilisateur;
    private final String motDePasse;

    public ConnexionMySql(String url, String utilisateur, String motDePasse) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
    }

    // Charge les identifiants depuis un fichier .properties présent dans le classpath (src/)
    public static ConnexionMySql depuisFichier(String ressource) {
        Properties props = new Properties();
        try (InputStream in = ConnexionMySql.class.getClassLoader().getResourceAsStream(ressource)) {
            if (in == null) {
                throw new FileNotFoundException("Fichier introuvable dans le classpath : " + ressource);
            }
            props.load(in);
            return new ConnexionMySql(
                    props.getProperty("db.url"),
                    props.getProperty("db.user"),
                    props.getProperty("db.password")
            );
        } catch (IOException e) {
            throw new DaoException("Impossible de lire le fichier de configuration : " + ressource, e);
        }
    }

    @Override
    public Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }
}
