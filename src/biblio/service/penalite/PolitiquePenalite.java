package biblio.service.penalite;

import biblio.models.Emprunt;

import java.time.LocalDate;

// Stratégie de calcul des pénalités de retard (en FCFA).
@FunctionalInterface
public interface PolitiquePenalite {

    long calculer(Emprunt emprunt, LocalDate date);

    // Pratique pour les périodes de grâce ou les tests sans pénalité
    static PolitiquePenalite aucune() {
        return (emprunt, date) -> 0L;
    }
}
