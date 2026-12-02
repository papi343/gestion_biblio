package biblio.service.regle;

import biblio.exception.EmpruntImpossibleException;
import biblio.exception.EmpruntImpossibleException.Motif;

// RG4 : vérifie que l'adhérent n'a pas atteint son quota (3 pour un étudiant, 5 pour un enseignant).
public class RegleQuota implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt d) throws EmpruntImpossibleException {
        int quota = d.adherent().getQuota();
        if (d.empruntsEnCours().size() >= quota) {
            throw new EmpruntImpossibleException(
                    Motif.QUOTA_ATTEINT,
                    d.adherent().getNomComplet() + " a atteint son quota de " + quota + " emprunts"
            );
        }
    }
}
