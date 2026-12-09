package tec;

/**
 * Faussaire de la partie 4 utilise par AutobusExceptionTest.
 * Comme FauxPassager, mais nouvelArret() leve une exception non controlee,
 * comme le ferait un passager qui a depasse sa destination.
 */
class FauxPassagerErreur extends FauxPassager {
  @Override
  public void nouvelArret(Bus bus, int numeroArret) {
    message = ":nouvelArret " + numeroArret + ":";
    throw new IllegalStateException("faux passager en erreur");
  }
}
