package biblio.service;

import biblio.dao.AdherentDao;
import biblio.dao.DocumentDao;
import biblio.dao.EmpruntDao;
import biblio.exception.BiblioException;
import biblio.exception.EmpruntImpossibleException;
import biblio.exception.EmpruntImpossibleException.Motif;
import biblio.exception.RessourceIntrouvableException;
import biblio.models.Adherent;
import biblio.models.Document;
import biblio.models.Emprunt;
import biblio.models.Empruntable;
import biblio.service.penalite.PolitiquePenalite;
import biblio.service.regle.DemandeEmprunt;
import biblio.service.regle.RegleEmprunt;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

// Orchestre les cas d'utilisation métier autour des emprunts et des retours.
// Ne dépend que d'interfaces (DIP) et d'une horloge Clock injectable pour garder des tests reproductibles.
public class EmpruntService {

    private final AdherentDao adherentDao;
    private final DocumentDao documentDao;
    private final EmpruntDao empruntDao;
    private final List<RegleEmprunt> regles;
    private final PolitiquePenalite penalite;
    private final Clock horloge;

    public EmpruntService(AdherentDao adherentDao,
                          DocumentDao documentDao,
                          EmpruntDao empruntDao,
                          List<RegleEmprunt> regles,
                          PolitiquePenalite penalite,
                          Clock horloge) {
        this.adherentDao = Objects.requireNonNull(adherentDao, "adherentDao obligatoire");
        this.documentDao = Objects.requireNonNull(documentDao, "documentDao obligatoire");
        this.empruntDao = Objects.requireNonNull(empruntDao, "empruntDao obligatoire");
        this.regles = List.copyOf(Objects.requireNonNull(regles, "regles obligatoire"));
        this.penalite = Objects.requireNonNull(penalite, "penalite obligatoire");
        this.horloge = Objects.requireNonNull(horloge, "horloge obligatoire");
    }

    public LocalDate aujourdHui() {
        return LocalDate.now(horloge);
    }

    public Emprunt emprunter(String matricule, String codeDocument)
            throws RessourceIntrouvableException, EmpruntImpossibleException {

        Adherent adherent = adherentDao.trouverParId(matricule)
                .orElseThrow(() -> new RessourceIntrouvableException("Adhérent", matricule));

        Document document = documentDao.trouverParId(codeDocument)
                .orElseThrow(() -> new RessourceIntrouvableException("Document", codeDocument));

        // Seuls les documents implémentant Empruntable (Livre, Memoire) peuvent quitter la bibliothèque
        if (!(document instanceof Empruntable empruntable)) {
            throw new EmpruntImpossibleException(
                    Motif.NON_EMPRUNTABLE,
                    "« " + document.getTitre() + " » se consulte uniquement sur place"
            );
        }

        LocalDate dateJour = aujourdHui();
        List<Emprunt> enCours = empruntDao.trouverEnCoursParAdherent(matricule);
        DemandeEmprunt demande = new DemandeEmprunt(adherent, document, enCours, dateJour);

        // On exécute chaque règle injectée dans l'ordre défini par la configuration
        for (RegleEmprunt regle : regles) {
            regle.verifier(demande);
        }

        LocalDate dateRetourPrevue = empruntable.dateRetourPrevue(dateJour);
        Emprunt nouvelEmprunt = new Emprunt(adherent, document, dateJour, dateRetourPrevue);

        empruntDao.enregistrerEmprunt(nouvelEmprunt);
        return nouvelEmprunt;
    }

    // Enregistre le retour d'un emprunt en cours et renvoie la pénalité éventuelle à régler
    public long retourner(int idEmprunt) throws BiblioException {
        Emprunt emprunt = empruntDao.trouverParId(idEmprunt)
                .orElseThrow(() -> new RessourceIntrouvableException("Emprunt", idEmprunt));

        if (!emprunt.estEnCours()) {
            throw new BiblioException(
                    "L'emprunt n°" + idEmprunt + " a déjà été clos le " + emprunt.getDateRetourEffective()
            );
        }

        LocalDate dateJour = aujourdHui();
        emprunt.marquerRetour(dateJour);
        empruntDao.enregistrerRetour(emprunt);

        return penalite.calculer(emprunt, dateJour);
    }

    // Renvoie tous les emprunts en retard triés du plus ancien retard au plus récent
    public List<Emprunt> empruntsEnRetard() {
        LocalDate dateJour = aujourdHui();
        return empruntDao.trouverEnCours().stream()
                .filter(e -> e.estEnRetard(dateJour))
                .sorted(Comparator.comparingLong((Emprunt e) -> e.joursDeRetard(dateJour)).reversed())
                .toList();
    }

    public long penaliteEstimee(Emprunt emprunt) {
        return penalite.calculer(emprunt, aujourdHui());
    }
}
