package biblio;

import biblio.dao.memoire.AdherentDaoMemoire;
import biblio.dao.memoire.DocumentDaoMemoire;
import biblio.dao.memoire.EmpruntDaoMemoire;
import biblio.dao.memoire.JeuDeDonnees;
import biblio.exception.EmpruntImpossibleException;
import biblio.exception.EmpruntImpossibleException.Motif;
import biblio.exception.RessourceIntrouvableException;
import biblio.models.Emprunt;
import biblio.service.EmpruntService;
import biblio.service.penalite.PenaliteJournaliere;
import biblio.service.penalite.PenalitePlafonnee;
import biblio.service.regle.Regles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

// Tests unitaires JUnit 5 exécutés entièrement en mémoire avec une horloge figée au 27/11/2026.
class EmpruntServiceTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 11, 27);

    private DocumentDaoMemoire documents;
    private AdherentDaoMemoire adherents;
    private EmpruntDaoMemoire emprunts;
    private EmpruntService service;

    @BeforeEach
    void preparer() {
        // On repart sur des DAO neufs avant chaque test pour garantir une isolation totale
        documents = new DocumentDaoMemoire();
        adherents = new AdherentDaoMemoire();
        emprunts = new EmpruntDaoMemoire(documents);
        JeuDeDonnees.remplir(documents, adherents, emprunts);

        ZoneId zone = ZoneId.of("Africa/Dakar");
        Clock horloge = Clock.fixed(AUJOURDHUI.atStartOfDay(zone).toInstant(), zone);
        service = new EmpruntService(
                adherents, documents, emprunts,
                Regles.avecAccesMemoires(),
                new PenalitePlafonnee(new PenaliteJournaliere(100), 5_000),
                horloge
        );
    }

    @Test
    void unRetardEmpecheDEmprunter() {
        EmpruntImpossibleException ex = assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter("E002", "L006"));
        assertEquals(Motif.RETARD_NON_REGLE, ex.getMotif());
    }

    @Test
    void empruntNominalDiminueLeStock() throws Exception {
        int stockAvant = documents.trouverParId("L003").orElseThrow().getExemplairesDisponibles();
        Emprunt e = service.emprunter("E004", "L003");
        assertNotNull(e);
        assertEquals(stockAvant - 1, documents.trouverParId("L003").orElseThrow().getExemplairesDisponibles());
    }

    @Test
    void refusDocumentNonEmpruntable() {
        EmpruntImpossibleException ex = assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter("E004", "R001"));
        assertEquals(Motif.NON_EMPRUNTABLE, ex.getMotif());
    }

    @Test
    void refusDocumentIndisponible() {
        EmpruntImpossibleException ex = assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter("P002", "L005"));
        assertEquals(Motif.INDISPONIBLE, ex.getMotif());
    }

    @Test
    void refusDejaEmprunte() {
        // E003 a déjà l'emprunt n°8 sur L001 en cours
        EmpruntImpossibleException ex = assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter("E003", "L001"));
        assertEquals(Motif.DEJA_EMPRUNTE, ex.getMotif());
    }

    @Test
    void refusQuotaAtteint() throws Exception {
        // E001 a 2 emprunts au départ (quota étudiant = 3) : le 3e passe, le 4e doit être refusé
        service.emprunter("E001", "L003");
        EmpruntImpossibleException ex = assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter("E001", "L006"));
        assertEquals(Motif.QUOTA_ATTEINT, ex.getMotif());
    }

    @Test
    void refusAccesMemoirePourLicence() {
        // E004 est en L2 : l'accès au mémoire M001 lui est refusé par RegleAccesMemoires
        EmpruntImpossibleException ex = assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter("E004", "M001"));
        assertEquals(Motif.ACCES_REFUSE, ex.getMotif());
    }

    @Test
    void accesMemoireAutorisePourMaster() throws Exception {
        // E003 est en M1 : peut emprunter le mémoire M001
        Emprunt e = service.emprunter("E003", "M001");
        assertNotNull(e);
        assertEquals(AUJOURDHUI.plusDays(7), e.getDateRetourPrevue());
    }

    @Test
    void refusRessourceIntrouvable() {
        assertThrows(RessourceIntrouvableException.class,
                () -> service.emprunter("INCONNU", "L001"));
    }

    @Test
    void retourAvecPenalite() throws Exception {
        // Emprunt n°3 prévu pour le 22/10/2026, rendu le 27/11/2026 -> 36 jours x 100 = 3600 FCFA
        long penalite = service.retourner(3);
        assertEquals(3600, penalite);
    }

    @Test
    void triDesRetardsDuPlusGrandAuPlusPetit() {
        var retards = service.empruntsEnRetard();
        assertEquals(2, retards.size());
        assertTrue(retards.get(0).joursDeRetard(AUJOURDHUI) >= retards.get(1).joursDeRetard(AUJOURDHUI));
    }
}
