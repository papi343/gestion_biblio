package biblio.models;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import biblio.exception.DonneeInvalideException;

public class Emprunt {
    private Integer id;
    private final Adherent adherent;
    private final Document document;
    private final LocalDate dateEmprunt;
    private final LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;

    public Emprunt(Adherent adherent, Document document, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        this.adherent = Objects.requireNonNull(adherent, "L'adhérent est obligatoire");
        this.document = Objects.requireNonNull(document, "Le document est obligatoire");
        this.dateEmprunt = Objects.requireNonNull(dateEmprunt, "La date d'emprunt est obligatoire");
        this.dateRetourPrevue = Objects.requireNonNull(dateRetourPrevue, "La date de retour prévue est obligatoire");

        if (dateRetourPrevue.isBefore(dateEmprunt)) {
            throw new DonneeInvalideException("La date de retour prévue ne peut précéder la date d'emprunt.");
        }
    }

    public Emprunt(Integer id, Adherent adherent, Document document, LocalDate dateEmprunt,
                   LocalDate dateRetourPrevue, LocalDate dateRetourEffective) {
        this(adherent, document, dateEmprunt, dateRetourPrevue);
        this.id = id;
        this.dateRetourEffective = dateRetourEffective;
    }

    public boolean estEnCours() {
        return dateRetourEffective == null;
    }

    public boolean estEnRetard(LocalDate jour) {
        return estEnCours() && jour.isAfter(dateRetourPrevue);
    }

    public long joursDeRetard(LocalDate jour) {
        LocalDate reference = estEnCours() ? jour : dateRetourEffective;
        if (reference != null && reference.isAfter(dateRetourPrevue)) {
            return ChronoUnit.DAYS.between(dateRetourPrevue, reference);
        }
        return 0;
    }

    public void marquerRetour(LocalDate jour) {
        if (!estEnCours()) {
            throw new IllegalStateException("L'emprunt n°" + id + " a déjà été clos le " + dateRetourEffective);
        }
        if (jour.isBefore(dateEmprunt)) {
            throw new DonneeInvalideException("La date de retour ne peut être antérieure à la date d'emprunt.");
        }
        this.dateRetourEffective = jour;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Adherent getAdherent() {
        return adherent;
    }

    public Document getDocument() {
        return document;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public LocalDate getDateRetourEffective() {
        return dateRetourEffective;
    }
}