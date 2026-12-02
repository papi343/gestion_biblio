package biblio.presentation;

import biblio.catalogue.Catalogue;
import biblio.dao.DocumentDao;
import biblio.exception.BiblioException;
import biblio.exception.EmpruntImpossibleException;
import biblio.models.Emprunt;
import biblio.service.EmpruntService;
import biblio.service.StatistiquesService;

// Enchaîne le scénario complet du TP : affichage du catalogue, tentatives d'emprunts,
// affichage des retards, retours avec pénalités puis statistiques finales.
public class Scenario {

    private final EmpruntService service;
    private final StatistiquesService stats;
    private final DocumentDao documentDao;
    private final AffichageConsole vue;

    public Scenario(EmpruntService service,
                    StatistiquesService stats,
                    DocumentDao documentDao,
                    AffichageConsole vue) {
        this.service = service;
        this.stats = stats;
        this.documentDao = documentDao;
        this.vue = vue;
    }

    public void executer() {
        vue.entete(service.aujourdHui());

        Catalogue catalogue = new Catalogue(documentDao.trouverTous());
        vue.afficherCatalogue(catalogue);

        // Différents cas de figure : succès, retard bloquant, quota atteint, doublon, revue, rupture, inconnu
        vue.debutDemandesEmprunt();
        tenterEmprunt("E004", "L003");
        tenterEmprunt("E002", "L006");
        tenterEmprunt("E001", "L003");
        tenterEmprunt("E001", "L006");
        tenterEmprunt("E003", "L001");
        tenterEmprunt("E004", "R001");
        tenterEmprunt("P002", "L005");
        tenterEmprunt("X999", "L001");

        vue.afficherRetards(service.empruntsEnRetard(), service.aujourdHui(), service::penaliteEstimee);

        // Retour de l'emprunt n°3 (en retard), tentative sur le n°5 (déjà clos), puis emprunt de L005 libéré
        vue.debutRetours();
        tenterRetour(3);
        tenterRetour(5);
        tenterEmprunt("P002", "L005");

        vue.afficherStatistiques(
                stats.topDocumentsEmpruntes(3),
                stats.empruntsParTypeAdherent(),
                stats.nombreAdherentsEnRetard(service.aujourdHui()),
                stats.tauxRetourALHeure()
        );
    }

    private void tenterEmprunt(String matricule, String code) {
        try {
            Emprunt e = service.emprunter(matricule, code);
            vue.empruntReussi(e);
        } catch (EmpruntImpossibleException ex) {
            vue.empruntRefuse(ex);
        } catch (BiblioException ex) {
            vue.erreur(ex.getMessage());
        }
    }

    private void tenterRetour(int id) {
        try {
            long penalite = service.retourner(id);
            vue.retourReussi(id, penalite);
        } catch (BiblioException ex) {
            vue.erreur(ex.getMessage());
        }
    }
}
