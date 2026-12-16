package tec;

/**
 * Classe de base de tous les caracteres de passager.
 * <p>
 * Elle regroupe ce qui est commun : le nom, la destination, l'etat, les
 * modificateurs avec leurs verifications et l'affichage.
 * <p>
 * monterDans() et nouvelArret() sont des patrons de methode : elles font
 * les verifications communes, la sortie a destination, la conversion des
 * erreurs, puis appellent les methodes socles choixPlaceMontee() et
 * choixChangerPlace() qui donnent le caractere du passager.
 */
abstract class PassagerAbstrait implements Usager, Passager {
  private final String nom;
  private final int destination;
  private EtatPassager etat;

  /**
   * @param nom nom du passager (non null, non vide)
   * @param destination arret de destination (strictement positif)
   * @throws IllegalArgumentException si un parametre est invalide
   */
  protected PassagerAbstrait(String nom, int destination) {
    if (nom == null || nom.isEmpty()) {
      throw new IllegalArgumentException("nom du passager null ou vide");
    }
    if (destination <= 0) {
      throw new IllegalArgumentException("destination invalide : " + destination);
    }
    this.nom = nom;
    this.destination = destination;
    etat = new EtatPassager(EtatPassager.Etat.DEHORS);
  }

  /**
   * Arret de destination, utilise par les sous-classes pour choisir
   * leur place.
   */
  protected final int destination() {
    return destination;
  }

  public final String nom() {
    return nom;
  }

  public final boolean estDehors() {
    return etat.estExterieur();
  }

  public final boolean estAssis() {
    return etat.estAssis();
  }

  public final boolean estDebout() {
    return etat.estDebout();
  }

  /**
   * @throws IllegalStateException si le passager est deja dehors
   */
  public final void accepterSortie() {
    if (estDehors()) {
      throw new IllegalStateException(nom + " est deja dehors");
    }
    etat = new EtatPassager(EtatPassager.Etat.DEHORS);
  }

  /**
   * @throws IllegalStateException si le passager est deja assis
   */
  public final void accepterPlaceAssise() {
    if (estAssis()) {
      throw new IllegalStateException(nom + " est deja assis");
    }
    etat = new EtatPassager(EtatPassager.Etat.ASSIS);
  }

  /**
   * @throws IllegalStateException si le passager est deja debout
   */
  public final void accepterPlaceDebout() {
    if (estDebout()) {
      throw new IllegalStateException(nom + " est deja debout");
    }
    etat = new EtatPassager(EtatPassager.Etat.DEBOUT);
  }

  /**
   * Sort du bus a l'arret de destination, sinon laisse le caractere
   * choisir un changement de place (choixChangerPlace()).
   *
   * @throws IllegalArgumentException si bus est null ou numeroArret &lt;= 0
   * @throws IllegalStateException si le passager est dehors, ou si l'arret
   *         de destination est deja depasse
   */
  public final void nouvelArret(Bus bus, int numeroArret) {
    if (bus == null) {
      throw new IllegalArgumentException("bus null");
    }
    if (numeroArret <= 0) {
      throw new IllegalArgumentException("numero d'arret invalide : " + numeroArret);
    }
    if (estDehors()) {
      throw new IllegalStateException(nom + " est prevenu d'un arret alors qu'il est dehors");
    }
    if (numeroArret > destination) {
      throw new IllegalStateException(
          nom + " a depasse sa destination (" + destination + ") : arret " + numeroArret);
    }
    if (numeroArret == destination) {
      bus.demanderSortie(this);
    } else {
      choixChangerPlace(bus, numeroArret);
    }
  }

  /**
   * Verifie la demande puis laisse le caractere choisir sa place
   * (choixPlaceMontee()).
   *
   * @throws UsagerInvalideException si le transport n'est pas un bus, si le
   *         passager n'est pas dehors, ou si le bus refuse la demande avec
   *         une exception non controlee
   */
  public final void monterDans(Transport t) throws UsagerInvalideException {
    if (t == null) {
      throw new UsagerInvalideException(nom + " : transport null", this, t);
    }
    if (!estDehors()) {
      throw new UsagerInvalideException(nom + " n'est pas dehors", this, t);
    }
    try {
      choixPlaceMontee((Bus) t);
    } catch (RuntimeException e) {
      UsagerInvalideException erreur =
          new UsagerInvalideException(nom + " ne peut pas monter : " + e.getMessage(), this, t);
      // garde l'exception d'origine (type et pile d'appel) pour le debogage
      erreur.initCause(e);
      throw erreur;
    }
  }

  /**
   * Demandes faites au bus a la montee. Le passager est dehors.
   * Si toutes les demandes sont refusees, il reste dehors.
   *
   * @param b le bus dans lequel le passager veut monter (non null)
   */
  protected abstract void choixPlaceMontee(Bus b);

  /**
   * Demandes de changement de place faites a un arret qui n'est pas la
   * destination. Le passager est assis ou debout.
   *
   * @param b le bus dans lequel se trouve le passager (non null)
   * @param arret numero de l'arret, strictement inferieur a la destination
   */
  protected abstract void choixChangerPlace(Bus b, int arret);

  @Override
  public final String toString() {
    String s = nom + " ";
    if (estAssis()) {
      s = s + "assis";
    } else if (estDebout()) {
      s = s + "debout";
    } else {
      s = s + "dehors";
    }
    return s;
  }
}
