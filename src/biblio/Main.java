package biblio;

import biblio.dao.AdherentDao;
import biblio.dao.DocumentDao;
import biblio.dao.EmpruntDao;
import biblio.dao.jdbc.AdherentDaoJdbc;
import biblio.dao.jdbc.ConnexionMySql;
import biblio.dao.jdbc.DocumentDaoJdbc;
import biblio.dao.jdbc.EmpruntDaoJdbc;
import biblio.dao.jdbc.FournisseurConnexion;
import biblio.dao.memoire.AdherentDaoMemoire;
import biblio.dao.memoire.DocumentDaoMemoire;
import biblio.dao.memoire.EmpruntDaoMemoire;
import biblio.dao.memoire.JeuDeDonnees;
import biblio.exception.DaoException;
import biblio.presentation.AffichageConsole;
import biblio.presentation.Scenario;
import biblio.service.EmpruntService;
import biblio.service.StatistiquesService;
import biblio.service.penalite.PenaliteJournaliere;
import biblio.service.penalite.PenalitePlafonnee;
import biblio.service.penalite.PolitiquePenalite;
import biblio.service.regle.RegleEmprunt;
import biblio.service.regle.Regles;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

// Point d'entrée et racine de composition (Composition Root) :
// c'est le seul endroit où l'on instancie les implémentations concrètes pour les brancher entre elles.
// Arguments reconnus :
//   --memoire          : utilise les DAO en RAM au lieu de MySQL
//   --date=AAAA-MM-JJ  : fige la date du jour (utile pour reproduire le scénario du TP)
public class Main {

    public static void main(String[] args) {
        boolean modeMemoire = false;
        LocalDate dateFixe = null;

        for (String arg : args) {
            if ("--memoire".equalsIgnoreCase(arg)) {
                modeMemoire = true;
            } else if (arg.startsWith("--date=")) {
                dateFixe = LocalDate.parse(arg.substring("--date=".length()));
            }
        }

        ZoneId zone = ZoneId.of("Africa/Dakar");
        Clock horloge = (dateFixe != null)
                ? Clock.fixed(dateFixe.atStartOfDay(zone).toInstant(), zone)
                : Clock.system(zone);

        try {
            AdherentDao adherentDao;
            DocumentDao documentDao;
            EmpruntDao empruntDao;

            if (modeMemoire) {
                DocumentDaoMemoire dMem = new DocumentDaoMemoire();
                AdherentDaoMemoire aMem = new AdherentDaoMemoire();
                EmpruntDaoMemoire eMem = new EmpruntDaoMemoire(dMem);
                JeuDeDonnees.remplir(dMem, aMem, eMem);
                adherentDao = aMem;
                documentDao = dMem;
                empruntDao = eMem;
            } else {
                FournisseurConnexion fc = ConnexionMySql.depuisFichier("db.properties");
                adherentDao = new AdherentDaoJdbc(fc);
                documentDao = new DocumentDaoJdbc(fc);
                empruntDao = new EmpruntDaoJdbc(fc);
            }

            // Politique : 100 FCFA / jour de retard, plafonnée à 5 000 FCFA
            PolitiquePenalite penalite = new PenalitePlafonnee(new PenaliteJournaliere(100), 5_000);
            List<RegleEmprunt> regles = Regles.standard();

            EmpruntService service = new EmpruntService(adherentDao, documentDao, empruntDao, regles, penalite, horloge);
            StatistiquesService stats = new StatistiquesService(empruntDao);
            AffichageConsole vue = new AffichageConsole(System.out);

            new Scenario(service, stats, documentDao, vue).executer();

        } catch (DaoException e) {
            System.err.println("Erreur technique DAO : " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Cause : " + e.getCause().getMessage());
            }
        }
    }
}
