package biblio.models;


import biblio.exception.DonneeInvalideException;

public class Memoire extends Document implements Empruntable, AvecAuteur {
    public static final int DUREE_EMPRUNT_JOURS = 7;
    private final String auteur;
    private final String filiere;

    public Memoire(String code, String titre, int annee, String auteur, String filiere) {
        super(code, titre, annee, 1);
        if (auteur == null || auteur.trim().isEmpty()) {
            throw new DonneeInvalideException("L'auteur est obligatoire pour un mémoire.");
        }
        if (filiere == null || filiere.trim().isEmpty()) {
            throw new DonneeInvalideException("La filière est obligatoire pour un mémoire.");
        }
        this.auteur = auteur.trim();
        this.filiere = filiere.trim();
    }

    @Override
    public String getType() {
        return "MEMOIRE";
    }

    @Override
    public String getDescription() {
        return "Mémoire " + filiere + " soutenu par " + auteur;
    }

    @Override
    public int dureeMaxJours() {
        return DUREE_EMPRUNT_JOURS;
    }

    @Override
    public String getAuteur() {
        return auteur;
    }

    public String getFiliere() {
        return filiere;
    }
}

