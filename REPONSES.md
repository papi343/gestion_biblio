# Réponses aux questions de réflexion — BiblioCampus

## Partie 1 — Programmation orientée objet
- **Q1 : Pourquoi `Document` est-elle abstraite ?**
  Un « document » générique n'existe pas physiquement dans la bibliothèque : chaque document est un livre, un mémoire ou une revue. Rendre la classe abstraite empêche d'écrire `new Document(...)`, qui n'aurait pas de sens métier (pas de durée d'emprunt ni de caractéristiques propres).
- **Q2 : Pourquoi `Empruntable` est-elle une interface et non une classe abstraite `DocumentEmpruntable` ?**
  Java n'autorise pas l'héritage multiple de classes. Avec des interfaces, on peut combiner librement des capacités indépendantes (`Empruntable`, `AvecAuteur`) sur `Livre` et `Memoire`, tout en laissant `Revue` hors d'`Empruntable` sans figer la hiérarchie.
- **Q3 : Danger d'appeler une méthode redéfinissable depuis un constructeur ?**
  Pendant l'exécution du constructeur de la classe mère, les attributs de la sous-classe ne sont pas encore initialisés (ils valent `null` ou `0`). Si le constructeur appelle une méthode redéfinie par la sous-classe, celle-ci risque un `NullPointerException` ou un comportement incohérent. Déclarer les setters appelés dans le constructeur en `final` élimine ce risque.
- **Q4 : Cohérence `equals` / `compareTo` et risque avec `TreeSet` :**
  Un `TreeSet` utilise `compareTo` pour détecter les doublons. Si `compareTo` renvoyait `0` pour deux documents différents (par exemple deux livres portant le même titre), le second serait ignoré par le `TreeSet`. Baser `equals`, `hashCode` et `compareTo` sur l'identifiant unique `code` garantit la cohérence.

## Partie 2 — Exceptions
- **Q5 : `EmpruntImpossibleException` checked vs `DaoException` unchecked :**
  `EmpruntImpossibleException` correspond à une situation métier normale et récupérable (quota atteint, document indisponible) : la couche présentation doit la gérer pour informer l'utilisateur. `DaoException` signale une panne technique imprévisible (coupure MySQL, requête SQL cassée) que le code métier ne peut pas réparer localement.
- **Q6 : `catch (BiblioException)` avant `catch (EmpruntImpossibleException)` :**
  Le compilateur refuse ce code (*unreachable catch block*), car `EmpruntImpossibleException` hérite de `BiblioException` : le premier bloc l'intercepterait systématiquement.
- **Q7 : Pourquoi `catch (Exception e) { e.printStackTrace(); }` est une mauvaise pratique ?**
  Cela avale silencieusement l'erreur, empêche l'appelant de savoir que l'opération a échoué (pas de rollback, pas de message adapté à l'utilisateur) et se contente de polluer la sortie standard.
- **Q8 : Ordre de fermeture dans `try-with-resources` et exceptions supprimées :**
  Les ressources sont fermées dans l'ordre **inverse** de leur déclaration (`ResultSet`, puis `PreparedStatement`, puis `Connection`). Si `close()` lève une exception alors qu'une première exception est déjà en cours, elle est attachée comme *suppressed exception* (consultable via `getSuppressed()`).

## Partie 3 — Collections et Streams
- **Q9 : Expérience `equals` / `hashCode` :**
  Sans `equals` ni `hashCode`, `HashSet` compare les références mémoire : deux instances identiques restent toutes les deux dans l'ensemble. Avec `equals` seul, les deux objets n'ont pas le même `hashCode` et tombent dans des buckets différents : les doublons ne sont toujours pas détectés. Avec les deux méthodes cohérentes, le même bucket est consulté puis `equals` confirme l'égalité.
- **Q10 : `List.copyOf` vs `Collections.unmodifiableList` :**
  `Collections.unmodifiableList` renvoie une vue : si la liste interne est modifiée plus tard, la vue change aussi. `List.copyOf` crée une vraie copie défensive indépendante et immuable.
- **Q11 : `LinkedHashMap` vs `HashMap` vs `TreeMap` :**
  `LinkedHashMap` conserve l'ordre d'insertion, `HashMap` privilégie la performance pure sans ordre garanti, et `TreeMap` maintient les clés triées selon leur ordre naturel ou un comparateur.
- **Q12 : Modification d'un attribut utilisé par `hashCode` :**
  Si la clé change après insertion, son hash change et l'objet devient introuvable dans une `HashMap` ou un `HashSet`. Ici `code` et `matricule` sont `final`, ce qui rend ce bug impossible.

## Partie 4 — JDBC et DAO
- **Q13 : Injection SQL et `PreparedStatement` :**
  En concaténant `' OR '1'='1` dans une chaîne SQL, la clause `WHERE` devient toujours vraie. Avec `PreparedStatement`, la structure de la requête est compilée séparément des paramètres `?`, traités comme de simples données.
- **Q14 : Utilité de `AND exemplaires_disponibles > 0` :**
  Protège contre les accès concurrents (*race condition*) : si deux demandes arrivent simultanément pour le dernier exemplaire, une seule mettra à jour une ligne (`executeUpdate() == 1`) et l'autre recevra `0` et déclenchera un rollback.
- **Q15 : Deuxième `UPDATE` qui échoue en mode `auto-commit` :**
  Sans transaction explicite, l'emprunt serait inséré dans `emprunt` mais le stock dans `document` ne serait pas décrémenté, violant la cohérence (RG9).
- **Q16 : Héritage en table unique (*Single Table*) :**
  *Avantages :* requêtes simples sans jointures entre sous-types, très rapide en lecture.
  *Inconvénients :* nombreuses colonnes `NULL` et impossibilité de poser des contraintes `NOT NULL` en base sur les attributs spécifiques à une sous-classe.
- **Q17 : Problème N+1 requêtes :**
  Pour 500 emprunts, exécuter 1 requête principale + 2 requêtes par ligne (`adherent` et `document`) génère $1 + 2 \times 500 = 1001$ allers-retours vers MySQL. Une seule requête avec `JOIN` ramène tout en un seul appel.

## Partie 5 — Principes SOLID
- **Q18 : Quand placer les transactions dans le service ?**
  Dès qu'un cas d'utilisation doit modifier de façon atomique plusieurs entités réparties sur plusieurs DAO différents, la frontière transactionnelle remonte au niveau du service.
- **Q19 : Intérêt d'injecter `Clock` :**
  Appeler `LocalDate.now()` lie le code à la date système réelle. Injecter un `Clock` permet de figer la date via `Clock.fixed(...)` dans les tests et le scénario `--date=...`.
- **Q20 : Importance de l'ordre des règles dans `Regles.standard()` :**
  Oui : si un adhérent en retard (ex: `E002`) demande un livre indisponible, placer `RegleAucunRetard` en premier garantit qu'il reçoit le motif prioritaire `RETARD_NON_REGLE`.
- **Q21 : `PenalitePlafonnee`, OCP et patron Décorateur :**
  Elle respecte l'OCP car on ajoute un plafond sans modifier `PenaliteJournaliere`, et applique le patron Décorateur car elle implémente `PolitiquePenalite` tout en enveloppant une autre `PolitiquePenalite`.
- **Q22 : Les `new` dans `Main` violent-ils le DIP ?**
  Non : `Main` joue le rôle de racine de composition (*Composition Root*). C'est son rôle d'assembler les implémentations concrètes, tandis que `service` et `presentation` ne dépendent que d'abstractions.

## Partie 6 — Intégration
- **Q23 : Les tests en mémoire suffisent-ils pour valider MySQL ?**
  Non : les DAO mémoire valident la logique métier, mais ne testent ni la syntaxe SQL, ni les contraintes MySQL (`CHECK`, `FOREIGN KEY`), ni les transactions réelles. Il faut compléter par des tests d'intégration contre une vraie base MySQL.
