package biblio.service.regle;

import biblio.exception.EmpruntImpossibleException;
import biblio.exception.EmpruntImpossibleException.Motif;

// RG5 : au moins un exemplaire doit être disponible en rayon pour autoriser le prêt.
public class RegleDisponibilite implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt d) throws EmpruntImpossibleException {
        if (!d.document().estDisponible()) {
            throw new EmpruntImpossibleException(
                    Motif.INDISPONIBLE,
                    "« " + d.document().getTitre() + " » : aucun exemplaire disponible"
            );
        }
    }
}
