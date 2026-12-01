package biblio.exception;

public class RessourceIntrouvableException extends RuntimeException {
    public RessourceIntrouvableException(String typeRessource , Object identifiant) {
        super(typeRessource +"introuvable "+ identifiant);
    }
}
