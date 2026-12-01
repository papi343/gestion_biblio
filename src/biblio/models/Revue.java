package biblio.models;


import biblio.exception.DonneeInvalideException;

public class Revue extends Document {
    private final int numero;

    public Revue(String code, String titre, int annee, int numero, int nbExemplaires) {
        super(code, titre, annee, nbExemplaires);
        if (numero <= 0) {
            throw new DonneeInvalideException("Le numéro de revue doit être strictement positif.");
        }
        this.numero = numero;
    }

    @Override
    public String getType() {
        return "REVUE";
    }

    @Override
    public String getDescription() {
        return "Revue n°" + numero + " - consultation sur place";
    }

    public int getNumero() {
        return numero;
    }
}
