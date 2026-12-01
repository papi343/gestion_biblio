package biblio.models;

public class Etudiant extends Adherent {
    private String niveau;

    public Etudiant(String matricule, String nom, String prenom, String email, String niveau) {
        super(matricule, nom, prenom, email);
        this.niveau = niveau;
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

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
}