package biblio.dao.memoire;

import biblio.models.Emprunt;
import biblio.models.Enseignant;
import biblio.models.Etudiant;
import biblio.models.Livre;
import biblio.models.Memoire;
import biblio.models.Revue;

import java.time.LocalDate;

// Remplit les DAO mémoire exactement avec les mêmes données que le script sql/biblio_campus.sql.
// Ça permet de lancer Main avec --memoire et d'obtenir la même sortie qu'avec MySQL.
public final class JeuDeDonnees {

    private JeuDeDonnees() {
    }

    public static void remplir(DocumentDaoMemoire docs, AdherentDaoMemoire adhs, EmpruntDaoMemoire emps) {
        // --- Adhérents ---
        adhs.ajouter(new Etudiant("E001", "Diop", "Awa", "awa.diop@etu.campus.sn", "L3"));
        adhs.ajouter(new Etudiant("E002", "Ndiaye", "Moussa", "moussa.ndiaye@etu.campus.sn", "L3"));
        adhs.ajouter(new Etudiant("E003", "Fall", "Fatou", "fatou.fall@etu.campus.sn", "M1"));
        adhs.ajouter(new Etudiant("E004", "Sow", "Ibrahima", "ibrahima.sow@etu.campus.sn", "L2"));
        adhs.ajouter(new Enseignant("P001", "Sarr", "Mamadou", "mamadou.sarr@campus.sn", "Génie Logiciel"));
        adhs.ajouter(new Enseignant("P002", "Ba", "Aïssatou", "aissatou.ba@campus.sn", "Réseaux et Télécoms"));

        // --- Documents (avec leurs stocks disponibles déjà ajustés selon les emprunts en cours) ---
        Livre l001 = new Livre("L001", "Clean Code", 2008, "Robert C. Martin", "9780132350884", 3);
        l001.setExemplairesDisponibles(1);
        docs.ajouter(l001);

        Livre l002 = new Livre("L002", "Effective Java", 2018, "Joshua Bloch", "9780134685991", 2);
        l002.setExemplairesDisponibles(1);
        docs.ajouter(l002);

        Livre l003 = new Livre("L003", "Head First Design Patterns", 2020, "Eric Freeman", "9781492078005", 2);
        l003.setExemplairesDisponibles(2);
        docs.ajouter(l003);

        Livre l004 = new Livre("L004", "Design Patterns", 1994, "Erich Gamma", "9780201633610", 1);
        l004.setExemplairesDisponibles(0);
        docs.ajouter(l004);

        Livre l005 = new Livre("L005", "Refactoring", 2018, "Martin Fowler", "9780134757599", 1);
        l005.setExemplairesDisponibles(0);
        docs.ajouter(l005);

        Livre l006 = new Livre("L006", "Introduction to Algorithms", 2022, "Thomas H. Cormen", "9780262046305", 2);
        l006.setExemplairesDisponibles(2);
        docs.ajouter(l006);

        Memoire m001 = new Memoire("M001", "Application de gestion des inscriptions en ligne", 2025, "Moustapha Gueye", "Génie Logiciel");
        docs.ajouter(m001);

        Memoire m002 = new Memoire("M002", "Supervision d'un réseau de campus avec SNMP", 2024, "Khady Mbaye", "Réseaux et Télécoms");
        docs.ajouter(m002);

        Revue r001 = new Revue("R001", "Communications of the ACM", 2025, 11, 1);
        docs.ajouter(r001);

        Revue r002 = new Revue("R002", "IEEE Software", 2025, 6, 2);
        docs.ajouter(r002);

        // --- Emprunts (en cours = dateRetourEffective à null, clos = date renseignée) ---
        emps.ajouterSansModifierStock(new Emprunt(1, adhs.trouverParId("E001").orElseThrow(), l001, LocalDate.of(2026, 11, 10), LocalDate.of(2026, 12, 1), null));
        emps.ajouterSansModifierStock(new Emprunt(2, adhs.trouverParId("E001").orElseThrow(), l002, LocalDate.of(2026, 11, 15), LocalDate.of(2026, 12, 6), null));
        emps.ajouterSansModifierStock(new Emprunt(3, adhs.trouverParId("E002").orElseThrow(), l005, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 22), null));
        emps.ajouterSansModifierStock(new Emprunt(4, adhs.trouverParId("P001").orElseThrow(), l004, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 22), null));
        emps.ajouterSansModifierStock(new Emprunt(5, adhs.trouverParId("E003").orElseThrow(), m001, LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 11)));
        emps.ajouterSansModifierStock(new Emprunt(6, adhs.trouverParId("E004").orElseThrow(), l001, LocalDate.of(2026, 9, 15), LocalDate.of(2026, 10, 6), LocalDate.of(2026, 10, 10)));
        emps.ajouterSansModifierStock(new Emprunt(7, adhs.trouverParId("E002").orElseThrow(), l003, LocalDate.of(2026, 9, 20), LocalDate.of(2026, 10, 11), LocalDate.of(2026, 10, 5)));
        emps.ajouterSansModifierStock(new Emprunt(8, adhs.trouverParId("E003").orElseThrow(), l001, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 11), null));
        emps.reinitialiserCompteur(9);
    }
}
