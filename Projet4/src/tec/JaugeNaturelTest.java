package tec;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.After;
import org.junit.Test;

/**
 * Tests de JaugeNaturel.
 * <p>
 * Partie 4 : les tests testLimiteVigieMaxInferieurVigieMin() et
 * testMaxEgaleMin() sont retires. Ces deux instanciations sont maintenant
 * invalides et sont testees par testCreationNonValide().
 */
public class JaugeNaturelTest {

  private JaugeNaturel jaugeDansIntervalle;
  private JaugeNaturel jaugeDeplacer;
  private JaugeNaturel jaugeInfStrict;
  private JaugeNaturel jaugeInfEgale;
  private JaugeNaturel jaugeSupStrict;
  private JaugeNaturel jaugeSupEgale;

  private JaugeNaturel creerJauge(long vigieMin, long vigieMax, long depart) {
    return new JaugeNaturel(vigieMin, vigieMax, depart);
  }

  @Before
  public void initialiser() throws Exception {
    jaugeDansIntervalle = creerJauge(-345, 67899, 100);
    jaugeDeplacer = creerJauge(10, 50, 12);
    jaugeInfStrict = creerJauge(0, 50, -8);
    jaugeInfEgale = creerJauge(20, 90, 20);
    jaugeSupStrict = creerJauge(0, 50, 77);
    jaugeSupEgale = creerJauge(-30, 15, 15);
  }

  @After
  public void nettoyer() throws Exception {
    jaugeDansIntervalle = null;
    jaugeDeplacer = null;
    jaugeInfStrict = null;
    jaugeInfEgale = null;
    jaugeSupStrict = null;
    jaugeSupEgale = null;
  }

  @Test
  public void testDansIntervalle() {
    assertFalse(jaugeDansIntervalle.estBleu());
    assertTrue(jaugeDansIntervalle.estVert());
    assertFalse(jaugeDansIntervalle.estRouge());
  }

  @Test
  public void testDeplacer() {
    jaugeDeplacer.decrementer();
    jaugeDeplacer.decrementer();
    assertTrue(jaugeDeplacer.estBleu());
    assertFalse(jaugeDeplacer.estVert());
    assertFalse(jaugeDeplacer.estRouge());

    jaugeDeplacer.incrementer();
    assertFalse(jaugeDeplacer.estBleu());
    assertTrue(jaugeDeplacer.estVert());
    assertFalse(jaugeDeplacer.estRouge());
  }

  @Test
  public void testInferieurIntervalle() {
    assertTrue(jaugeInfStrict.estBleu());
    assertFalse(jaugeInfStrict.estVert());
    assertFalse(jaugeInfStrict.estRouge());

    assertTrue(jaugeInfEgale.estBleu());
    assertFalse(jaugeInfEgale.estVert());
    assertFalse(jaugeInfEgale.estRouge());
  }

  @Test
  public void testSuperieurIntervalle() {
    assertFalse(jaugeSupStrict.estBleu());
    assertFalse(jaugeSupStrict.estVert());
    assertTrue(jaugeSupStrict.estRouge());

    assertFalse(jaugeSupEgale.estBleu());
    assertFalse(jaugeSupEgale.estVert());
    assertTrue(jaugeSupEgale.estRouge());
  }

  /**
   * Deux instanciations invalides : un try/catch pour chacune.
   */
  @Test
  public void testCreationNonValide() {
    JaugeNaturel inverse = null;
    try {
      inverse = creerJauge(78, 13, 0);
      fail("vigieMin > vigieMax : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
      assertNull(inverse);
    }

    JaugeNaturel egale = null;
    try {
      egale = creerJauge(-45, -45, -45);
      fail("vigieMin == vigieMax : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
      assertNull(egale);
    }
  }

  /*
   * Experimentation de la section 1.3 (voir le rapport). Cette methode n'est
   * pas gardee active : avec ClassNotFoundException, elle impose une clause
   * throws a chaque appelant.
   *
   * private void testExceptionControlee() throws ClassNotFoundException {
   *   throw new ClassNotFoundException("Attention");
   * }
   */
}
