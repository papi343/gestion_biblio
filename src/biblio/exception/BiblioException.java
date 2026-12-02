package biblio.exception;

// Exception mère (checked) pour les erreurs métier prévisibles de la bibliothèque.
// On force l'appelant à les gérer proprement (ex: affichage d'un message clair à l'utilisateur).
public class BiblioException extends Exception {

    public BiblioException(String message) {
        super(message);
    }

    public BiblioException(String message, Throwable cause) {
        super(message, cause);
    }
}
