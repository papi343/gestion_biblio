package biblio.exception;

public class BiblioException extends RuntimeException {
    public BiblioException(String message) {
        super(message);
    }

    public BiblioException(String message, Throwable cause) {
        super(message, cause);
    }
}
