package biblio.dao.memoire;

import biblio.dao.AdherentDao;
import biblio.models.Adherent;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

// Implémentation en mémoire (RAM) de AdherentDao, pratique pour les tests unitaires et le mode --memoire.
public class AdherentDaoMemoire implements AdherentDao {

    private final TreeMap<String, Adherent> adherents = new TreeMap<>();

    @Override
    public void ajouter(Adherent entite) {
        adherents.put(entite.getMatricule(), entite);
    }

    @Override
    public Optional<Adherent> trouverParId(String matricule) {
        return Optional.ofNullable(adherents.get(matricule));
    }

    // Même tri que la requête SQL (ORDER BY nom, prenom) pour garder un comportement identique
    @Override
    public List<Adherent> trouverTous() {
        return adherents.values().stream()
                .sorted(Comparator.comparing(Adherent::getNom).thenComparing(Adherent::getPrenom))
                .toList();
    }

    @Override
    public boolean modifier(Adherent entite) {
        if (adherents.containsKey(entite.getMatricule())) {
            adherents.put(entite.getMatricule(), entite);
            return true;
        }
        return false;
    }

    @Override
    public boolean supprimer(String matricule) {
        return adherents.remove(matricule) != null;
    }
}
