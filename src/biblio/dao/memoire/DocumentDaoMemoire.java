package biblio.dao.memoire;

import biblio.dao.DocumentDao;
import biblio.models.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

// Implémentation en mémoire (RAM) de DocumentDao.
public class DocumentDaoMemoire implements DocumentDao {

    // TreeMap maintient les documents triés par code (L001, L002, M001, R001...)
    private final TreeMap<String, Document> documents = new TreeMap<>();

    @Override
    public void ajouter(Document entite) {
        documents.put(entite.getCode(), entite);
    }

    @Override
    public Optional<Document> trouverParId(String code) {
        return Optional.ofNullable(documents.get(code));
    }

    @Override
    public List<Document> trouverTous() {
        return new ArrayList<>(documents.values());
    }

    @Override
    public List<Document> rechercherParTitre(String motCle) {
        if (motCle == null) {
            return List.of();
        }
        String terme = motCle.toLowerCase();
        return documents.values().stream()
                .filter(d -> d.getTitre().toLowerCase().contains(terme))
                .toList();
    }

    @Override
    public boolean modifier(Document entite) {
        if (documents.containsKey(entite.getCode())) {
            documents.put(entite.getCode(), entite);
            return true;
        }
        return false;
    }

    @Override
    public boolean supprimer(String code) {
        return documents.remove(code) != null;
    }
}
