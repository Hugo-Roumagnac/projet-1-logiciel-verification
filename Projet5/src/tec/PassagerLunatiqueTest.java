package tec;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Tests specifiques a PassagerLunatique. Les tests communs sont herites de
 * PassagerAbstraitTest.
 */
public class PassagerLunatiqueTest extends PassagerAbstraitTest {

  @Override
  protected PassagerAbstrait creerPassager(String nom, int destination) {
    return new PassagerLunatique(nom, destination);
  }

  @Test
  public void testChoixPlaceMonteeBusVide() {
    PassagerLunatique wash = new PassagerLunatique("Wash", 6);
    FauxBusVide bus = new FauxBusVide();

    wash.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceDebout:", bus.message);
    assertTrue(wash.estDebout());
  }

  /**
   * Il ne reste que des places assises : le passager ne les demande pas
   * et reste dehors.
   */
  @Test
  public void testChoixPlaceMonteeBusAssis() {
    PassagerLunatique wash = new PassagerLunatique("Wash", 6);
    FauxBusAssis bus = new FauxBusAssis();

    wash.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceDebout:", bus.message);
    assertTrue(wash.estDehors());
  }

  @Test
  public void testChoixPlaceMonteeBusPlein() {
    PassagerLunatique wash = new PassagerLunatique("Wash", 6);
    FauxBusPlein bus = new FauxBusPlein();

    wash.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceDebout:", bus.message);
    assertTrue(wash.estDehors());
  }

  @Test
  public void testChoixChangerPlaceDebout() {
    PassagerLunatique wash = new PassagerLunatique("Wash", 6);
    FauxBusVide bus = new FauxBusVide();
    wash.accepterPlaceDebout();

    wash.choixChangerPlace(bus, 1);
    assertEquals(":demanderChangerEnAssis:", bus.message);
    assertTrue(wash.estAssis());
  }

  @Test
  public void testChoixChangerPlaceAssis() {
    PassagerLunatique wash = new PassagerLunatique("Wash", 6);
    FauxBusVide bus = new FauxBusVide();
    wash.accepterPlaceAssise();

    wash.choixChangerPlace(bus, 1);
    assertEquals(":demanderChangerEnDebout:", bus.message);
    assertTrue(wash.estDebout());
  }

  /**
   * Pas de place assise libre : la demande est faite mais refusee.
   */
  @Test
  public void testChoixChangerPlaceRefuse() {
    PassagerLunatique wash = new PassagerLunatique("Wash", 6);
    FauxBusDebout bus = new FauxBusDebout();
    wash.accepterPlaceDebout();

    wash.choixChangerPlace(bus, 2);
    assertEquals(":demanderChangerEnAssis:", bus.message);
    assertTrue(wash.estDebout());
  }

  /**
   * Le passager alterne a chaque arret puis sort a sa destination.
   */
  @Test
  public void testNouvelArretChangementsSuccessifs() {
    PassagerLunatique wash = new PassagerLunatique("Wash", 4);
    FauxBusVide bus = new FauxBusVide();
    wash.accepterPlaceDebout();

    wash.nouvelArret(bus, 1);
    assertTrue(wash.estAssis());
    wash.nouvelArret(bus, 2);
    assertTrue(wash.estDebout());
    wash.nouvelArret(bus, 3);
    assertTrue(wash.estAssis());
    wash.nouvelArret(bus, 4);
    assertEquals(":demanderSortie:", bus.message);
    assertTrue(wash.estDehors());
  }

  @Test
  public void testMonterDansBusEnErreurPlaceDebout() {
    PassagerLunatique wash = new PassagerLunatique("Wash", 6);
    FauxBusErreur bus = new FauxBusErreur();
    try {
      wash.monterDans(bus);
      fail("bus en erreur : UsagerInvalideException attendue");
    } catch (UsagerInvalideException e) {
      assertEquals(":demanderPlaceDebout:", bus.message);
      assertSame(wash, e.quelUsager);
      assertTrue(wash.estDehors());
    }
  }

  @Test
  public void testNouvelArretBusEnErreur() {
    PassagerLunatique wash = new PassagerLunatique("Wash", 6);
    FauxBusErreur bus = new FauxBusErreur();
    wash.accepterPlaceDebout();
    try {
      wash.nouvelArret(bus, 2);
      fail("bus en erreur : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals(":demanderChangerEnAssis:", bus.message);
      assertTrue(wash.estDebout());
    }
  }
}
