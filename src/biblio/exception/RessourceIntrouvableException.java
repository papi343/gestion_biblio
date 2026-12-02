package biblio.exception;

// Levée lorsqu'un adhérent, un document ou un emprunt demandé n'existe pas.
public class RessourceIntrouvableException extends BiblioException {

    public RessourceIntrouvableException(String typeRessource, Object identifiant) {
        super(typeRessource + " introuvable : " + identifiant);
    }
}
