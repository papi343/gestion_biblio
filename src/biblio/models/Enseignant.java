package biblio.models;

public class Enseignant extends Adherent {
    private String departement;

    public Enseignant(String matricule, String nom, String prenom, String email, String departement) {
        super(matricule, nom, prenom, email);
        this.departement = departement;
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

    public void setDepartement(String departement) {
        this.departement = departement;
    }
}