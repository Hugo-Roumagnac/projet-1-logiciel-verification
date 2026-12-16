package tec;

/**
 * Faux bus constant utilise par les tests des passagers.
 * Il simule un bus plein : aucune place libre.
 * <p>
 * La variable message contient le nom de la derniere methode appelee par
 * le passager. Une demande acceptee declenche le modificateur du passager.
 */
class FauxBusPlein implements Bus, Transport {
  String message = "???";

  public boolean aPlaceAssise() {
    return false;
  }

  public boolean aPlaceDebout() {
    return false;
  }

  public void demanderPlaceAssise(Passager p) {
    message = ":demanderPlaceAssise:";
  }

  public void demanderPlaceDebout(Passager p) {
    message = ":demanderPlaceDebout:";
  }

  public void demanderChangerEnDebout(Passager p) {
    message = ":demanderChangerEnDebout:";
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
