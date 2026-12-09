package tec;

/**
 * Passager qui cherche d'abord une place assise, sinon une place debout,
 * et qui sort a son arret de destination.
 * <p>
 * Partie 4 : la classe n'est plus publique (le client passe par FabriqueTec)
 * et les cas d'erreur levent une exception.
 */
class PassagerStandard implements Usager, Passager {
  private final String nom;
  private final int destination;
  private EtatPassager etat;

  /**
   * @param nom nom du passager (non null, non vide)
   * @param destination arret de destination (strictement positif)
   * @throws IllegalArgumentException si un parametre est invalide
   */
  public PassagerStandard(String nom, int destination) {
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
   * Le nom est "PassagerStandard" suivi de la destination.
   *
   * @param destination arret de destination (strictement positif)
   * @throws IllegalArgumentException si destination est invalide
   */
  public PassagerStandard(int destination) {
    this("PassagerStandard" + destination, destination);
  }

  public String nom() {
    return nom;
  }

  public boolean estDehors() {
    return etat.estExterieur();
  }

  public boolean estAssis() {
    return etat.estAssis();
  }

  public boolean estDebout() {
    return etat.estDebout();
  }

  /**
   * @throws IllegalStateException si le passager est deja dehors
   */
  public void accepterSortie() {
    if (estDehors()) {
      throw new IllegalStateException(nom + " est deja dehors");
    }
    etat = new EtatPassager(EtatPassager.Etat.DEHORS);
  }

  /**
   * @throws IllegalStateException si le passager est deja assis
   */
  public void accepterPlaceAssise() {
    if (estAssis()) {
      throw new IllegalStateException(nom + " est deja assis");
    }
    etat = new EtatPassager(EtatPassager.Etat.ASSIS);
  }

  /**
   * @throws IllegalStateException si le passager est deja debout
   */
  public void accepterPlaceDebout() {
    if (estDebout()) {
      throw new IllegalStateException(nom + " est deja debout");
    }
    etat = new EtatPassager(EtatPassager.Etat.DEBOUT);
  }

  /**
   * @throws IllegalArgumentException si bus est null ou numeroArret &lt;= 0
   * @throws IllegalStateException si le passager est dehors, ou si l'arret
   *         de destination est deja depasse
   */
  public void nouvelArret(Bus bus, int numeroArret) {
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
    }
  }

  /**
   * @throws UsagerInvalideException si le transport n'est pas un bus, si le
   *         passager n'est pas dehors, ou si le bus refuse la demande avec
   *         une exception non controlee
   */
  public void monterDans(Transport t) throws UsagerInvalideException {
    if (t == null) {
      throw new UsagerInvalideException(nom + " : transport null", this, t);
    }
    if (!estDehors()) {
      throw new UsagerInvalideException(nom + " n'est pas dehors", this, t);
    }
    try {
      Bus b = (Bus) t;
      b.demanderPlaceAssise(this);
      if (estDehors()) {
        b.demanderPlaceDebout(this);
      }
    } catch (RuntimeException e) {
      UsagerInvalideException erreur =
          new UsagerInvalideException(nom + " ne peut pas monter : " + e.getMessage(), this, t);
      // garde l'exception d'origine (type et pile d'appel) pour le debogage
      erreur.initCause(e);
      throw erreur;
    }
  }

  @Override
  public String toString() {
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
