# Partie 4 : exceptions et tests

Cette partie reprend le code de la partie 3. Elle ajoute la levée d'exceptions dans `JaugeNaturel`, `Autobus` et `PassagerStandard`, les tests de ces cas d'erreur, le masquage des classes concrètes derrière une fabrique publique et un deuxième constructeur pour `Autobus` et `PassagerStandard`.

Compilation et exécution depuis le répertoire `Projet4` :

```
javac -encoding UTF-8 -d out -cp lib/junit-platform-console-standalone-6.1.3.jar src/tec/*.java src/Simple.java
java -cp out Simple
java -jar lib/junit-platform-console-standalone-6.1.3.jar execute -cp out --select-package tec
```

Les 54 tests passent et l'exécution de `Simple` est identique au résultat donné en commentaire.

## 1. Première expérimentation (JaugeNaturel)

Les tests `testLimiteVigieMaxInferieurVigieMin()` et `testMaxEgaleMin()` ont été retirés de `JaugeNaturelTest`, avec les attributs qu'ils utilisaient. Le constructeur de `JaugeNaturel` lève une `IllegalArgumentException` si `vigieMin >= vigieMax`.

### 1.1 Lever une exception

Question : « Expliquer pourquoi une seule exception est levée et non les deux. »

Quand `creerJauge(78, 13, 0)` lève l'exception, l'exécution de la méthode s'arrête immédiatement et l'exception remonte vers l'appelant. La ligne suivante, `creerJauge(-45, -45, -45)`, n'est donc jamais exécutée.

### 1.2 Capturer une exception

Question : « Pourquoi faut-il deux blocs try/catch pour s'assurer que l'exception est bien levée dans tous les cas d'instanciation invalide ? »

Pour la même raison. Avec un seul bloc `try`, la première exception fait sauter directement au `catch` et la deuxième instanciation n'est jamais testée. Un bloc par instanciation garantit que chaque cas est exécuté et vérifié. Dans chaque `try`, un `fail(...)` placé après l'instanciation fait échouer le test si aucune exception n'est levée (vérifié en retirant temporairement le `throw` du constructeur : le test échoue avec le message « vigieMin > vigieMax : IllegalArgumentException attendue »).

Question : « Quelle est la valeur des variables inverse, egale dans la partie catch ? »

`null`. L'exception est levée pendant l'appel du constructeur, avant l'affectation : la variable garde donc sa valeur initiale. Le test le vérifie avec `assertNull(inverse)` et `assertNull(egale)`.

Question : « Comment déclarer les variables pour les utiliser à la fois dans la clause try et la clause catch ? »

Il faut les déclarer avant le `try`, et les initialiser (ici à `null`). Une variable déclarée dans le `try` n'est pas visible dans le `catch`. Sans initialisation, le compilateur refuse de la lire dans le `catch`, puisqu'elle pourrait ne pas avoir été affectée.

### 1.3 Exception contrôlée

Question : « Donner la classe de base de cette exception ? »

`NullPointerException` hérite de `RuntimeException`, qui hérite de `Exception`, puis de `Throwable`.

Question : « Compiler et exécuter. Expliquer le résultat. »

La compilation passe sans clause `throws`, car les sous-classes de `RuntimeException` ne sont pas contrôlées. À l'exécution, la méthode est privée et n'est appelée par aucun test, donc rien ne change. Si on l'appelle depuis une méthode `@Test`, l'exception remonte jusqu'à JUnit et le test est signalé en erreur avec le message « Attention ».

Question : « Pourquoi cette exception est-elle contrôlée et pas la précédente ? »

`ClassNotFoundException` hérite directement de `Exception`, et non de `RuntimeException`. Java impose pour ces exceptions la règle « capturer ou déclarer » : toute méthode qui peut la lever doit la capturer ou l'indiquer dans sa clause `throws`.

Question : « Comment corriger les autres erreurs sans capturer l'exception ? »

En ajoutant `throws ClassNotFoundException` (ou `throws Exception`) à toutes les méthodes qui appellent `testExceptionControlee()`, et ainsi de suite jusqu'aux méthodes de test. JUnit accepte une clause `throws` sur une méthode `@Test`.

Question : « Exécuter les tests. Expliquer le résultat. »

Le test qui appelle la méthode est en erreur : l'exception n'est capturée nulle part dans le code, donc JUnit la récupère et l'affiche. Pour ne pas casser la suite de tests, la méthode est laissée en commentaire à la fin de `JaugeNaturelTest`.

## 2. Quatrième itération du paquetage tec

### 2.1 Cas d'erreur

Toutes les méthodes des interfaces `Bus` et `Passager`, ainsi que les constructeurs, lèvent une exception non contrôlée. `monterDans()` et `allerArretSuivant()` capturent ces exceptions (`catch (RuntimeException e)`) et lèvent à la place une `UsagerInvalideException`, avec l'usager, le transport en cause et le message de l'exception d'origine.

Dans `Autobus` :

- les constructeurs refusent un nombre de places négatif (`IllegalArgumentException`) ;
- `demanderPlaceAssise` et `demanderPlaceDebout` refusent un passager `null` (`IllegalArgumentException`), un passager qui n'est pas dehors ou qui est déjà dans le bus (`IllegalStateException`) ;
- `demanderChangerEnDebout` refuse un passager absent du bus ou qui n'est pas assis, et `demanderChangerEnAssis` un passager absent ou qui n'est pas debout (`IllegalStateException`) ;
- `demanderSortie` refuse un passager absent du bus, ou qui y est mais n'est ni assis ni debout (`IllegalStateException`) ;
- `allerArretSuivant` lève une `UsagerInvalideException` si un passager provoque une erreur pendant l'arrêt.

Dans `PassagerStandard` :

- les constructeurs refusent un nom `null` ou vide et une destination inférieure ou égale à 0 (`IllegalArgumentException`) ;
- `accepterSortie`, `accepterPlaceAssise` et `accepterPlaceDebout` refusent de remettre le passager dans l'état où il est déjà (`IllegalStateException`) ;
- `nouvelArret` refuse un bus `null` (`IllegalArgumentException`), un passager dehors ou une destination déjà dépassée, c'est-à-dire destination < numéro d'arrêt (`IllegalStateException`) ;
- `monterDans` lève une `UsagerInvalideException` si le transport est `null`, si le passager n'est pas dehors, si le transport n'est pas un `Bus` (problème de conversion de type, `ClassCastException`) ou si le bus refuse la demande avec une exception.

Dans chaque cas, la vérification est faite avant toute modification : quand une exception est levée, l'état du bus (jauges, tableau) et celui du passager ne changent pas. Les tests le vérifient.

Les tests des cas d'erreur sont dans deux classes à part, `AutobusExceptionTest` et `PassagerStandardExceptionTest`, avec la même structure qu'en section 1.2 (`try`, appel, `fail(...)`, vérifications dans le `catch`). On a ajouté trois faussaires :

- `FauxTransport` réalise seulement `Transport`, pour provoquer la `ClassCastException` dans `monterDans()` ;
- `FauxBusErreur` lève une `IllegalStateException` à chaque demande, pour vérifier que `monterDans()` la transforme en `UsagerInvalideException` ;
- `FauxPassagerErreur` hérite de `FauxPassager` et lève une `IllegalStateException` dans `nouvelArret()`, pour vérifier le même comportement dans `allerArretSuivant()`.

Le test `testDemanderSortiePassagerAbsent` de `AutobusTest` a été modifié : en partie 3, la sortie d'un passager absent ne faisait rien, elle lève maintenant une `IllegalStateException`.

Conséquence sur `Autobus` : `JaugeNaturel` refuse désormais `vigieMin == vigieMax`. Avec des jauges `(0, nbPlaces, 0)`, un bus sans place assise ou sans place debout ne pouvait plus être créé. Les jauges du bus sont donc créées avec `vigieMin = -1`. Cela ne change rien au comportement, car le bus n'utilise que `estRouge()`.

### 2.2 Masquage d'information

Question : « Proposer une solution pour éviter ce problème de portée ? Désavantage de cette solution ? »

Le problème : les méthodes d'une interface sont forcément publiques, et une classe qui réalise l'interface ne peut pas réduire leur visibilité. Comme `Autobus` et `PassagerStandard` étaient publiques, le client pouvait appeler directement `demanderPlaceAssise()`, `accepterSortie()`, `nouvelArret()`, etc., alors que `Bus` et `Passager` sont censées être privées au paquetage. Par exemple, `new PassagerStandard("Kaylee", 5).accepterPlaceAssise()` compilait dans `Simple`.

La solution retenue : `Autobus` et `PassagerStandard` ne sont plus publiques. Une classe publique `FabriqueTec` fournit des méthodes statiques (`faireAutobus`, `fairePassagerStandard`) qui renvoient les objets sous les types publics `Transport` et `Usager`. Le client ne voit plus que `Transport`, `Usager`, `UsagerInvalideException` et `FabriqueTec`. Une classe client hors du paquetage qui écrit `new Autobus(1, 1)` ne compile plus (« cannot find symbol »).

Désavantages :

- le code client doit être modifié : `Simple` utilise maintenant la fabrique au lieu de `new` ;
- le client ne peut plus hériter de `Autobus` ou de `PassagerStandard` ;
- chaque nouvelle classe concrète ou nouveau constructeur doit être ajouté à la fabrique ;
- la documentation de `Autobus` et `PassagerStandard` n'apparaît plus dans la javadoc publique.

### 2.3 Deuxième constructeur

- `Autobus(int nbPlace)` appelle `this(nbPlace, nbPlace)`.
- `PassagerStandard(int destination)` appelle `this("PassagerStandard" + destination, destination)`.

Question : « Expliquer l'instanciation avec ce deuxième constructeur (tracer les appels). »

Pour `new Autobus(3)` :

1. `Autobus(int)` est appelé avec `nbPlace = 3` ;
2. sa première instruction, `this(3, 3)`, appelle `Autobus(int, int)` ;
3. `Autobus(int, int)` appelle implicitement `Object()`, vérifie les paramètres, crée les deux jauges et le tableau de 6 cases, puis met `arret` à 0 ;
4. le retour se fait dans `Autobus(int)`, qui n'a plus rien à exécuter.

Pour `new PassagerStandard(7)`, la chaîne `"PassagerStandard7"` est calculée avant l'appel `this("PassagerStandard7", 7)`. `PassagerStandard(String, int)` fait ensuite les vérifications et initialise l'état à dehors.

Question : « Dans quel cas faudrait-il tester ce nouveau code ? »

Un constructeur qui ne fait que déléguer est en grande partie couvert par les tests du constructeur principal. Il faut le tester dès qu'il ajoute du code propre : c'est le cas de `PassagerStandard(int)`, qui calcule le nom (`testConstructeurUnParametre` vérifie `"PassagerStandard7"`). Pour `Autobus(int)`, un test simple vérifie que les bons arguments sont transmis, c'est-à-dire autant de places assises que de places debout. Ces constructeurs sont aussi accessibles au client via la fabrique, ce qui justifie de les tester.

### 2.4 Fin de l'itération

À compléter.

- Problème de duplication de code :
- Problème de duplication d'instance :
- Autres problèmes :

## 3. Nouvelle architecture

À compléter : diagramme de classes à mettre à jour à partir de `uml/classes-tec.puml` de la partie 3 (ajouter `FabriqueTec`, les trois nouveaux faussaires et les deux classes de test d'exceptions ; `Autobus` et `PassagerStandard` deviennent privées au paquetage).
