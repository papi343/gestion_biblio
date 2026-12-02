package biblio.catalogue;

import biblio.exception.DonneeInvalideException;
import biblio.models.AvecAuteur;
import biblio.models.Document;
import biblio.models.Empruntable;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

// Gère une collection de documents en mémoire avec des opérations de tri, filtrage et statistiques.
public class Catalogue {

    // Tri alphabétique sur le titre (sans tenir compte de la casse), puis par code en cas d'égalité
    public static final Comparator<Document> PAR_TITRE =
            Comparator.comparing(Document::getTitre, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Document::getCode);

    // Du plus récent au plus ancien, puis par titre si même année
    public static final Comparator<Document> PAR_ANNEE_DECROISSANTE =
            Comparator.comparingInt(Document::getAnnee).reversed()
                    .thenComparing(Document::getTitre, String.CASE_INSENSITIVE_ORDER);

    // LinkedHashMap conserve l'ordre d'insertion tout en offrant un accès direct par code
    private final Map<String, Document> documents = new LinkedHashMap<>();

    public Catalogue() {
    }

    public Catalogue(Collection<? extends Document> initiaux) {
        initiaux.forEach(this::ajouter);
    }

    public final void ajouter(Document d) {
        if (documents.putIfAbsent(d.getCode(), d) != null) {
            throw new DonneeInvalideException("Document déjà présent dans le catalogue : " + d.getCode());
        }
    }

    public boolean retirer(String code) {
        return documents.remove(code) != null;
    }

    public Optional<Document> trouver(String code) {
        return Optional.ofNullable(documents.get(code));
    }

    public int taille() {
        return documents.size();
    }

    // Copie défensive immuable : l'appelant ne peut pas modifier la map interne directement
    public List<Document> tous() {
        return List.copyOf(documents.values());
    }

    public List<Document> trier(Comparator<? super Document> ordre) {
        return documents.values().stream()
                .sorted(ordre)
                .toList();
    }

    public List<Document> rechercher(String motCle) {
        if (motCle == null) {
            return List.of();
        }
        String terme = motCle.toLowerCase();
        return documents.values().stream()
                .filter(d -> d.getTitre().toLowerCase().contains(terme))
                .toList();
    }

    public List<Document> empruntablesDisponibles() {
        return documents.values().stream()
                .filter(d -> d instanceof Empruntable && d.estDisponible())
                .toList();
    }

    // TreeMap trie automatiquement les types (LIVRE, MEMOIRE, REVUE) par ordre alphabétique
    public Map<String, List<Document>> parType() {
        return documents.values().stream()
                .collect(Collectors.groupingBy(Document::getType, TreeMap::new, Collectors.toList()));
    }

    public Map<String, Long> nombreParType() {
        return documents.values().stream()
                .collect(Collectors.groupingBy(Document::getType, Collectors.counting()));
    }

    // Récupère la liste triée et sans doublons des auteurs (uniquement les documents AvecAuteur)
    public SortedSet<String> auteurs() {
        return documents.values().stream()
                .filter(d -> d instanceof AvecAuteur)
                .map(d -> ((AvecAuteur) d).getAuteur())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    public double tauxDisponibilite() {
        int total = documents.values().stream()
                .mapToInt(Document::getNbExemplaires)
                .sum();
        if (total == 0) {
            return 0.0;
        }
        int disponibles = documents.values().stream()
                .mapToInt(Document::getExemplairesDisponibles)
                .sum();
        return (double) disponibles / total;
    }
}
