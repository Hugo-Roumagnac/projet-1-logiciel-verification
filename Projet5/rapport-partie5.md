# Partie 5 : héritage et factorisation

Dans cette partie, on reprend le code de la partie 4. Le code commun aux passagers est mis dans une classe abstraite `PassagerAbstrait`. `PassagerStandard` hérite de cette classe et on ajoute deux nouveaux caractères : `PassagerStresse` et `PassagerLunatique`. Les tests sont factorisés de la même manière avec une classe abstraite `PassagerAbstraitTest`.

Compilation et exécution depuis le répertoire `Projet5` :

```
javac -encoding UTF-8 -d out -cp lib/junit-platform-console-standalone-6.1.3.jar src/tec/*.java src/Simple.java
java -cp out Simple
java -jar lib/junit-platform-console-standalone-6.1.3.jar execute -cp out --select-package tec
```

Les 117 tests passent.

## 1. Nouvelle architecture

On cherche à éviter la duplication de code et à pouvoir ajouter un caractère sans modifier le code existant.

### 1.1 Première solution : une seule classe

Il n'y a pas de duplication de code. Par contre, pour ajouter un caractère, il faut modifier `PassagerStandard` : ajouter une valeur pour la variable et un cas dans `monterDans()` et `nouvelArret()`. On risque donc de casser ce qui marchait déjà, et la classe devient de plus en plus longue.

### 1.2 Deuxième solution : relation type/sous-type

Le code existant n'est pas modifié, on ajoute seulement une nouvelle classe. Mais presque tout est recopié dans chaque classe : les attributs, le constructeur, les accesseurs, les modificateurs, `toString()` et une grande partie de `monterDans()` et `nouvelArret()`. Une correction doit alors être faite dans chaque classe.

### 1.3 Troisième solution : héritage

Les sous-classes réutilisent le code de `PassagerStandard` et un nouveau caractère correspond à une nouvelle classe. Par contre, un passager stressé n'est pas un passager standard, et si on modifie le comportement standard, cela modifie aussi les sous-classes.

Il reste du code dupliqué dans les redéfinitions de `monterDans()` et `nouvelArret()` : les vérifications, le transtypage `(Bus) t`, la conversion en `UsagerInvalideException` et la sortie à destination. Il faut aussi que la destination soit accessible dans les sous-classes.

On utilise donc une classe de base abstraite `PassagerAbstrait` qui contient le code commun. Les trois caractères héritent de cette classe. Le diagramme de classes est présenté en partie 3.

## 2. Réalisation

### 2.1 Une classe de base abstraite

On a copié `PassagerStandard` pour créer `PassagerAbstrait`, déclaré la classe abstraite, puis déclaré `monterDans()` et `nouvelArret()` abstraites. `PassagerStandard` hérite ensuite de `PassagerAbstrait` et ne garde que ces deux méthodes.

L'attribut `destination` est privé, donc il n'est pas accessible dans la sous-classe (erreur `destination has private access in PassagerAbstrait`). On peut le déclarer `protected` ou ajouter une méthode qui renvoie sa valeur. La méthode est préférable quand la sous-classe a seulement besoin de lire la valeur, car l'attribut reste caché. Nous avons ajouté une méthode `protected` :

```java
protected final int destination() {
  return destination;
}
```

Après cette étape, les 22 tests de la partie 4 passent toujours.

Le constructeur de `PassagerStandard` doit appeler `super(nom, destination)` car les attributs sont privés dans `PassagerAbstrait` : seul le constructeur de la classe de base peut les initialiser. Si le corps du constructeur est vide, Java ajoute un appel `super()` sans paramètre. Comme `PassagerAbstrait` n'a pas de constructeur sans paramètre, on obtient l'erreur :

```
error: constructor PassagerAbstrait in class PassagerAbstrait cannot be applied to given types;
  required: String,int
  found:    no arguments
```

### 2.2 Définir ce qu'il faut paramétrer

Pour le passager stressé, les deux méthodes s'écrivent ainsi avant la factorisation :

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
  // memes verifications que pour PassagerStandard
  if (numeroArret == destination()) {
    bus.demanderSortie(this);
  } else if (destination() - numeroArret <= 3 && estAssis()) {
    bus.demanderChangerEnDebout(this);
  }
}
```

Pour le passager lunatique, le code est le même sauf à deux endroits : à la montée, il appelle `demanderPlaceDebout(this)`, et à chaque arrêt, il demande à passer debout s'il est assis, ou assis s'il est debout.

Seules quelques lignes changent selon le caractère. Le code commun est donc placé dans `monterDans()` et `nouvelArret()` de la classe de base, et la partie qui change est mise dans deux méthodes appelées par ces méthodes :

```java
public final void monterDans(Transport t) throws UsagerInvalideException {
  // verifications
  try {
    choixPlaceMontee((Bus) t);
  } catch (RuntimeException e) {
    // conversion en UsagerInvalideException
  }
}

public final void nouvelArret(Bus bus, int numeroArret) {
  // verifications
  if (numeroArret == destination) {
    bus.demanderSortie(this);
  } else {
    choixChangerPlace(bus, numeroArret);
  }
}
```

Les méthodes `choixPlaceMontee()` et `choixChangerPlace()` sont abstraites car il n'y a pas de comportement par défaut : chaque caractère doit donner sa propre version. Elles sont `protected`. Une méthode abstraite ne peut pas être privée, et si elles étaient publiques, on pourrait les appeler directement sans passer par les vérifications.

Comportement des trois caractères :

| Caractère | À la montée | Aux arrêts |
|---|---|---|
| Standard | place assise, sinon debout | debout au dernier arrêt avant la destination |
| Stressé | place assise seulement | debout à partir de 3 arrêts de la destination |
| Lunatique | place debout seulement | change de place à chaque arrêt |

`monterDans()` et `nouvelArret()` sont des patrons de méthode, et `choixPlaceMontee()` et `choixChangerPlace()` sont des méthodes socles.

Les autres méthodes de `PassagerAbstrait` sont déclarées `final` pour qu'une sous-classe ne puisse pas modifier le code commun, par exemple supprimer une vérification ou oublier la sortie à destination. Les trois classes de passager sont aussi `final` : un nouveau caractère doit hériter de `PassagerAbstrait` et non d'un autre caractère.

Le nouveau comportement du passager standard fait échouer un ancien test, `testNouvelArretAvantDestination`, qui a été remplacé. `FabriqueTec` contient deux nouvelles méthodes pour créer les passagers stressés et lunatiques. `Simple` utilise les trois caractères et le résultat de l'exécution est en commentaire à la fin du fichier.

### 2.3 Factoriser les tests

On a d'abord fait hériter `PassagerStandardTest` d'une classe abstraite vide, puis on a déplacé les tests communs dans `PassagerAbstraitTest`. Le nombre de tests reste le même (12), car JUnit exécute aussi les tests hérités. Cela permet de vérifier qu'aucun test n'a été perdu.

Pour que les tests communs ne créent plus seulement des passagers standards, on ajoute une méthode de fabrication redéfinie dans chaque classe de test :

```java
abstract protected PassagerAbstrait creerPassager(String nom, int destination);
```

Le type de retour est `PassagerAbstrait` car les tests utilisent des méthodes de `Passager` et de `Usager`. Avec une seule interface, il faudrait faire des transtypages.

Les tests de `PassagerStandardExceptionTest` ont aussi été déplacés dans `PassagerAbstraitTest`, car ils testent du code de la classe de base. Les tests propres à chaque caractère appellent directement `choixPlaceMontee()` et `choixChangerPlace()`.

Dans les tests communs, on ne connaît pas toujours la demande exacte faite au bus, car elle dépend du caractère. On vérifie donc que `message` est différent de `"???"`. Les valeurs exactes sont testées dans les classes filles.

| Classe de test | Nombre de tests |
|---|---|
| PassagerStandardTest | 28 (19 hérités + 9) |
| PassagerStresseTest | 28 (19 hérités + 9) |
| PassagerLunatiqueTest | 28 (19 hérités + 9) |
| AutobusTest | 16 |
| AutobusExceptionTest | 8 |
| JaugeNaturelTest | 5 |
| EtatPassagerTest | 4 |
| Total | 117 |

## 3. Diagramme de classes

Le diagramme est dans `uml/classes-tec.puml`. `PassagerAbstrait` réalise les interfaces `Usager` et `Passager`. Les classes `PassagerStandard`, `PassagerStresse` et `PassagerLunatique` héritent de `PassagerAbstrait`. Pour les tests, `PassagerStandardTest`, `PassagerStresseTest` et `PassagerLunatiqueTest` héritent de `PassagerAbstraitTest`.

## Remarques

Le problème des nouvelles instances d'`EtatPassager` à chaque changement d'état n'a pas été traité dans cette partie.

Pour ajouter un nouveau caractère, il suffit de créer une classe qui hérite de `PassagerAbstrait` et d'ajouter une méthode dans `FabriqueTec`.
