package tec;

/**
 * Faussaire de la partie 4 utilise par PassagerAbstraitTest et ses
 * sous-classes.
 * Il simule un bus qui refuse toute demande avec une exception non
 * controlee. La variable message contient le nom de la derniere methode
 * appelee par le passager.
 */
class FauxBusErreur implements Bus, Transport {
  String message = "???";

  public boolean aPlaceAssise() {
    return true;
  }

  public boolean aPlaceDebout() {
    return true;
  }

  public void demanderPlaceAssise(Passager p) {
    message = ":demanderPlaceAssise:";
    throw new IllegalStateException("faux bus en erreur");
  }

  public void demanderPlaceDebout(Passager p) {
    message = ":demanderPlaceDebout:";
    throw new IllegalStateException("faux bus en erreur");
  }

  public void demanderChangerEnDebout(Passager p) {
    message = ":demanderChangerEnDebout:";
    throw new IllegalStateException("faux bus en erreur");
  }

  public void demanderChangerEnAssis(Passager p) {
    message = ":demanderChangerEnAssis:";
    throw new IllegalStateException("faux bus en erreur");
  }

  public void demanderSortie(Passager p) {
    message = ":demanderSortie:";
    throw new IllegalStateException("faux bus en erreur");
  }

  public void allerArretSuivant() {
  }
}
