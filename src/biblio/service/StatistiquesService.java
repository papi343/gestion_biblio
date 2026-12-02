package biblio.service;

import biblio.dao.EmpruntDao;
import biblio.models.Emprunt;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

// Calcule les indicateurs statistiques de la bibliothèque à partir de l'historique des emprunts.
public class StatistiquesService {

    private final EmpruntDao empruntDao;

    public StatistiquesService(EmpruntDao empruntDao) {
        this.empruntDao = Objects.requireNonNull(empruntDao, "empruntDao obligatoire");
    }

    // Classement des N documents les plus empruntés (tri décroissant par nombre, puis alphabétique sur le titre)
    public List<Map.Entry<String, Long>> topDocumentsEmpruntes(int n) {
        Map<String, Long> comptes = empruntDao.trouverTous().stream()
                .collect(Collectors.groupingBy(e -> e.getDocument().getTitre(), Collectors.counting()));

        return comptes.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .toList();
    }

    public Map<String, Long> empruntsParTypeAdherent() {
        return empruntDao.trouverTous().stream()
                .collect(Collectors.groupingBy(e -> e.getAdherent().getType(), Collectors.counting()));
    }

    // Compte les adhérents distincts ayant au moins un emprunt en retard (un adhérent avec 2 retards compte pour 1)
    public long nombreAdherentsEnRetard(LocalDate date) {
        return empruntDao.trouverEnCours().stream()
                .filter(e -> e.estEnRetard(date))
                .map(e -> e.getAdherent().getMatricule())
                .distinct()
                .count();
    }

    // Pourcentage d'emprunts clôturés rendus avant ou à la date prévue
    public double tauxRetourALHeure() {
        List<Emprunt> clos = empruntDao.trouverTous().stream()
                .filter(e -> !e.estEnCours())
                .toList();
        if (clos.isEmpty()) {
            return 100.0;
        }

        long aLHeure = clos.stream()
                .filter(e -> !e.getDateRetourEffective().isAfter(e.getDateRetourPrevue()))
                .count();

        return (double) aLHeure / clos.size() * 100.0;
    }
}
