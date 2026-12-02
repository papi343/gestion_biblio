package biblio.service.regle;

import biblio.exception.EmpruntImpossibleException;
import biblio.exception.EmpruntImpossibleException.Motif;
import biblio.models.Enseignant;
import biblio.models.Etudiant;
import biblio.models.Memoire;

// Règle optionnelle (exercice 5.3) : réserve l'emprunt des mémoires aux enseignants et étudiants de Master.
public class RegleAccesMemoires implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt d) throws EmpruntImpossibleException {
        if (d.document() instanceof Memoire) {
            boolean autorise = (d.adherent() instanceof Enseignant)
                    || (d.adherent() instanceof Etudiant etu && etu.estEnMaster());
            if (!autorise) {
                throw new EmpruntImpossibleException(
                        Motif.ACCES_REFUSE,
                        "Les mémoires sont réservés aux enseignants et aux étudiants de master"
                );
            }
        }
    }
}
