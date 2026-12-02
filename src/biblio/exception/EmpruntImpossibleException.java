package biblio.exception;

// Exception métier levée lorsqu'une demande d'emprunt est refusée par une règle de gestion.
// Le champ motif permet à la présentation de réagir sans avoir à analyser le texte du message.
public class EmpruntImpossibleException extends BiblioException {

    public enum Motif {
        NON_EMPRUNTABLE,
        INDISPONIBLE,
        QUOTA_ATTEINT,
        RETARD_NON_REGLE,
        DEJA_EMPRUNTE,
        ACCES_REFUSE
    }

    private final Motif motif;

    public EmpruntImpossibleException(Motif motif, String message) {
        super(message);
        this.motif = motif;
    }

    public Motif getMotif() {
        return motif;
    }
}
