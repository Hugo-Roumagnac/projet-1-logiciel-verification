package tec;

/**
 * Passager stresse : a la montee il demande seulement une place assise
 * (il reste dehors si elle est refusee). A partir de trois arrets de sa
 * destination, s'il est assis, il demande une place debout.
 */
final class PassagerStresse extends PassagerAbstrait {

  /**
   * @param nom nom du passager (non null, non vide)
   * @param destination arret de destination (strictement positif)
   * @throws IllegalArgumentException si un parametre est invalide
   */
  public PassagerStresse(String nom, int destination) {
    super(nom, destination);
  }

  @Override
  protected void choixPlaceMontee(Bus b) {
    b.demanderPlaceAssise(this);
  }

  /**
   * Si le bus refuse, la demande est refaite aux arrets suivants.
   */
  @Override
  protected void choixChangerPlace(Bus b, int arret) {
    if (destination() - arret <= 3 && estAssis()) {
      b.demanderChangerEnDebout(this);
    }
  }
}
