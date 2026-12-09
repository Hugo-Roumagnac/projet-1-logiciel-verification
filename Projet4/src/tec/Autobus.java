package tec;

/**
 * Autobus avec un nombre maximal de places assises et de places debout.
 * Les passagers sont stockes dans un tableau.
 * <p>
 * Partie 4 : la classe n'est plus publique (le client passe par FabriqueTec)
 * et les cas d'erreur levent une exception.
 */
class Autobus implements Transport, Bus {
  private final JaugeNaturel jaugeAssis;
  private final JaugeNaturel jaugeDebout;
  private final Passager[] passagers;
  private int arret;

  /**
   * @param nbAssis nombre maximal de places assises (positif ou nul)
   * @param nbDebout nombre maximal de places debout (positif ou nul)
   * @throws IllegalArgumentException si un des parametres est negatif
   */
  public Autobus(int nbAssis, int nbDebout) {
    if (nbAssis < 0 || nbDebout < 0) {
      throw new IllegalArgumentException(
          "nombre de places negatif : assis=" + nbAssis + ", debout=" + nbDebout);
    }
    // vigieMin = -1 car la jauge refuse vigieMin == vigieMax (bus sans place)
    jaugeAssis = new JaugeNaturel(-1, nbAssis, 0);
    jaugeDebout = new JaugeNaturel(-1, nbDebout, 0);
    passagers = new Passager[nbAssis + nbDebout];
    arret = 0;
  }

  /**
   * Meme nombre de places assises et de places debout.
   *
   * @param nbPlace nombre de places assises et nombre de places debout
   * @throws IllegalArgumentException si nbPlace est negatif
   */
  public Autobus(int nbPlace) {
    this(nbPlace, nbPlace);
  }

  public boolean aPlaceAssise() {
    return !jaugeAssis.estRouge();
  }

  public boolean aPlaceDebout() {
    return !jaugeDebout.estRouge();
  }

  /**
   * @throws IllegalArgumentException si p est null
   * @throws IllegalStateException si p n'est pas dehors ou est deja dans le bus
   */
  public void demanderPlaceAssise(Passager p) {
    verifierEntree(p);
    if (aPlaceAssise()) {
      jaugeAssis.incrementer();
      ajouter(p);
      p.accepterPlaceAssise();
    }
  }

  /**
   * @throws IllegalArgumentException si p est null
   * @throws IllegalStateException si p n'est pas dehors ou est deja dans le bus
   */
  public void demanderPlaceDebout(Passager p) {
    verifierEntree(p);
    if (aPlaceDebout()) {
      jaugeDebout.incrementer();
      ajouter(p);
      p.accepterPlaceDebout();
    }
  }

  /**
   * @throws IllegalArgumentException si p est null
   * @throws IllegalStateException si p n'est pas dans le bus ou n'est pas assis
   */
  public void demanderChangerEnDebout(Passager p) {
    verifierPresent(p);
    if (!p.estAssis()) {
      throw new IllegalStateException("le passager " + p.nom() + " n'est pas assis");
    }
    if (aPlaceDebout()) {
      jaugeAssis.decrementer();
      jaugeDebout.incrementer();
      p.accepterPlaceDebout();
    }
  }

  /**
   * @throws IllegalArgumentException si p est null
   * @throws IllegalStateException si p n'est pas dans le bus ou n'est pas debout
   */
  public void demanderChangerEnAssis(Passager p) {
    verifierPresent(p);
    if (!p.estDebout()) {
      throw new IllegalStateException("le passager " + p.nom() + " n'est pas debout");
    }
    if (aPlaceAssise()) {
      jaugeDebout.decrementer();
      jaugeAssis.incrementer();
      p.accepterPlaceAssise();
    }
  }

  /**
   * @throws IllegalArgumentException si p est null
   * @throws IllegalStateException si p n'est pas dans le bus, ou s'il y est
   *         mais n'est ni assis ni debout
   */
  public void demanderSortie(Passager p) {
    int i = verifierPresent(p);
    if (p.estAssis()) {
      jaugeAssis.decrementer();
    } else if (p.estDebout()) {
      jaugeDebout.decrementer();
    } else {
      throw new IllegalStateException(
          "le passager " + p.nom() + " est dans le bus mais n'est ni assis ni debout");
    }
    passagers[i] = null;
    p.accepterSortie();
  }

  /**
   * Passe a l'arret suivant et previent chaque passager.
   *
   * @throws UsagerInvalideException si un passager provoque une erreur
   *         (exception non controlee) pendant cet arret
   */
  public void allerArretSuivant() throws UsagerInvalideException {
    arret++;
    for (int i = 0; i < passagers.length; i++) {
      Passager p = passagers[i];
      if (p != null) {
        try {
          p.nouvelArret(this, arret);
        } catch (RuntimeException e) {
          Usager u = null;
          if (p instanceof Usager) {
            u = (Usager) p;
          }
          UsagerInvalideException erreur =
              new UsagerInvalideException("arret " + arret + " : " + e.getMessage(), u, this);
          // garde l'exception d'origine (type et pile d'appel) pour le debogage
          erreur.initCause(e);
          throw erreur;
        }
      }
    }
  }

  /** Verifie qu'un passager peut entrer. */
  private void verifierEntree(Passager p) {
    if (p == null) {
      throw new IllegalArgumentException("passager null");
    }
    if (indice(p) >= 0) {
      throw new IllegalStateException("le passager " + p.nom() + " est deja dans le bus");
    }
    if (!p.estDehors()) {
      throw new IllegalStateException("le passager " + p.nom() + " n'est pas dehors");
    }
  }

  /** Verifie que le passager est dans le bus et retourne sa case. */
  private int verifierPresent(Passager p) {
    if (p == null) {
      throw new IllegalArgumentException("passager null");
    }
    int i = indice(p);
    if (i < 0) {
      throw new IllegalStateException("le passager " + p.nom() + " n'est pas dans le bus");
    }
    return i;
  }

  /** Case du passager dans le tableau, -1 s'il n'y est pas. */
  private int indice(Passager p) {
    for (int i = 0; i < passagers.length; i++) {
      if (passagers[i] == p) {
        return i;
      }
    }
    return -1;
  }

  private void ajouter(Passager p) {
    for (int i = 0; i < passagers.length; i++) {
      if (passagers[i] == null) {
        passagers[i] = p;
        return;
      }
    }
    throw new IllegalStateException("tableau des passagers plein");
  }

  @Override
  public String toString() {
    return "[arret:" + arret + ", assis:" + jaugeAssis.valeur() + ", debout:" + jaugeDebout.valeur() + "]";
  }
}
