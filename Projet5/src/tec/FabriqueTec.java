package tec;

/**
 * Fabrique publique du paquetage tec.
 * Autobus et les classes de passager ne sont pas publiques : le client les
 * cree ici et ne les voit que comme des Transport et des Usager.
 */
public class FabriqueTec {

  /**
   * @param nbAssis nombre de places assises
   * @param nbDebout nombre de places debout
   * @return un autobus vu comme un Transport
   * @throws IllegalArgumentException si un des parametres est negatif
   */
  public static Transport faireAutobus(int nbAssis, int nbDebout) {
    return new Autobus(nbAssis, nbDebout);
  }

  /**
   * @param nbPlace nombre de places assises et nombre de places debout
   * @return un autobus vu comme un Transport
   * @throws IllegalArgumentException si nbPlace est negatif
   */
  public static Transport faireAutobus(int nbPlace) {
    return new Autobus(nbPlace);
  }

  /**
   * @param nom nom du passager
   * @param destination arret de destination
   * @return un passager standard vu comme un Usager
   * @throws IllegalArgumentException si un des parametres est invalide
   */
  public static Usager fairePassagerStandard(String nom, int destination) {
    return new PassagerStandard(nom, destination);
  }

  /**
   * @param destination arret de destination
   * @return un passager standard nomme "PassagerStandard" + destination
   * @throws IllegalArgumentException si destination est invalide
   */
  public static Usager fairePassagerStandard(int destination) {
    return new PassagerStandard(destination);
  }

  /**
   * @param nom nom du passager
   * @param destination arret de destination
   * @return un passager stresse vu comme un Usager
   * @throws IllegalArgumentException si un des parametres est invalide
   */
  public static Usager fairePassagerStresse(String nom, int destination) {
    return new PassagerStresse(nom, destination);
  }

  /**
   * @param nom nom du passager
   * @param destination arret de destination
   * @return un passager lunatique vu comme un Usager
   * @throws IllegalArgumentException si un des parametres est invalide
   */
  public static Usager fairePassagerLunatique(String nom, int destination) {
    return new PassagerLunatique(nom, destination);
  }
}
