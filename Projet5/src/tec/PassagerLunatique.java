package tec;

/**
 * Passager lunatique : a la montee il demande seulement une place debout
 * (il reste dehors si elle est refusee). A chaque arret avant sa
 * destination, il demande a changer de place : debout s'il est assis,
 * assis s'il est debout.
 */
final class PassagerLunatique extends PassagerAbstrait {

  /**
   * @param nom nom du passager (non null, non vide)
   * @param destination arret de destination (strictement positif)
   * @throws IllegalArgumentException si un parametre est invalide
   */
  public PassagerLunatique(String nom, int destination) {
    super(nom, destination);
  }

  @Override
  protected void choixPlaceMontee(Bus b) {
    b.demanderPlaceDebout(this);
  }

  @Override
  protected void choixChangerPlace(Bus b, int arret) {
    if (estAssis()) {
      b.demanderChangerEnDebout(this);
    } else {
      b.demanderChangerEnAssis(this);
    }
  }
}
