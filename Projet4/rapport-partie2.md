# Partie 2 : Transports En Commun, première itération

Ce rapport répond aux questions du sujet de la partie 2. Le code correspondant se trouve sur la branche `partie2-final` du dépôt (dossier `Projet2`).

## 2.3 Dépendances entre classes

Question : « Quelles méthodes de la classe Autobus sont utilisées dans le code de cette méthode ? » (méthode `monterDans()` de `PassagerStandard`)

`demanderPlaceAssise()` et `demanderPlaceDebout()`. Le passager demande d'abord une place assise. S'il est encore dehors après cette demande, c'est qu'elle a été refusée, et il demande alors une place debout :

```java
Bus b = (Bus) t;
b.demanderPlaceAssise(this);
if (estDehors()) {
  b.demanderPlaceDebout(this);
}
```

`PassagerStandard` ne connaît pas directement la classe `Autobus` : il passe par l'interface `Bus`, après conversion du `Transport` reçu en paramètre.

Question : « La méthode demanderPlaceAssise() de la classe Autobus utilise quelle méthode ? »

Elle utilise `aPlaceAssise()` d'`Autobus` pour savoir s'il reste une place. Si la demande est acceptée, elle appelle `accepterPlaceAssise()` sur le passager, ce qui change son état. C'est le schéma demander/accepter décrit par le sujet : le passager demande, le bus décide et déclenche lui-même le modificateur du passager.

```java
public void demanderPlaceAssise(Passager p) {
  if (aPlaceAssise()) {
    jaugeAssis.incrementer();
    ajouter(p);
    p.accepterPlaceAssise();
  }
}
```

On retrouve la même dépendance dans le diagramme de séquence de `allerArretSuivant()`. Le bus appelle `nouvelArret()` sur chaque passager. À son arrêt de destination, le passager appelle `demanderSortie()` sur le bus, qui appelle à son tour `accepterSortie()` sur le passager.

Cette dépendance est symétrique : `Autobus` a besoin d'un passager pour être testé, et `PassagerStandard` a besoin d'un bus. Comme les deux classes sont développées en parallèle, chaque classe de test utilise un faux objet à la place de l'autre classe (un faux passager dans `AutobusTest`, un faux bus dans `PassagerStandardTest`).

## 3. Première itération

- Les fichiers fournis dans `tec-source.zip` (interfaces `Usager`, `Transport`, `Bus`, `Passager` et l'exception `UsagerInvalideException`) compilent.
- `EtatPassager`, `JaugeNaturel` et leurs tests ont été copiés dans le paquetage `tec` comme classes privées au paquetage (sans le mot-clé `public`).
- `PassagerStandard` réalise `Usager` et `Passager`, `Autobus` réalise `Transport` et `Bus`. Les deux classes sont publiques pour pouvoir être instanciées par `Simple`, qui est en dehors du paquetage.
- La javadoc des deux classes a été ajoutée, et le diagramme de classes est dans `uml/classes-tec.puml` (rendu dans `uml/classes-tec.png`).
- `Simple` compile et s'exécute, et les tests de `EtatPassager` et `JaugeNaturel` passent toujours.
