package biblio.dao;

import biblio.models.Emprunt;

import java.util.List;
import java.util.Optional;

// Contrat spécifique aux emprunts : on n'hérite pas de Dao<T, ID> car un emprunt ne se supprime pas
// et ne se modifie pas librement, il s'enregistre puis se clôt (principe ISP).
public interface EmpruntDao {
    void enregistrerEmprunt(Emprunt emprunt);
    void enregistrerRetour(Emprunt emprunt);
    Optional<Emprunt> trouverParId(int id);
    List<Emprunt> trouverEnCoursParAdherent(String matricule);
    List<Emprunt> trouverEnCours();
    List<Emprunt> trouverTous();
}
