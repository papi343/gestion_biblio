package biblio.models;

import java.util.Objects;
import java.util.regex.Pattern;
import biblio.exception.DonneeInvalideException;

public abstract class Adherent {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final String matricule;
    private String nom;
    private String prenom;
    private String email;

    protected Adherent(String matricule, String nom, String prenom, String email) {
        if (matricule == null || matricule.trim().isEmpty()) {
            throw new DonneeInvalideException("Le matricule est obligatoire.");
        }
        this.matricule = matricule.trim().toUpperCase();
        setNom(nom);
        setPrenom(prenom);
        setEmail(email);
    }

    public abstract int getQuota();
    public abstract String getType();

    public String getNomComplet() {
        return prenom + " " + nom.toUpperCase();
    }

    public final void setEmail(String email) {
        String emailNettoye = email == null ? null : email.trim();
        if (emailNettoye == null || !EMAIL.matcher(emailNettoye).matches()) {
            throw new DonneeInvalideException("Email invalide : " + email);
        }
        this.email = emailNettoye.toLowerCase();
    }

    public String getMatricule() {
        return matricule;
    }

    public String getNom() {
        return nom;
    }

    public final void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new DonneeInvalideException("Le nom est obligatoire.");
        }
        this.nom = nom.trim();
    }

    public String getPrenom() {
        return prenom;
    }

    public final void setPrenom(String prenom) {
        if (prenom == null || prenom.trim().isEmpty()) {
            throw new DonneeInvalideException("Le prénom est obligatoire.");
        }
        this.prenom = prenom.trim();
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Adherent adherent)) return false;
        return Objects.equals(matricule, adherent.matricule);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricule);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s (%s)", getType(), matricule, getNomComplet(), email);
    }
}
