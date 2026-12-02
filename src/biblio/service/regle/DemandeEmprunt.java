package biblio.service.regle;

import biblio.models.Adherent;
import biblio.models.Document;
import biblio.models.Emprunt;

import java.time.LocalDate;
import java.util.List;

// Regroupe en un seul objet immuable tout le contexte dont une règle a besoin pour décider.
public record DemandeEmprunt(
        Adherent adherent,
        Document document,
        List<Emprunt> empruntsEnCours,
        LocalDate date
) {
}
