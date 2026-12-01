package biblio.models;

import java.time.LocalDate;
import java.util.Objects;

public interface Empruntable {
    int dureeMaxJours();

    default LocalDate dateRetourPrevue(LocalDate dateEmprunt) {
        Objects.requireNonNull(dateEmprunt, "La date d'emprunt est obligatoire");
        return dateEmprunt.plusDays(dureeMaxJours());
    }
}
