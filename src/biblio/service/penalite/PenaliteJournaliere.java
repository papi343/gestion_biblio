package biblio.service.penalite;

import biblio.exception.DonneeInvalideException;
import biblio.models.Emprunt;

import java.time.LocalDate;

// Applique un montant fixe par jour de retard (ex : 100 FCFA / jour).
public class PenaliteJournaliere implements PolitiquePenalite {

    private final long tarifParJour;

    public PenaliteJournaliere(long tarifParJour) {
        if (tarifParJour < 0) {
            throw new DonneeInvalideException("Le tarif journalier ne peut pas être négatif : " + tarifParJour);
        }
        this.tarifParJour = tarifParJour;
    }

    @Override
    public long calculer(Emprunt emprunt, LocalDate date) {
        long jours = emprunt.joursDeRetard(date);
        return jours * tarifParJour;
    }
}
