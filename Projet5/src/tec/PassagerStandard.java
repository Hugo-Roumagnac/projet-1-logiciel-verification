package tec;

/**
 * Passager qui prefere s'asseoir : a la montee il demande une place assise,
 * sinon une place debout. Au dernier arret avant sa destination, s'il est
 * assis, il demande a se mettre debout.
 */
final class PassagerStandard extends PassagerAbstrait {

  /**
   * @param nom nom du passager (non null, non vide)
   * @param destination arret de destination (strictement positif)
   * @throws IllegalArgumentException si un parametre est invalide
   */
  public PassagerStandard(String nom, int destination) {
    super(nom, destination);
  }

  /**
   * Le nom est "PassagerStandard" suivi de la destination.
   *
   * @param destination arret de destination (strictement positif)
   * @throws IllegalArgumentException si destination est invalide
   */
  public PassagerStandard(int destination) {
    this("PassagerStandard" + destination, destination);
  }

  @Override
  protected void choixPlaceMontee(Bus b) {
    b.demanderPlaceAssise(this);
    if (estDehors()) {
      b.demanderPlaceDebout(this);
    }
  }

  @Override
  protected void choixChangerPlace(Bus b, int arret) {
    if (arret == destination() - 1 && estAssis()) {
      b.demanderChangerEnDebout(this);
    }
  }
}
