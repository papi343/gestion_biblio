package biblio.service.regle;

import biblio.exception.EmpruntImpossibleException;
import biblio.exception.EmpruntImpossibleException.Motif;

// RG7 : interdit d'emprunter deux exemplaires du même document en même temps.
public class RegleDejaEmprunte implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt d) throws EmpruntImpossibleException {
        boolean dejaEnMain = d.empruntsEnCours().stream()
                .anyMatch(e -> e.getDocument().getCode().equals(d.document().getCode()));
        if (dejaEnMain) {
            throw new EmpruntImpossibleException(
                    Motif.DEJA_EMPRUNTE,
                    d.adherent().getNomComplet() + " a déjà « " + d.document().getTitre() + " »"
            );
        }
    }
}
