/* Si aucun paquetage n'est defini, la classe appartient au paquetage anonyme.
   Le nom du repertoire n'est pas impose */

/*
 * L'instruction import evite de specifier a chaque fois le nom
 * complet de la classe (par exemple tec.Usager).
 * La classe (ou l'interface) peut etre designee simplement par son nom
 * (ici Usager).
 */
import tec.Usager;
import tec.Transport;
import tec.UsagerInvalideException;
import tec.FabriqueTec;

/*
 * Exemple de programme principal avec un Autobus et les trois caracteres
 * de passager. Les instances sont obtenues par la fabrique FabriqueTec.
 * Partie 5 : Jayne est un passager stresse et Inara un passager lunatique.
 */
class Simple {

  static private void deboguerEtat (Transport t, Usager[] usagers) {
    System.out.println(t);
    for (Usager u : usagers) {
      System.out.println(u);
    }
  }

  static public void main (String[] args) throws UsagerInvalideException {
    Transport serenity = FabriqueTec.faireAutobus(2, 2);

    Usager kaylee = FabriqueTec.fairePassagerStandard("Kaylee", 5);
    Usager jayne = FabriqueTec.fairePassagerStresse("Jayne", 6);
    Usager inara = FabriqueTec.fairePassagerLunatique("Inara", 5);
    Usager[] usagers = {kaylee, jayne, inara};

    serenity.allerArretSuivant();
    kaylee.monterDans(serenity);
    jayne.monterDans(serenity);
    deboguerEtat(serenity, usagers);

    serenity.allerArretSuivant();
    inara.monterDans(serenity);
    deboguerEtat(serenity, usagers);

    for (int i = 3; i <= 6; i++) {
      serenity.allerArretSuivant();
      deboguerEtat(serenity, usagers);
    }
  }
}

/* Resultat de l'execution.
[arret:1, assis:2, debout:0]
Kaylee assis
Jayne assis
Inara dehors
[arret:2, assis:2, debout:1]
Kaylee assis
Jayne assis
Inara debout
[arret:3, assis:2, debout:1]
Kaylee assis
Jayne debout
Inara assis
[arret:4, assis:1, debout:2]
Kaylee debout
Jayne debout
Inara assis
[arret:5, assis:0, debout:1]
Kaylee dehors
Jayne debout
Inara dehors
[arret:6, assis:0, debout:0]
Kaylee dehors
Jayne dehors
Inara dehors
*/
