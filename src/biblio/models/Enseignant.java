package biblio.models;

import biblio.exception.DonneeInvalideException;

public class Enseignant extends Adherent {
    private String departement;

    public Enseignant(String matricule, String nom, String prenom, String email, String departement) {
        super(matricule, nom, prenom, email);
        setDepartement(departement);
    }

    @Override
    public int getQuota() {
        return 5;
    }

    @Override
    public String getType() {
        return "ENSEIGNANT";
    }

    public String getDepartement() {
        return departement;
    }

    public final void setDepartement(String departement) {
        if (departement == null || departement.trim().isEmpty()) {
            throw new DonneeInvalideException("Le département est obligatoire pour un enseignant.");
        }
        this.departement = departement.trim();
    }
}