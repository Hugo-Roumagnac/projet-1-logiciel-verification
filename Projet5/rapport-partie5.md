# Partie 5 : héritage et factorisation

Cette partie reprend le code de la partie 4. Le code commun aux passagers est regroupé dans une classe abstraite `PassagerAbstrait`, `PassagerStandard` en hérite, et deux nouveaux caractères sont ajoutés : `PassagerStresse` et `PassagerLunatique`. Les tests des passagers sont factorisés de la même façon dans une classe abstraite `PassagerAbstraitTest`.

Compilation et exécution depuis le répertoire `Projet5` :

```
javac -encoding UTF-8 -d out -cp lib/junit-platform-console-standalone-6.1.3.jar src/tec/*.java src/Simple.java
java -cp out Simple
java -jar lib/junit-platform-console-standalone-6.1.3.jar execute -cp out --select-package tec
```

Les 117 tests passent. Le détail du nombre de tests est donné en section 2.3.

## 1. Nouvelle architecture

Les deux préoccupations sont d'éviter la duplication de code et de pouvoir ajouter un caractère sans modifier le code existant du paquetage.

### 1.1 Première solution : une seule classe

Question : « Quelle conclusion par rapport à nos deux préoccupations ? »

Il n'y a pas de duplication : le nom, la destination, l'état et les modificateurs n'existent qu'une fois. En revanche, la deuxième préoccupation n'est pas respectée du tout. Ajouter un caractère oblige à ouvrir `PassagerStandard`, à prévoir une nouvelle valeur pour la variable et à ajouter une branche dans `monterDans()` et dans `nouvelArret()`. Chaque ajout peut casser les caractères qui marchaient déjà, et tous les tests de la classe sont à relancer.

D'autres défauts apparaissent : les deux méthodes grossissent à chaque caractère, la variable peut recevoir une valeur qui ne correspond à aucun caractère (il faut la vérifier), chaque instance transporte le code des autres caractères, et le nom `PassagerStandard` ne correspond plus à ce que fait la classe.

### 1.2 Deuxième solution : relation type/sous-type

Question : « Conclusion ? »

Cette fois le code existant n'est pas modifié : on ajoute une classe qui réalise `Passager` et `Usager` (il faut juste ajouter une méthode dans `FabriqueTec`). Par contre la duplication est maximale. Les attributs, le constructeur et ses vérifications, les accesseurs, les trois modificateurs, `toString()` et une bonne partie de `monterDans()` et `nouvelArret()` sont recopiés dans chaque classe. Une correction (par exemple une vérification ajoutée en partie 4) doit être faite dans toutes les copies, et les tests sont eux aussi copiés.

### 1.3 Troisième solution : héritage

Question : « Conclusion ? »

Les deux préoccupations sont mieux respectées : les sous-classes réutilisent le code de `PassagerStandard` sans le copier, et un nouveau caractère est une nouvelle classe, sans toucher aux autres. Mais `PassagerStandard` joue deux rôles à la fois, celui d'un caractère et celui de base commune. Un passager stressé « est un » passager standard, ce qui est faux, et une modification du comportement standard (comme celle demandée en section 2.2) se répercute sur toutes les sous-classes.

Question : « Il reste du code dupliqué. Lequel ? »

Les sous-classes redéfinissent entièrement `monterDans()` et `nouvelArret()`, alors qu'une grande partie de ces deux méthodes ne dépend pas du caractère :

- dans `monterDans()` : les vérifications du transport `null` et du passager qui n'est pas dehors, le transtypage `(Bus) t`, et le `try/catch` qui transforme l'exception non contrôlée en `UsagerInvalideException` ;
- dans `nouvelArret()` : les vérifications du bus `null`, du numéro d'arrêt, du passager dehors et de la destination dépassée, puis la demande de sortie à l'arrêt de destination.

Ce code est recopié dans chaque redéfinition. Il faut en plus que la destination, privée dans `PassagerStandard`, devienne accessible aux sous-classes.

La classe de base `PassagerAbstrait` résout ces problèmes : elle contient seulement ce qui est commun, et chaque caractère, y compris le standard, en hérite.

Demande : « Produire le diagramme de classe. »

Le diagramme est décrit en section 3.

## 2. Réalisation

### 2.1 Une classe de base abstraite

`PassagerAbstrait` a été construite à partir de `PassagerStandard` en suivant les étapes du sujet : copie du fichier, changement du nom de la classe et du constructeur, déclaration `abstract`, puis `monterDans()` et `nouvelArret()` déclarées abstraites. Cette première version compile. Elle n'est pas publique, comme `PassagerStandard` depuis la partie 4.

`PassagerStandard` hérite ensuite de `PassagerAbstrait`. Ses attributs et toutes ses méthodes sauf `monterDans()` et `nouvelArret()` ont été supprimés, et la déclaration `implements Usager, Passager` aussi, puisque la classe de base réalise déjà ces interfaces.

Question : « Comment rendre la destination accessible aux classes dérivées ? »

Après la suppression des attributs, `nouvelArret()` dans `PassagerStandard` ne compile plus :

```
error: destination has private access in PassagerAbstrait
```

Un attribut privé n'est visible que dans la classe qui le déclare, même pour une sous-classe. Il y a deux possibilités : déclarer l'attribut `protected`, ou le laisser `private` et ajouter une méthode qui renvoie sa valeur.

Question : « Dans quel cas est-il préférable de définir une méthode qui renvoie sa valeur ? Quel est le modificateur d'accès de cette méthode ? »

La méthode est préférable quand les sous-classes doivent seulement lire la valeur. Avec un attribut `protected` non `final`, une sous-classe pourrait le modifier et contourner les vérifications du constructeur. Ici l'attribut est `final`, donc ce risque n'existe pas, mais la méthode garde l'avantage de cacher la représentation : la classe de base peut changer la façon de stocker ou de calculer la destination sans toucher aux sous-classes. Il faut aussi savoir qu'en Java `protected` donne en plus l'accès à tout le paquetage, donc un attribut `protected` serait lisible par `Autobus` et par les faussaires.

Nous avons gardé l'attribut privé et ajouté :

```java
protected final int destination() {
  return destination;
}
```

Le modificateur est `protected`, puisque la méthode n'est destinée qu'aux sous-classes et ne fait pas partie des interfaces `Passager` et `Usager`. Elle est aussi `final` (voir section 2.2).

Après ces modifications, les tests de la partie 4 passent toujours : `PassagerStandardTest` et `PassagerStandardExceptionTest`, sans aucune modification, donnent 22 tests réussis sur 22. Ils servent ici de tests de non-régression.

Question : « Pourquoi l'appel au constructeur de la classe de base est-il nécessaire ? Si le corps du constructeur de `PassagerStandard` est vide, vous obtenez un message d'erreur. Expliquez ce message d'erreur. »

Les attributs `nom`, `destination` et `etat` sont privés dans `PassagerAbstrait` : le constructeur de `PassagerStandard` ne peut pas les initialiser lui-même. Seul le constructeur de la classe de base peut le faire, et c'est aussi lui qui contient les vérifications des paramètres. Le constructeur de `PassagerStandard` s'écrit donc :

```java
public PassagerStandard(String nom, int destination) {
  super(nom, destination);
}
```

En Java, la première instruction d'un constructeur est toujours un appel à un constructeur de la classe parente (`super(...)`) ou à un autre constructeur de la même classe (`this(...)`). Si on n'écrit rien, le compilateur ajoute un appel implicite `super()`, sans argument. Avec un corps vide, on obtient :

```
error: constructor PassagerAbstrait in class PassagerAbstrait cannot be applied to given types;
  required: String,int
  found:    no arguments
  reason: actual and formal argument lists differ in length
```

Le compilateur cherche un constructeur `PassagerAbstrait()` sans paramètre pour l'appel implicite, mais la classe n'a que `PassagerAbstrait(String, int)`. Comme un constructeur est déclaré, Java ne fournit pas de constructeur par défaut. Le deuxième constructeur, `PassagerStandard(int destination)`, ne change pas : il appelle `this(...)`, qui appelle à son tour `super(...)`.

Le constructeur de `PassagerAbstrait` est déclaré `protected` : une classe abstraite ne peut pas être instanciée, il n'est appelé que par les constructeurs des sous-classes.

### 2.2 Définir ce qu'il faut paramétrer

Demande : « Pour chaque caractère, donner le code de ces deux méthodes. »

Avant l'introduction des méthodes socles, chaque caractère redéfinit les deux méthodes en entier. Pour le passager stressé :

```java
public void monterDans(Transport t) throws UsagerInvalideException {
  if (t == null) {
    throw new UsagerInvalideException(nom() + " : transport null", this, t);
  }
  if (!estDehors()) {
    throw new UsagerInvalideException(nom() + " n'est pas dehors", this, t);
  }
  try {
    Bus b = (Bus) t;
    b.demanderPlaceAssise(this);
  } catch (RuntimeException e) {
    UsagerInvalideException erreur =
        new UsagerInvalideException(nom() + " ne peut pas monter : " + e.getMessage(), this, t);
    erreur.initCause(e);
    throw erreur;
  }
}

public void nouvelArret(Bus bus, int numeroArret) {
  if (bus == null) {
    throw new IllegalArgumentException("bus null");
  }
  if (numeroArret <= 0) {
    throw new IllegalArgumentException("numero d'arret invalide : " + numeroArret);
  }
  if (estDehors()) {
    throw new IllegalStateException(nom() + " est prevenu d'un arret alors qu'il est dehors");
  }
  if (numeroArret > destination()) {
    throw new IllegalStateException(nom() + " a depasse sa destination");
  }
  if (numeroArret == destination()) {
    bus.demanderSortie(this);
  } else if (destination() - numeroArret <= 3 && estAssis()) {
    bus.demanderChangerEnDebout(this);
  }
}
```

Pour le passager lunatique, les deux méthodes sont identiques sauf deux endroits. Dans le `try` de `monterDans()` :

```java
    Bus b = (Bus) t;
    b.demanderPlaceDebout(this);
```

et à la fin de `nouvelArret()` :

```java
  if (numeroArret == destination()) {
    bus.demanderSortie(this);
  } else if (estAssis()) {
    bus.demanderChangerEnDebout(this);
  } else {
    bus.demanderChangerEnAssis(this);
  }
```

Question : « Comment factoriser ce code commun obligatoire dans la classe de base ? »

On voit que dans les deux classes, seules une ou deux lignes changent, tout le reste est recopié. Ce reste doit en plus être présent dans chaque sous-classe, sinon les vérifications de la partie 4 disparaissent. On le place dans `monterDans()` et `nouvelArret()` de la classe de base, qui ne sont plus abstraites, et on isole la partie variable dans deux nouvelles méthodes appelées par ce code commun :

```java
public final void monterDans(Transport t) throws UsagerInvalideException {
  // verifications du transport et de l'etat
  try {
    choixPlaceMontee((Bus) t);
  } catch (RuntimeException e) {
    // conversion en UsagerInvalideException
  }
}

public final void nouvelArret(Bus bus, int numeroArret) {
  // verifications des parametres et de l'etat
  if (numeroArret == destination) {
    bus.demanderSortie(this);
  } else {
    choixChangerPlace(bus, numeroArret);
  }
}
```

La sortie à destination fait partie du code commun : les trois caractères sortent à leur arrêt de destination. `choixChangerPlace()` n'est donc appelée que pour un arrêt strictement avant la destination, avec un passager assis ou debout.

Question : « Pourquoi déclarer abstraites `choixChangerPlace()` et `choixPlaceMontee()` ? »

Il n'existe pas de comportement par défaut qui aurait un sens dans la classe de base : un passager sans caractère n'existe pas. En les déclarant abstraites, le compilateur oblige chaque sous-classe à fournir leur code. Si on oublie l'une des deux, la sous-classe ne compile pas, sauf à être elle-même abstraite. Une méthode vide par défaut compilerait, mais un oubli donnerait un passager qui ne monte jamais dans le bus, et l'erreur ne se verrait qu'aux tests. Ces méthodes abstraites rendent aussi la classe abstraite, donc non instanciable.

Question : « Ces deux méthodes sont-elles privées, publiques ou protégées ? »

Elles sont `protected` :

- `private` est impossible : une méthode privée n'est pas héritée, donc ne peut pas être redéfinie. Le compilateur refuse la combinaison (`illegal combination of modifiers: abstract and private`) ;
- `public` en ferait une partie du service offert par l'objet, alors qu'elles ne sont qu'un détail de réalisation. Appelées directement, elles contourneraient les vérifications et la conversion des exceptions faites par `monterDans()` et `nouvelArret()` ;
- `protected` indique qu'elles sont destinées aux sous-classes.

Comme pour `destination()`, `protected` donne aussi l'accès au paquetage `tec`. C'est ce qui permet aux classes de test de les appeler directement (section 2.3). Les sous-classes les redéfinissent en `protected`, car on ne peut pas réduire la visibilité d'une méthode redéfinie.

Comportement des trois caractères, réalisé dans les méthodes socles :

| Caractère | `choixPlaceMontee(Bus b)` | `choixChangerPlace(Bus b, int arret)` |
|---|---|---|
| `PassagerStandard` | place assise, sinon place debout | si `arret == destination() - 1` et assis : demande à être debout |
| `PassagerStresse` | place assise seulement | si `destination() - arret <= 3` et assis : demande à être debout |
| `PassagerLunatique` | place debout seulement | assis : demande à être debout, debout : demande à être assis |

Pour le passager stressé, « à partir de trois arrêts de sa destination » a été compris comme les arrêts `destination - 3`, `destination - 2` et `destination - 1`. Si le bus refuse la place debout, la demande est refaite à l'arrêt suivant. Le passager lunatique demande à changer à chaque arrêt intermédiaire, même si sa demande précédente a été refusée.

Le comportement standard a été précisé par le sujet : au dernier arrêt avant sa destination, s'il est assis, il se met debout. C'est un changement par rapport à la partie 4. En relançant l'ancien `PassagerStandardTest` sur le nouveau code, un seul test échoue, `testNouvelArretAvantDestination`, qui vérifiait qu'à l'arrêt 4 (destination 5) le passager n'envoyait aucun message au bus. Ce test a été remplacé (section 2.3).

Remarque : `monterDans()` et `nouvelArret()` sont des patrons de méthode (« template method »), `choixPlaceMontee()` et `choixChangerPlace()` des méthodes socles (« hook method »). La classe de base fixe l'algorithme, les sous-classes ne fournissent que les étapes variables.

Question : « Pourquoi faut-il mieux déclarer les autres méthodes de la classe `PassagerAbstrait` comme finales ? »

Ces méthodes contiennent le code commun dont dépend la cohérence du passager : les vérifications d'état dans les modificateurs, les vérifications de `nouvelArret()` et `monterDans()`, la sortie à destination, la conversion des exceptions. Si une sous-classe pouvait redéfinir `nouvelArret()`, elle pourrait oublier de sortir à la destination ; si elle redéfinissait `accepterSortie()`, l'état du passager et les jauges du bus pourraient ne plus correspondre. Avec `final`, le seul moyen de faire varier le comportement est de redéfinir les deux méthodes socles, c'est-à-dire le cadre fixé par la classe de base. Le compilateur le vérifie :

```
error: accepterSortie() in PassagerTricheur cannot override accepterSortie() in PassagerAbstrait
  overridden method is final
```

(essai fait avec une classe `PassagerTricheur` temporaire). Cela garantit aussi que les tests de `PassagerAbstraitTest` restent valables pour toutes les sous-classes, puisqu'elles ne peuvent pas changer le code testé. Les méthodes `nom()`, `estDehors()`, `estAssis()`, `estDebout()`, les trois modificateurs, `monterDans()`, `nouvelArret()`, `destination()` et `toString()` sont donc `final`.

Question : « Pourquoi faut-il mieux déclarer les classes `PassagerStandard`, `PassagerStresse` et `PassagerLunatique` comme finales ? »

Chaque classe représente un caractère complet. Si on pouvait hériter de `PassagerStandard` pour créer un nouveau caractère, on retrouverait les défauts de la troisième solution : une classe concrète utilisée comme base, et une sous-classe qui dépend d'un comportement que l'on peut changer (comme on vient de le faire pour le standard). Le point d'extension prévu est `PassagerAbstrait` et ses deux méthodes socles, `final` sur les classes concrètes l'impose. Le compilateur refuse alors `cannot inherit from final PassagerStandard`. Le comportement de chaque classe est aussi figé, ce qui rend ses tests fiables.

`FabriqueTec` reçoit deux nouvelles méthodes, `fairePassagerStresse(String, int)` et `fairePassagerLunatique(String, int)`, qui renvoient un `Usager`. Les trois classes de passager et `PassagerAbstrait` restent privées au paquetage, le client ne voit toujours que `Transport`, `Usager`, `FabriqueTec` et `UsagerInvalideException`. Le constructeur à un paramètre n'a été gardé que pour `PassagerStandard` : il ne peut pas être factorisé dans la classe de base, car le nom de la classe devrait être calculé avant l'appel à `super(...)`, où `this` n'est pas encore utilisable.

`Simple` a été modifié pour utiliser les trois caractères, dans un autobus de deux places assises et deux places debout. Kaylee est un passager standard (destination 5), Jayne un passager stressé (destination 6) et Inara un passager lunatique (destination 5). Le résultat est placé en commentaire à la fin du fichier. On y voit Jayne se lever à l'arrêt 3, Kaylee se lever à l'arrêt 4, et Inara monter debout à l'arrêt 2, s'asseoir à l'arrêt 3, puis rester assise à l'arrêt 4 car il n'y a plus de place debout.

### 2.3 Factoriser les tests

`PassagerAbstraitTest` a d'abord été créée vide et abstraite, et `PassagerStandardTest` en hérite. L'exécution de `PassagerStandardTest` donne 12 tests. Après avoir déplacé dans `PassagerAbstraitTest` les tests valables pour tous les caractères, `PassagerStandardTest` donne toujours 12 tests.

Question : « Pourquoi doit-il y avoir toujours le même nombre de tests ? »

JUnit exécute sur une classe de test toutes ses méthodes `@Test`, y compris celles héritées. La classe abstraite ne peut pas être instanciée, elle n'est donc pas exécutée seule. Déplacer une méthode de test dans la classe parente ne la supprime pas, elle est toujours exécutée sur `PassagerStandardTest`. Le nombre de tests est donc un contrôle simple du remaniement : s'il baisse, un test a été perdu (par exemple une annotation `@Test` oubliée), s'il augmente, un test a été dupliqué.

Ensuite, les tests de `PassagerAbstraitTest` créaient toujours un `PassagerStandard`. Une classe `PassagerStresseTest` qui en hériterait testerait encore le passager standard. On ajoute donc dans `PassagerAbstraitTest` :

```java
abstract protected PassagerAbstrait creerPassager(String nom, int destination);
```

et chaque `new PassagerStandard(...)` y est remplacé par `creerPassager(...)`. Chaque classe de test fille redéfinit cette méthode, par exemple dans `PassagerStresseTest` :

```java
@Override
protected PassagerAbstrait creerPassager(String nom, int destination) {
  return new PassagerStresse(nom, destination);
}
```

`creerPassager()` est une méthode de fabrication (« factory method ») : la classe abstraite décide quand créer un passager, la sous-classe décide de quelle classe.

Question : « Pourquoi prendre comme type de retour `PassagerAbstrait` et non pas `Passager` ou `Usager` ? »

Les tests utilisent les méthodes des deux interfaces : `nom()`, `estDehors()`, `accepterPlaceAssise()`, `nouvelArret()` viennent de `Passager`, `monterDans()` vient de `Usager`. Avec `Passager`, `monterDans()` ne serait pas accessible ; avec `Usager`, il ne resterait que `nom()` et `monterDans()`. Il faudrait transtyper dans chaque test. `PassagerAbstrait` est le seul type qui réunit les deux interfaces. C'est aussi exactement la classe dont `PassagerAbstraitTest` vérifie le code : le type de retour empêche une sous-classe de test de renvoyer un objet qui réalise les interfaces sans hériter de ce code, comme `FauxPassager`.

Les tests sur les exceptions de `PassagerStandardExceptionTest` testent tous du code qui se trouve maintenant dans `PassagerAbstrait` (constructeur, modificateurs, vérifications de `monterDans()` et `nouvelArret()`). Ils ont été déplacés dans `PassagerAbstraitTest`, avec `creerPassager()`, et la classe `PassagerStandardExceptionTest` a été supprimée. Le seul cas propre au standard, l'appel `new PassagerStandard(-2)` du constructeur à un paramètre, a été placé dans `testConstructeurUnParametre`. À ce stade `PassagerStandardTest` exécute 12 + 10 = 22 tests, autant que les deux anciennes classes réunies, et ils passent tous.

Les tests de `PassagerStandardTest` qui vérifiaient le caractère ont ensuite été réécrits pour appeler directement `choixPlaceMontee()` et `choixChangerPlace()` au lieu de `monterDans()` et `nouvelArret()`. Ainsi `PassagerAbstraitTest` vérifie le code de `PassagerAbstrait` et `PassagerStandardTest` celui de `PassagerStandard`. Ces appels sont possibles parce que les classes de test sont dans le paquetage `tec` et que `protected` y donne accès.

Adaptation des assertions :

Les tests de la classe abstraite doivent être valables quel que soit le caractère. Pour la montée, la demande faite au bus n'est pas la même selon le caractère, donc la valeur exacte de `message` n'est pas connue. Les tests `testMonterDansBusVide`, `testMonterDansBusPlein` et `testMonterDansBusEnErreur` vérifient seulement qu'une demande a été faite, avec `assertNotEquals("???", bus.message)`, et un état valable pour tous : dans un bus vide le passager n'est plus dehors (il peut être assis ou debout), dans un bus plein il reste dehors. Le test de la valeur exacte de `message` est fait dans les classes filles.

L'ancien `testNouvelArretAvantDestination` n'était plus vrai pour tous les caractères. Il est remplacé dans la classe abstraite par `testNouvelArretAvantDestinationBusPlein` : avec un `FauxBusPlein`, toute demande de changement est refusée, donc le passager garde sa place à chaque arrêt avant la destination, quel que soit son caractère. La sortie à destination (`testNouvelArretDestination`) est commune et garde l'égalité exacte `":demanderSortie:"`.

Les tests propres à chaque caractère vérifient avec les faux bus (`FauxBusVide`, `FauxBusAssis`, `FauxBusDebout`, `FauxBusPlein`) :

- pour `PassagerStandard` : les quatre cas de montée, aucune demande avant le dernier arrêt, la demande de passer debout au dernier arrêt, aucune demande s'il est déjà debout ;
- pour `PassagerStresse` : une seule demande de place assise à la montée (il reste dehors dans un bus où il ne reste que des places debout), aucune demande à quatre arrêts de la destination, la demande de passer debout à trois arrêts, aucune demande s'il est déjà debout, et une nouvelle demande à l'arrêt suivant après un refus ;
- pour `PassagerLunatique` : une seule demande de place debout à la montée (il reste dehors dans un bus où il ne reste que des places assises), le changement d'assis vers debout et de debout vers assis, une demande refusée faute de place, et une suite d'arrêts où il alterne avant de sortir à sa destination.

Chaque classe fille a aussi ses propres tests d'exceptions avec `FauxBusErreur` : à la montée, l'exception est convertie en `UsagerInvalideException` et `message` contient la demande propre au caractère ; à un arrêt intermédiaire, l'exception levée par le bus lors d'une demande de changement remonte par `nouvelArret()` et l'état du passager ne change pas.

Nombre de tests exécutés :

| Classe de test | Tests |
|---|---|
| `PassagerStandardTest` | 28 (19 hérités + 9) |
| `PassagerStresseTest` | 28 (19 hérités + 9) |
| `PassagerLunatiqueTest` | 28 (19 hérités + 9) |
| `AutobusTest` | 16 |
| `AutobusExceptionTest` | 8 |
| `JaugeNaturelTest` | 5 |
| `EtatPassagerTest` | 4 |
| Total | 117 |

Les 19 tests de `PassagerAbstraitTest` sont exécutés trois fois, une fois par caractère, sans être écrits trois fois.

Les commentaires des faussaires `FauxBus*` et `FauxTransport` ont été mis à jour, ils ne sont plus utilisés seulement par `PassagerStandardTest`.

## 3. Nouvelle architecture

Le script est dans `uml/classes-tec.puml`. Le rendu s'obtient avec `java -jar plantuml.jar uml/classes-tec.puml`.

Par rapport à la partie 4, `PassagerAbstrait` apparaît comme classe abstraite qui réalise `Usager` et `Passager`. Elle contient les attributs privés `nom`, `destination` et `etat`, la composition avec `EtatPassager`, les méthodes marquées `{final}`, la méthode protégée `destination()` et les deux méthodes socles abstraites et protégées. `PassagerStandard`, `PassagerStresse` et `PassagerLunatique` en héritent, portent le stéréotype « final » et ne déclarent que leurs constructeurs et les deux méthodes socles. Les liens de réalisation des interfaces partent maintenant de `PassagerAbstrait` et non plus de `PassagerStandard`. `FabriqueTec` a deux méthodes de plus et crée les trois caractères.

Côté tests, `PassagerAbstraitTest` est abstraite avec la méthode de fabrication `creerPassager()`, et les trois classes de test des passagers en héritent. `PassagerStandardExceptionTest` a disparu. Des notes rappellent le rôle des patrons de méthode, des méthodes socles et de la méthode de fabrication.

## Remarques

Le problème de duplication d'instances d'`EtatPassager` signalé en partie 4 n'est pas traité dans cette partie : chaque modificateur crée toujours une nouvelle instance.

Le transtypage `(Bus) t` existe toujours, mais il n'est plus écrit qu'une fois, dans `PassagerAbstrait.monterDans()`. Les méthodes socles reçoivent directement un `Bus`.

Chaque nouveau caractère demande toujours une méthode de plus dans `FabriqueTec`, mais c'est la seule modification du code existant qu'il impose.
