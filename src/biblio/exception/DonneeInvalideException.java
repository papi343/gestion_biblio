package biblio.exception;

// Levée quand une donnée ne respecte pas les invariants du modèle (ISBN invalide, email mal formé, etc.).
public class DonneeInvalideException extends RuntimeException {

    public DonneeInvalideException(String message) {
        super(message);
    }
}
