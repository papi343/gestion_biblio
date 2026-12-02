package biblio.service.regle;

import biblio.exception.EmpruntImpossibleException;

// Contrat d'une règle de validation d'emprunt (principe OCP : on ajoute une règle sans modifier EmpruntService).
@FunctionalInterface
public interface RegleEmprunt {
    void verifier(DemandeEmprunt demande) throws EmpruntImpossibleException;
}
