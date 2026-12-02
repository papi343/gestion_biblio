package biblio.dao;

import java.util.List;
import java.util.Optional;

// Contrat CRUD générique partagé par les DAO simples (Adherent, Document).
public interface Dao<T, ID> {
    void ajouter(T entite);
    Optional<T> trouverParId(ID id);
    List<T> trouverTous();
    boolean modifier(T entite);
    boolean supprimer(ID id);
}
