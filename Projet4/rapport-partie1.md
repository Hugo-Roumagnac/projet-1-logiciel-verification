# Partie 1 : EtatPassager et JaugeNaturel

Ce rapport répond aux questions du sujet de la partie 1. Le code correspondant se trouve sur la branche `partie1-final` du dépôt (dossier `Projet1`), dans les paquetages `jauge` et `EtatPassager`.

## 1. TDD : EtatPassager

Les tests de `EtatPassagerTest` ont été écrits dans l'ordre de la documentation : d'abord l'état après instanciation (`testEstExterieur`, `testEstAssis`, `testEstDebout`), puis `testEstInterieur`. Chaque test vérifie les trois accesseurs `estAssis()`, `estDebout()` et `estExterieur()` sur une instance créée avec une valeur de l'énumération `EtatPassager.Etat`. Après le passage des tests, les expressions booléennes de `EtatPassager` ont été simplifiées : chaque accesseur se limite à une comparaison avec `monEtat`, par exemple `return monEtat == Etat.DEHORS;`.

## 2. Nouvelles réalisations

Les cinq classes ont été créées par copier/coller de `JaugeNaturel` ou `EtatPassager`, puis modifiées test par test :

- `JaugeReel` stocke `min`, `max` et `valeur` en `float`, divisés par 1000. `incrementer()` et `decrementer()` ajoutent ou retirent `0.001f`.
- `JaugeNegatif` stocke les valeurs avec le signe inversé. Les comparaisons sont donc inversées (`estBleu()` teste `valeur >= min`) et `incrementer()` fait `valeur--`.
- `JaugeDistance` ne stocke que la distance à chaque vigie (`distanceMin = depart - min`, `distanceMax = max - depart`). La jauge est bleue si `distanceMin <= 0` et rouge si `distanceMax <= 0`.
- `EtatPassagerChaine` représente l'état par les chaînes `"assis"`, `"debout"` et `"dehors"`, comparées avec `equals`.
- `EtatPassagerMonter` ne représente que les passagers montés : un booléen indique s'il est assis, sinon il est debout, et `estExterieur()` renvoie toujours faux.

Les constructeurs des jauges gardent la même liste de paramètres que `JaugeNaturel` (`long min, long max, long depart`), pour limiter les modifications dans les tests.

## 3. Une seule classe de tests

Question : « Donner deux problèmes posés par ce copier/coller ? »

1. Le code des tests est dupliqué dans cinq classes presque identiques. Pour modifier ou ajouter un test, il faut le faire dans chaque copie, avec le risque d'en oublier une ou d'introduire une différence entre elles.
2. Chaque classe de test dépend directement du nom de la classe testée (type des variables et instanciation). On ne peut pas appliquer les mêmes tests à une nouvelle réalisation sans recopier et modifier une classe de test de plus.

### 3.1 Relation de type/sous-type

Question : « Donner les méthodes déclarées dans l'interface IJauge et celles déclarées dans l'interface IEtatPassager. »

- `IJauge` : `estBleu()`, `estVert()`, `estRouge()`, `incrementer()` et `decrementer()`.
- `IEtatPassager` : `estExterieur()`, `estAssis()`, `estDebout()` et `estInterieur()`.

`JaugeNaturel`, `JaugeNegatif`, `JaugeReel` et `JaugeDistance` réalisent `IJauge` (`implements IJauge`). `EtatPassager`, `EtatPassagerChaine` et `EtatPassagerMonter` réalisent `IEtatPassager`.

Question : « Que peut-on modifier dans cette classe de test ? »

Le type des variables. Dans `IJaugeTest` et `IEtatPassagerTest`, les attributs sont déclarés avec le type de l'interface (`private IJauge jaugeDansIntervalle;`) au lieu du nom de la classe. Grâce au polymorphisme, une variable de type `IJauge` accepte une instance de n'importe quelle classe qui réalise `IJauge`. Les instanciations, par contre, contiennent toujours le nom de la classe : il reste donc des lignes à modifier pour changer de réalisation.

### 3.2 Factoriser l'instanciation

Questions sur `creerJauge()` :

- Code factorisé : l'instanciation, c'est-à-dire `return new JaugeNaturel(min, max, depart);`. Pour tester une autre réalisation, on ne change que cette ligne (les autres sont en commentaire dans le code).
- Visibilité : privée. Elle ne sert qu'à l'intérieur de la classe de test.
- Type de retour : `IJauge`, le type de l'interface, pour que la méthode puisse renvoyer n'importe quelle réalisation.
- Paramètres : `long min, long max, long depart`, les mêmes que les constructeurs des jauges.

Questions sur `creerAssis()`, `creerDebout()` et `creerDehors()` :

- Code factorisé : l'instanciation d'un état précis, par exemple `return new EtatPassager(EtatPassager.Etat.ASSIS);` ou `return new EtatPassagerChaine("assis");` selon la réalisation testée.
- Visibilité : privées, pour la même raison.
- Type de retour : `IEtatPassager`.
- Paramètres : aucun. Le paramètre du constructeur change selon la réalisation (valeur de l'énumération, chaîne, booléen) : il est donc caché dans le corps de la méthode.

`EtatPassagerMonter` ne peut pas représenter l'état dehors, donc `creerDehors()` n'a pas de version pour cette classe. Elle garde sa propre classe de test, `EtatPassagerMonterTest`, qui ne teste que les états assis et debout.

Comme le dit le sujet, l'objectif n'est pas complètement atteint : pour tester une autre réalisation, il faut encore modifier le corps des méthodes `creer*()`.
