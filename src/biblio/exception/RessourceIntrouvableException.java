package biblio.exception;

public class RessourceIntrouvableException extends BiblioException {
    public RessourceIntrouvableException(String typeRessource, Object identifiant) {
        super(typeRessource + " introuvable : " + identifiant);
    }
}
