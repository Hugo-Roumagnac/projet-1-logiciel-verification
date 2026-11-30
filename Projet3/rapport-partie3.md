# Partie 3 : réalisation du paquetage tec

Cette partie reprend le code de la partie 2 (classes `Autobus` et `PassagerStandard`, interfaces `Bus`, `Passager`, `Transport`, `Usager`) et remplace les faux objets écrits jusque-là à l'intérieur des classes de test par les classes faussaires fournies dans `usageDeFaux.zip`. Les tests ont été réorganisés selon l'ordre demandé par le sujet, et le diagramme de classes a été mis à jour.

## Réponses aux questions du sujet

Chaque question est citée telle qu'elle apparaît dans le sujet, avec le numéro de sa section.

### Section 1.1.1, instanciation de PassagerStandard

Question : « D'après la spécification de cette classe, combien faut-il de cas d'instanciation ? »

Un seul. D'après la spécification de `Passager`, un passager est toujours dans l'état dehors à sa création, et le constructeur `PassagerStandard(String nom, int destination)` ne permet pas de choisir un autre état. Ce cas est testé par `testInstanciation` dans `PassagerStandardTest`, qui vérifie que `estDehors()` est vrai et que `estAssis()` et `estDebout()` sont faux.

### Section 1.1.1, instanciation d'Autobus

Question : « D'après la spécification de cette classe, combien faut-il de cas d'instanciation ? »

Quatre. L'état observable après instanciation est le couple `aPlaceAssise()`, `aPlaceDebout()`, et chaque valeur dépend uniquement du paramètre correspondant du constructeur (nul ou strictement positif). Les quatre combinaisons sont : places assises et debout, seulement des places assises, seulement des places debout, aucune place. Chaque cas a sa propre méthode dans `AutobusTest` : `testInstanciationPlacesAssisesEtDebout`, `testInstanciationSeulementAssis`, `testInstanciationSeulementDebout` et `testInstanciationSansPlace`.

### Section 2.1.1, substitution du faux passager

Question : « A quel condition une instance de cette classe peut être substituée à une instance de la classe PassagerStandard ? »

La classe `Autobus` ne connaît ses passagers qu'à travers le type `Passager` : c'est le type du paramètre de toutes les méthodes `demander*` et celui du tableau `passagers`. Une instance de `FauxPassager` peut donc remplacer une instance de `PassagerStandard` à condition que sa classe réalise l'interface `Passager` (`class FauxPassager implements Passager, Usager`). Comme `Passager` est une interface privée au paquetage, `FauxPassager` doit aussi être compilée dans le paquetage `tec`. Elle réalise également `Usager`, ce qui correspond à la méthode `monterDans` présente dans le faussaire fourni.

### Section 2.1.2, substitution des faux bus

Question : « A quel condition une instance de cette classe peut être substituée à une instance de la classe Autobus ? »

La classe du faux bus doit réaliser les interfaces `Bus` et `Transport`, et appartenir au paquetage `tec` puisque `Bus` y est privée. `Bus` est le type du paramètre de `nouvelArret`. `Transport` est le type du paramètre de `monterDans`, et `PassagerStandard.monterDans` convertit ensuite ce transport en `Bus` par un transtypage. Un faux bus qui ne réaliserait que `Transport` serait donc accepté à la compilation mais provoquerait une `ClassCastException` à l'exécution.

### Section 2.2, objet receveur en paramètre

Question : « comment passer l'objet receveur en paramètre d'une méthode ? »

Avec le mot-clé `this`, qui désigne l'objet receveur de la méthode en cours. Dans `PassagerStandard`, le passager se transmet lui-même au bus avec `b.demanderPlaceAssise(this)` dans `monterDans` et `bus.demanderSortie(this)` dans `nouvelArret`. De la même façon, `Autobus.allerArretSuivant` appelle `passagers[i].nouvelArret(this, arret)`, ce qui permet au passager de répondre au bus qui l'a prévenu.

### Section 2.2, égalité entre deux chaînes

Question : « Comment calculer l'égalité entre deux chaînes ? »

Avec la méthode `equals` de `String`, qui compare le contenu des deux chaînes caractère par caractère. Les tests utilisent `assertEquals(attendu, obtenu)`, qui appelle `equals`, par exemple `assertEquals(":demanderSortie:", bus.message)`. L'opérateur `==` compare les références et non le contenu : son résultat dépendrait du partage des littéraux par la JVM, il ne convient donc pas ici.

### Section 3, nouvelle architecture

Demande : « Présenter sur un diagramme de classe la nouvelle architecture obtenue. »

Le script PlantUML du diagramme se trouve dans `uml/classes-tec.puml` et son rendu dans `uml/classes-tec.png`. Il reprend celui de la partie 2 et ajoute les cinq faussaires et les deux classes de test. `FauxPassager` réalise `Passager` et `Usager`, chaque `FauxBus*` réalise `Bus` et `Transport`. `AutobusTest` dépend d'`Autobus` et de `FauxPassager`, `PassagerStandardTest` dépend de `PassagerStandard` et des quatre faux bus. Les classes concrètes `Autobus` et `PassagerStandard` ne dépendent toujours que des interfaces `Passager` et `Bus`, jamais l'une de l'autre : c'est ce qui permet de tester chacune avec des faussaires.

## Organisation des fichiers

Toutes les sources sont dans `src/tec`, à l'exception du programme client `src/Simple.java` qui reste dans le paquetage anonyme. Les faussaires sont `FauxPassager.java`, `FauxBusVide.java`, `FauxBusAssis.java`, `FauxBusDebout.java` et `FauxBusPlein.java`. La documentation générée par javadoc (option `-package`, pour inclure les interfaces privées au paquetage) est dans `doc/`.

Compilation et exécution depuis le répertoire `Projet3` :

```
javac -encoding UTF-8 -d out -cp lib/junit-platform-console-standalone-6.1.3.jar src/tec/*.java src/Simple.java
java -cp out Simple
java -jar lib/junit-platform-console-standalone-6.1.3.jar execute -cp out --select-package tec
```

## Adaptation des faussaires fournis

Les fichiers de `usageDeFaux.zip` ne compilent pas tels quels dans le projet : ils n'ont pas de déclaration de paquetage, ne réalisent aucune interface et leurs méthodes ont la visibilité paquetage. Les modifications se limitent à ce qui est nécessaire pour la substitution. Chaque classe est déclarée dans `package tec;` sans le mot-clé `public`, ce qui en fait une classe privée au paquetage. Les méthodes qui réalisent une interface sont passées en `public`, car une méthode d'interface est implicitement publique et Java interdit d'en réduire la visibilité dans la classe qui la réalise. Les `throws UsagerInvalideException` laissés en commentaire ont été retirés : une réalisation peut lever moins d'exceptions que la méthode qu'elle réalise. Le comportement (valeurs retournées, contenu de `message`, appels aux modificateurs) est identique aux originaux.

## Tests

Pour `PassagerStandard`, les trois modificateurs `accepterPlaceAssise`, `accepterPlaceDebout` et `accepterSortie` ont chacun leur méthode de test, qui crée une nouvelle instance, appelle le modificateur et vérifie les trois accesseurs. `monterDans` est testée avec chacun des quatre faux bus. Le passager demande d'abord une place assise, puis une place debout s'il est encore dehors après la première demande. Avec `FauxBusVide` et `FauxBusAssis`, la dernière méthode appelée est `:demanderPlaceAssise:` et le passager est assis. Avec `FauxBusDebout`, c'est `:demanderPlaceDebout:` et le passager est debout. Avec `FauxBusPlein`, la trace est aussi `:demanderPlaceDebout:` mais le passager reste dehors. Pour `nouvelArret`, deux tests distinguent un arrêt qui n'est pas la destination (aucun appel, `message` reste à `???`) et l'arrêt de destination (`:demanderSortie:` puis état dehors).

Le sujet proposait de passer `null` aux méthodes `demander*` d'`Autobus` tant que les interactions n'étaient pas écrites. Depuis la partie 2, ces méthodes appellent le modificateur du passager, ce qui lèverait une `NullPointerException` : les tests utilisent donc directement `FauxPassager`. Son état est fixé dans le test par la variable `status`, puisque ses modificateurs ne font que remplir `message`. Ce point compte pour `demanderSortie`, qui choisit la jauge à décrémenter d'après `estAssis()` et `estDebout()` : sans affectation de `status`, le faux passager serait vu comme dehors et aucune place ne serait libérée. Les tests couvrent l'acceptation et le refus de chaque demande, le changement de place refusé faute de place libre, la sortie d'un passager absent du tableau (aucun appel au passager, jauges inchangées), la notification de tous les passagers à chaque arrêt, l'absence de notification après une sortie et la réutilisation d'une case libérée du tableau. Deux tests `testToString` fixent le format d'affichage utilisé par `Simple`.

## Stockage des passagers

`Autobus` stocke ses passagers dans un tableau de taille `nbAssis + nbDebout`, ce qui suffit puisque les jauges empêchent d'accepter plus de passagers que de places. Une sortie remet la case à `null` et l'ajout prend la première case libre. `allerArretSuivant` parcourt le tableau en ignorant les cases vides : un passager qui sort pendant ce parcours libère sa propre case, ce qui ne perturbe pas l'itération sur les cases suivantes.

## Intégration

Avec toutes les sources dans le même répertoire, `Simple` compile et son exécution est identique au résultat donné en commentaire à la fin de `Simple.java`. Les 36 tests du paquetage (`JaugeNaturelTest`, `EtatPassagerTest`, `AutobusTest`, `PassagerStandardTest`) passent avec le moteur JUnit Vintage contenu dans `lib/junit-platform-console-standalone-6.1.3.jar`.
