package biblio.exception;

// Exception unchecked pour les pannes techniques côté persistance (erreur SQL, connexion coupée...).
// La couche métier ne peut pas corriger ce genre de souci, donc on ne l'oblige pas à faire un catch.
public class DaoException extends RuntimeException {

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
