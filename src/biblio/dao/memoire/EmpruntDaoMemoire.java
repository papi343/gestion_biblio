package biblio.dao.memoire;

import biblio.dao.DocumentDao;
import biblio.dao.EmpruntDao;
import biblio.exception.DaoException;
import biblio.models.Emprunt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Implémentation en mémoire de EmpruntDao qui simule l'auto-incrément MySQL et la mise à jour du stock.
public class EmpruntDaoMemoire implements EmpruntDao {

    private final List<Emprunt> emprunts = new ArrayList<>();
    private final DocumentDao documentDao;
    private int prochainId = 1;

    public EmpruntDaoMemoire(DocumentDao documentDao) {
        this.documentDao = documentDao;
    }

    public void reinitialiserCompteur(int depart) {
        this.prochainId = depart;
    }

    // synchronized garantit qu'un même exemplaire ne soit pas sorti deux fois en parallèle
    @Override
    public synchronized void enregistrerEmprunt(Emprunt emprunt) {
        if (documentDao != null && documentDao.trouverParId(emprunt.getDocument().getCode()).isEmpty()) {
            throw new DaoException("Document inconnu dans le DAO : " + emprunt.getDocument().getCode());
        }
        if (!emprunt.getDocument().estDisponible()) {
            throw new DaoException("Stock épuisé pour le document " + emprunt.getDocument().getCode());
        }
        emprunt.setId(prochainId++);
        emprunt.getDocument().sortirExemplaire();
        emprunts.add(emprunt);
    }

    @Override
    public synchronized void enregistrerRetour(Emprunt emprunt) {
        emprunt.getDocument().rentrerExemplaire();
    }

    @Override
    public Optional<Emprunt> trouverParId(int id) {
        return emprunts.stream()
                .filter(e -> e.getId() != null && e.getId() == id)
                .findFirst();
    }

    @Override
    public List<Emprunt> trouverEnCoursParAdherent(String matricule) {
        return emprunts.stream()
                .filter(e -> e.getAdherent().getMatricule().equals(matricule) && e.estEnCours())
                .toList();
    }

    @Override
    public List<Emprunt> trouverEnCours() {
        return emprunts.stream()
                .filter(Emprunt::estEnCours)
                .toList();
    }

    @Override
    public List<Emprunt> trouverTous() {
        return List.copyOf(emprunts);
    }

    // Utilisé par JeuDeDonnees pour charger l'historique initial sans décrémenter deux fois le stock
    public void ajouterSansModifierStock(Emprunt e) {
        emprunts.add(e);
        if (e.getId() != null && e.getId() >= prochainId) {
            prochainId = e.getId() + 1;
        }
    }
}
