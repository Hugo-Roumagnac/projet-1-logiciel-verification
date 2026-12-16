package tec;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Partie 4 : tests des cas d'erreur de la classe Autobus.
 */
public class AutobusExceptionTest {

  @Test
  public void testInstanciationNegative() {
    try {
      new Autobus(-1, 2);
      fail("places assises negatives : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
    try {
      new Autobus(2, -1);
      fail("places debout negatives : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
    try {
      new Autobus(-3);
      fail("nbPlace negatif : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
  }

  @Test
  public void testDemanderPlacePassagerNull() {
    Autobus serenity = new Autobus(1, 1);
    try {
      serenity.demanderPlaceAssise(null);
      fail("passager null : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
      assertTrue(serenity.aPlaceAssise());
    }
    try {
      serenity.demanderPlaceDebout(null);
      fail("passager null : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
      assertTrue(serenity.aPlaceDebout());
    }
  }

  /** Un passager deja assis ou debout ne peut pas demander a entrer. */
  @Test
  public void testDemanderPlacePassagerPasDehors() {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager p = new FauxPassager();
    p.status = FauxPassager.DEBOUT;
    try {
      serenity.demanderPlaceAssise(p);
      fail("passager pas dehors : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", p.message);
      assertTrue(serenity.aPlaceAssise());
    }
  }

  /** Un passager ne peut pas etre stocke deux fois dans le bus. */
  @Test
  public void testPassagerStockeDeuxFois() {
    Autobus serenity = new Autobus(2, 2);
    FauxPassager p = new FauxPassager();
    serenity.demanderPlaceAssise(p);
    // Le faux passager reste "dehors" : seul le stockage double est en cause.
    p.message = "???";
    try {
      serenity.demanderPlaceDebout(p);
      fail("passager deja dans le bus : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", p.message);
      assertEquals("[arret:0, assis:1, debout:0]", serenity.toString());
    }
  }

  @Test
  public void testChangerPlacePassagerAbsent() {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager p = new FauxPassager();
    p.status = FauxPassager.ASSIS;
    try {
      serenity.demanderChangerEnDebout(p);
      fail("passager absent : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", p.message);
    }
    p.status = FauxPassager.DEBOUT;
    try {
      serenity.demanderChangerEnAssis(p);
      fail("passager absent : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", p.message);
    }
  }

  /** Etat du passager incoherent avec la demande de changement. */
  @Test
  public void testChangerPlaceEtatIncoherent() {
    Autobus serenity = new Autobus(2, 2);
    FauxPassager p = new FauxPassager();
    serenity.demanderPlaceAssise(p);
    p.status = FauxPassager.DEBOUT;
    p.message = "???";
    try {
      serenity.demanderChangerEnDebout(p);
      fail("passager pas assis : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", p.message);
    }
    p.status = FauxPassager.ASSIS;
    try {
      serenity.demanderChangerEnAssis(p);
      fail("passager pas debout : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", p.message);
      assertEquals("[arret:0, assis:1, debout:0]", serenity.toString());
    }
  }

  /** Passager dans le tableau mais vu comme dehors : sortie impossible. */
  @Test
  public void testSortiePassagerDehors() {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager p = new FauxPassager();
    serenity.demanderPlaceAssise(p);
    p.message = "???";
    try {
      serenity.demanderSortie(p);
      fail("passager ni assis ni debout : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", p.message);
      assertEquals("[arret:0, assis:1, debout:0]", serenity.toString());
    }
  }

  /**
   * allerArretSuivant() capture l'exception non controlee du passager et
   * leve a la place UsagerInvalideException, avec le transport en cause.
   */
  @Test
  public void testAllerArretSuivantPassagerEnErreur() {
    Autobus serenity = new Autobus(1, 1);
    FauxPassagerErreur p = new FauxPassagerErreur();
    serenity.demanderPlaceAssise(p);
    try {
      serenity.allerArretSuivant();
      fail("passager en erreur : UsagerInvalideException attendue");
    } catch (UsagerInvalideException e) {
      assertEquals(":nouvelArret 1:", p.message);
      assertSame(serenity, e.quelTransport);
      assertSame(p, e.quelUsager);
      assertTrue(e.getCause() instanceof IllegalStateException);
    }
  }
}
