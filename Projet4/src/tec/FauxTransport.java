package tec;

/**
 * Faussaire de la partie 4 utilise par PassagerStandardExceptionTest.
 * Il realise seulement Transport, pas Bus : le transtypage (Bus) fait dans
 * PassagerStandard.monterDans() echoue avec une ClassCastException.
 */
class FauxTransport implements Transport {
  public void allerArretSuivant() {
  }
}
