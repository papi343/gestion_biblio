package biblio.service.penalite;

import biblio.exception.DonneeInvalideException;
import biblio.models.Emprunt;

import java.time.LocalDate;
import java.util.Objects;

// Patron Décorateur (OCP) : enveloppe n'importe quelle PolitiquePenalite pour limiter le montant à un plafond.
public class PenalitePlafonnee implements PolitiquePenalite {

    private final PolitiquePenalite base;
    private final long plafond;

    public PenalitePlafonnee(PolitiquePenalite base, long plafond) {
        this.base = Objects.requireNonNull(base, "La politique de base est obligatoire");
        if (plafond < 0) {
            throw new DonneeInvalideException("Le plafond ne peut pas être négatif : " + plafond);
        }
        this.plafond = plafond;
    }

    @Override
    public long calculer(Emprunt emprunt, LocalDate date) {
        long montant = base.calculer(emprunt, date);
        return Math.min(montant, plafond);
    }
}
