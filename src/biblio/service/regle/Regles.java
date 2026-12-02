package biblio.service.regle;

import java.util.ArrayList;
import java.util.List;

// Fabrique des jeux de règles prêts à l'emploi.
// L'ordre est volontaire : on bloque d'abord les adhérents en retard avant même de vérifier le stock.
public final class Regles {

    private Regles() {
    }

    public static List<RegleEmprunt> standard() {
        return List.of(
                new RegleAucunRetard(),
                new RegleDejaEmprunte(),
                new RegleQuota(),
                new RegleDisponibilite()
        );
    }

    public static List<RegleEmprunt> avecAccesMemoires() {
        List<RegleEmprunt> liste = new ArrayList<>(standard());
        liste.add(new RegleAccesMemoires());
        return List.copyOf(liste);
    }
}
