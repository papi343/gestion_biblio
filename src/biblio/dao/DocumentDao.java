package biblio.dao;

import biblio.models.Document;

import java.util.List;

// DAO dédié aux documents, avec une recherche supplémentaire par mot-clé sur le titre.
public interface DocumentDao extends Dao<Document, String> {
    List<Document> rechercherParTitre(String motCle);
}
