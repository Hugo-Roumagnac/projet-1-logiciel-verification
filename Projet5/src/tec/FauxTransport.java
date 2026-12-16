package tec;

/**
 * Faussaire de la partie 4 utilise par PassagerAbstraitTest et ses
 * sous-classes.
 * Il realise seulement Transport, pas Bus : le transtypage (Bus) fait dans
 * PassagerAbstrait.monterDans() echoue avec une ClassCastException.
 */
class FauxTransport implements Transport {
  public void allerArretSuivant() {
  }
}
