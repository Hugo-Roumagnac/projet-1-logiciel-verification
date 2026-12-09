package tec;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Partie 4 : tests des cas d'erreur de la classe PassagerStandard.
 */
public class PassagerStandardExceptionTest {

  @Test
  public void testInstanciationNonValide() {
    try {
      new PassagerStandard(null, 3);
      fail("nom null : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
    try {
      new PassagerStandard("", 3);
      fail("nom vide : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
    try {
      new PassagerStandard("Kaylee", 0);
      fail("destination nulle : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
    try {
      new PassagerStandard(-2);
      fail("destination negative : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
  }

  /** Changement d'etat vers l'etat courant : etat incoherent. */
  @Test
  public void testModificateursEtatIncoherent() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    try {
      kaylee.accepterSortie();
      fail("deja dehors : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertTrue(kaylee.estDehors());
    }
    kaylee.accepterPlaceAssise();
    try {
      kaylee.accepterPlaceAssise();
      fail("deja assis : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertTrue(kaylee.estAssis());
    }
    kaylee.accepterPlaceDebout();
    try {
      kaylee.accepterPlaceDebout();
      fail("deja debout : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertTrue(kaylee.estDebout());
    }
  }

  @Test
  public void testNouvelArretBusNull() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    kaylee.accepterPlaceAssise();
    try {
      kaylee.nouvelArret(null, 2);
      fail("bus null : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
      assertTrue(kaylee.estAssis());
    }
  }

  @Test
  public void testNouvelArretNumeroInvalide() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    kaylee.accepterPlaceAssise();
    try {
      kaylee.nouvelArret(bus, 0);
      fail("numero d'arret nul : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
      assertEquals("???", bus.message);
      assertTrue(kaylee.estAssis());
    }
  }

  @Test
  public void testNouvelArretPassagerDehors() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    try {
      kaylee.nouvelArret(bus, 5);
      fail("passager dehors : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", bus.message);
    }
  }

  /** Destination inferieure au numero d'arret. */
  @Test
  public void testNouvelArretDestinationDepassee() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    kaylee.accepterPlaceDebout();
    try {
      kaylee.nouvelArret(bus, 6);
      fail("destination depassee : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", bus.message);
      assertTrue(kaylee.estDebout());
    }
  }

  /** Probleme de conversion de type : le transport n'est pas un Bus. */
  @Test
  public void testMonterDansTransportPasBus() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxTransport t = new FauxTransport();
    try {
      kaylee.monterDans(t);
      fail("transport non Bus : UsagerInvalideException attendue");
    } catch (UsagerInvalideException e) {
      assertSame(kaylee, e.quelUsager);
      assertSame(t, e.quelTransport);
      assertTrue(e.getCause() instanceof ClassCastException);
      assertTrue(kaylee.estDehors());
    }
  }

  @Test
  public void testMonterDansTransportNull() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    try {
      kaylee.monterDans(null);
      fail("transport null : UsagerInvalideException attendue");
    } catch (UsagerInvalideException e) {
      assertTrue(kaylee.estDehors());
    }
  }

  @Test
  public void testMonterDansPassagerDejaDedans() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    kaylee.accepterPlaceAssise();
    try {
      kaylee.monterDans(bus);
      fail("passager pas dehors : UsagerInvalideException attendue");
    } catch (UsagerInvalideException e) {
      assertEquals("???", bus.message);
      assertTrue(kaylee.estAssis());
    }
  }

  /** Le bus leve une exception non controlee : elle devient controlee. */
  @Test
  public void testMonterDansBusEnErreur() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusErreur bus = new FauxBusErreur();
    try {
      kaylee.monterDans(bus);
      fail("bus en erreur : UsagerInvalideException attendue");
    } catch (UsagerInvalideException e) {
      assertEquals(":demanderPlaceAssise:", bus.message);
      assertTrue(e.getCause() instanceof IllegalStateException);
      assertTrue(kaylee.estDehors());
    }
  }
}
