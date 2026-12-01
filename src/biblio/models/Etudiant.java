package biblio.models;

import biblio.exception.DonneeInvalideException;

public class Etudiant extends Adherent {
    private String niveau;

    public Etudiant(String matricule, String nom, String prenom, String email, String niveau) {
        super(matricule, nom, prenom, email);
        setNiveau(niveau);
    }

    @Override
    public int getQuota() {
        return 3;
    }

    @Override
    public String getType() {
        return "ETUDIANT";
    }

    public boolean estEnMaster() {
        return niveau != null && niveau.trim().toUpperCase().startsWith("M");
    }

    public String getNiveau() {
        return niveau;
    }

    public final void setNiveau(String niveau) {
        if (niveau == null || niveau.trim().isEmpty()) {
            throw new DonneeInvalideException("Le niveau est obligatoire pour un étudiant.");
        }
        this.niveau = niveau.trim();
    }
}