package tec;

/**
 * Jauge sur les entiers avec deux vigies : vigieMin et vigieMax.
 * <p>
 * Partie 4 : une instanciation avec vigieMin >= vigieMax donnerait un etat
 * incoherent (la jauge serait a la fois bleue et rouge). L'instanciation
 * echoue alors avec une IllegalArgumentException.
 */
class JaugeNaturel {
  private long valeur;
  private final long min;
  private final long max;

  /**
   * @param vigieMin vigie minimale
   * @param vigieMax vigie maximale
   * @param depart valeur de depart
   * @throws IllegalArgumentException si vigieMin >= vigieMax
   */
  public JaugeNaturel(long vigieMin, long vigieMax, long depart) {
    if (vigieMin >= vigieMax) {
      throw new IllegalArgumentException(
          "vigieMin (" + vigieMin + ") doit etre strictement inferieure a vigieMax (" + vigieMax + ")");
    }
    this.valeur = depart;
    this.min = vigieMin;
    this.max = vigieMax;
  }

  public boolean estRouge() {
    return valeur >= max;
  }

  public boolean estVert() {
    return valeur > min && valeur < max;
  }

  public boolean estBleu() {
    return valeur <= min;
  }

  public void incrementer() {
    valeur++;
  }

  public void decrementer() {
    valeur--;
  }

  public long valeur() {
    return valeur;
  }

  @Override
  public String toString() {
    return "<" + valeur + " [" + min + "," + max + "]>";
  }
}
