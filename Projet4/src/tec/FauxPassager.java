package tec;

/**
 * Faux passager utilise par AutobusTest a la place de PassagerStandard.
 * <p>
 * L'etat est fixe directement par le test via la variable status : les
 * modificateurs ne le changent pas, ils memorisent seulement dans message
 * le nom de la derniere methode appelee par le bus.
 */
class FauxPassager implements Passager, Usager {
  static final byte DEHORS = 0;
  static final byte ASSIS  = 1;
  static final byte DEBOUT = 2;
  byte status = DEHORS;

  String message = "???";

  public String nom() {
    return null;
  }

  public boolean estDehors() {
    return status == DEHORS;
  }

  public boolean estAssis() {
    return status == ASSIS;
  }

  public boolean estDebout() {
    return status == DEBOUT;
  }

  public void accepterSortie() {
    message = ":accepterSortie:";
  }

  public void accepterPlaceAssise() {
    message = ":accepterPlaceAssise:";
  }

  public void accepterPlaceDebout() {
    message = ":accepterPlaceDebout:";
  }

  public void nouvelArret(Bus bus, int numeroArret) {
    message = ":nouvelArret " + numeroArret + ":";
  }

  public void monterDans(Transport t) {
  }
}
