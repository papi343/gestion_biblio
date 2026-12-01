package biblio.models;

import java.time.Year;
import java.util.Objects;
import biblio.exception.DonneeInvalideException;

public abstract class Document implements Comparable<Document> {
    private final String code;
    private String titre;
    private int annee;
    private final int nbExemplaires;
    private int exemplairesDisponibles;

    protected Document(String code, String titre, int annee, int nbExemplaires) {
        if (code == null || code.trim().isEmpty()) {
            throw new DonneeInvalideException("Le code du document ne peut être vide.");
        }
        if (nbExemplaires < 1) {
            throw new DonneeInvalideException("Le nombre d'exemplaires doit être au moins 1.");
        }
        this.code = code.trim().toUpperCase();
        setTitre(titre);
        setAnnee(annee);
        this.nbExemplaires = nbExemplaires;
        this.exemplairesDisponibles = nbExemplaires;
    }

    public abstract String getType();
    public abstract String getDescription();

    public boolean estDisponible() {
        return exemplairesDisponibles > 0;
    }

    public void sortirExemplaire() {
        if (exemplairesDisponibles <= 0) {
            throw new IllegalStateException("Aucun exemplaire disponible pour sortir.");
        }
        exemplairesDisponibles--;
    }

    public void rentrerExemplaire() {
        if (exemplairesDisponibles >= nbExemplaires) {
            throw new IllegalStateException("Tous les exemplaires sont déjà rentrés.");
        }
        exemplairesDisponibles++;
    }

    public final void setTitre(String titre) {
        if (titre == null || titre.trim().isEmpty()) {
            throw new DonneeInvalideException("Le titre ne peut être vide.");
        }
        this.titre = titre.trim();
    }

    public final void setAnnee(int annee) {
        int anneeCourante = Year.now().getValue();
        if (annee < 1450 || annee > anneeCourante) {
            throw new DonneeInvalideException("Année invalide : " + annee + " (doit être entre 1450 et " + anneeCourante + ")");
        }
        this.annee = annee;
    }

    public void setExemplairesDisponibles(int disponibles) {
        if (disponibles < 0 || disponibles > nbExemplaires) {
            throw new DonneeInvalideException("Exemplaires disponibles invalides : " + disponibles);
        }
        this.exemplairesDisponibles = disponibles;
    }

    public String getCode() {
        return code;
    }

    public String getTitre() {
        return titre;
    }

    public int getAnnee() {
        return annee;
    }

    public int getNbExemplaires() {
        return nbExemplaires;
    }

    public int getExemplairesDisponibles() {
        return exemplairesDisponibles;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Document document)) return false;
        return Objects.equals(code, document.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public int compareTo(Document o) {
        return this.code.compareTo(o.code);
    }

    @Override
    public String toString() {
        return String.format("[%-7s] %s - %s (%d) %d/%d dispo",
                getType(), code, titre, annee, exemplairesDisponibles, nbExemplaires);
    }
}
