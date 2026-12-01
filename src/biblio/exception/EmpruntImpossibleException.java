package biblio.exception;

public class EmpruntImpossibleException extends RuntimeException {

    public enum Motif {
        NON_EMPRUNTABLE,
        INDISPONIBLE,
        QUOTA_ATTEINT,
        RETARD_NON_REGLE,
        DEJA_EMPRUNTE,
        ACCES_REFUSE
    }

    private  final  Motif motif;
        public EmpruntImpossibleException(Motif motif,String message) {
        super(message);
        this.motif = motif;
    }

    public Motif getMotif() {
        return motif;
    }
}
