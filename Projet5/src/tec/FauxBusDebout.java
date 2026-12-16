package tec;

/**
 * Faux bus constant utilise par les tests des passagers.
 * Il simule un bus ou il ne reste que des places debout.
 * <p>
 * La variable message contient le nom de la derniere methode appelee par
 * le passager. Une demande acceptee declenche le modificateur du passager.
 */
class FauxBusDebout implements Bus, Transport {
  String message = "???";

  public boolean aPlaceAssise() {
    return false;
  }

  public boolean aPlaceDebout() {
    return true;
  }

  public void demanderPlaceAssise(Passager p) {
    message = ":demanderPlaceAssise:";
  }

  public void demanderPlaceDebout(Passager p) {
    message = ":demanderPlaceDebout:";
    p.accepterPlaceDebout();
  }

  public void demanderChangerEnDebout(Passager p) {
    message = ":demanderChangerEnDebout:";
    p.accepterPlaceDebout();
  }

  public void demanderChangerEnAssis(Passager p) {
    message = ":demanderChangerEnAssis:";
  }

  public void demanderSortie(Passager p) {
    message = ":demanderSortie:";
    p.accepterSortie();
  }

  public void allerArretSuivant() {
  }
}
