package biblio.presentation;

import biblio.catalogue.Catalogue;
import biblio.exception.EmpruntImpossibleException;
import biblio.models.Document;
import biblio.models.Emprunt;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.ToLongFunction;

// Gère uniquement l'affichage console (SRP) : aucune logique métier ni requête SQL ici.
public class AffichageConsole {

    private final PrintStream out;

    public AffichageConsole(PrintStream out) {
        this.out = out;
    }

    public void entete(LocalDate date) {
        out.println("=== BiblioCampus - date du jour : " + date + " ====================");
    }

    public void afficherCatalogue(Catalogue catalogue) {
        out.println("\n=== Catalogue trié par titre ====================================");
        for (Document d : catalogue.trier(Catalogue.PAR_TITRE)) {
            out.println(d);
        }

        out.println("\n=== Documents par type ==========================================");
        catalogue.parType().forEach((type, docs) -> {
            out.println(type + " (" + docs.size() + ")");
            docs.forEach(d -> out.println("  - " + d.getCode() + " " + d.getTitre()));
        });

        out.println("\n=== Auteurs =====================================================");
        out.println(String.join(", ", catalogue.auteurs()));
        out.printf("Taux de disponibilité : %.0f %%%n", catalogue.tauxDisponibilite() * 100);
    }

    public void debutDemandesEmprunt() {
        out.println("\n=== Demandes d'emprunt ==========================================");
    }

    public void empruntReussi(Emprunt e) {
        out.printf("[OK]     %s emprunte « %s » (n°%d, retour le %s)%n",
                e.getAdherent().getMatricule(),
                e.getDocument().getTitre(),
                e.getId(),
                e.getDateRetourPrevue());
    }

    public void empruntRefuse(EmpruntImpossibleException ex) {
        out.println("[REFUS]  " + ex.getMotif() + " : " + ex.getMessage());
    }

    public void erreur(String message) {
        out.println("[ERREUR] " + message);
    }

    // Reçoit la fonction de calcul de pénalité depuis le service pour ne pas coder le tarif en dur dans la vue
    public void afficherRetards(List<Emprunt> retards, LocalDate jour, ToLongFunction<Emprunt> calculPenalite) {
        out.println("\n=== Retards en cours ============================================");
        for (Emprunt e : retards) {
            long jours = e.joursDeRetard(jour);
            long penalite = calculPenalite.applyAsLong(e);
            out.printf("#%-3d %-15s %-25s %2d j de retard %6d FCFA%n",
                    e.getId(),
                    e.getAdherent().getNomComplet(),
                    e.getDocument().getTitre(),
                    jours,
                    penalite);
        }
    }

    public void debutRetours() {
        out.println("\n=== Retours =====================================================");
    }

    public void retourReussi(int id, long penalite) {
        out.printf("[OK]     Retour de l'emprunt n°%d - pénalité : %,d FCFA%n", id, penalite);
    }

    public void afficherStatistiques(List<Map.Entry<String, Long>> topDocs,
                                     Map<String, Long> parType,
                                     long nbRetards,
                                     double tauxRetourHeure) {
        out.println("\n=== Statistiques ================================================");
        topDocs.forEach(entry -> out.printf("%-28s %d emprunt(s)%n", entry.getKey(), entry.getValue()));
        out.println("Emprunts par type d'adhérent : " + parType);
        out.println("Adhérents en retard : " + nbRetards);
        out.printf("Retours à l'heure : %.0f %%%n", tauxRetourHeure);
    }
}
