package tec;

/**
 * Faux bus constant utilise par les tests des passagers.
 * Il simule un bus ou il ne reste que des places assises.
 * <p>
 * La variable message contient le nom de la derniere methode appelee par
 * le passager. Une demande acceptee declenche le modificateur du passager.
 */
class FauxBusAssis implements Bus, Transport {
  String message = "???";

  public boolean aPlaceAssise() {
    return true;
  }

  public boolean aPlaceDebout() {
    return false;
  }

  public void demanderPlaceAssise(Passager p) {
    message = ":demanderPlaceAssise:";
    p.accepterPlaceAssise();
  }

  public void demanderPlaceDebout(Passager p) {
    message = ":demanderPlaceDebout:";
  }

  public void demanderChangerEnDebout(Passager p) {
    message = ":demanderChangerEnDebout:";
  }

  public void demanderChangerEnAssis(Passager p) {
    message = ":demanderChangerEnAssis:";
    p.accepterPlaceAssise();
  }

  public void demanderSortie(Passager p) {
    message = ":demanderSortie:";
    p.accepterSortie();
  }

  public void allerArretSuivant() {
  }
}
