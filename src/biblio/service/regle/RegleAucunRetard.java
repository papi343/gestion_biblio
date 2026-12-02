package biblio.service.regle;

import biblio.exception.EmpruntImpossibleException;
import biblio.exception.EmpruntImpossibleException.Motif;

// RG6 : un adhérent qui a au moins un emprunt en retard ne peut plus rien emprunter tant qu'il ne régularise pas.
public class RegleAucunRetard implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt d) throws EmpruntImpossibleException {
        boolean aDuRetard = d.empruntsEnCours().stream()
                .anyMatch(e -> e.estEnRetard(d.date()));
        if (aDuRetard) {
            throw new EmpruntImpossibleException(
                    Motif.RETARD_NON_REGLE,
                    d.adherent().getNomComplet() + " doit d'abord rendre ses documents en retard"
            );
        }
    }
}
