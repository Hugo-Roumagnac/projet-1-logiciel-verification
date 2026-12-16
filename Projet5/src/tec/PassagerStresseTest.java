package tec;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Tests specifiques a PassagerStresse. Les tests communs sont herites de
 * PassagerAbstraitTest.
 */
public class PassagerStresseTest extends PassagerAbstraitTest {

  @Override
  protected PassagerAbstrait creerPassager(String nom, int destination) {
    return new PassagerStresse(nom, destination);
  }

  @Test
  public void testChoixPlaceMonteeBusVide() {
    PassagerStresse zoe = new PassagerStresse("Zoe", 10);
    FauxBusVide bus = new FauxBusVide();

    zoe.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceAssise:", bus.message);
    assertTrue(zoe.estAssis());
  }

  /**
   * Il ne reste que des places debout : le passager ne les demande pas
   * et reste dehors.
   */
  @Test
  public void testChoixPlaceMonteeBusDebout() {
    PassagerStresse zoe = new PassagerStresse("Zoe", 10);
    FauxBusDebout bus = new FauxBusDebout();

    zoe.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceAssise:", bus.message);
    assertTrue(zoe.estDehors());
  }

  @Test
  public void testChoixPlaceMonteeBusPlein() {
    PassagerStresse zoe = new PassagerStresse("Zoe", 10);
    FauxBusPlein bus = new FauxBusPlein();

    zoe.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceAssise:", bus.message);
    assertTrue(zoe.estDehors());
  }

  /**
   * A quatre arrets de la destination, le passager reste assis.
   */
  @Test
  public void testChoixChangerPlaceLoinDestination() {
    PassagerStresse zoe = new PassagerStresse("Zoe", 10);
    FauxBusVide bus = new FauxBusVide();
    zoe.accepterPlaceAssise();

    zoe.choixChangerPlace(bus, 6);
    assertEquals("???", bus.message);
    assertTrue(zoe.estAssis());
  }

  /**
   * A trois arrets de la destination, le passager assis demande a se
   * mettre debout.
   */
  @Test
  public void testChoixChangerPlaceTroisArrets() {
    PassagerStresse zoe = new PassagerStresse("Zoe", 10);
    FauxBusVide bus = new FauxBusVide();
    zoe.accepterPlaceAssise();

    zoe.choixChangerPlace(bus, 7);
    assertEquals(":demanderChangerEnDebout:", bus.message);
    assertTrue(zoe.estDebout());
  }

  /**
   * Deja debout : aucune demande sur les derniers arrets.
   */
  @Test
  public void testChoixChangerPlaceDejaDebout() {
    PassagerStresse zoe = new PassagerStresse("Zoe", 10);
    FauxBusVide bus = new FauxBusVide();
    zoe.accepterPlaceDebout();

    for (int arret = 7; arret < 10; arret++) {
      zoe.choixChangerPlace(bus, arret);
      assertEquals("???", bus.message);
      assertTrue(zoe.estDebout());
    }
  }

  /**
   * Un refus du bus n'est pas definitif : la demande est refaite a l'arret
   * suivant.
   */
  @Test
  public void testChoixChangerPlaceRefusPuisAccepte() {
    PassagerStresse zoe = new PassagerStresse("Zoe", 10);
    FauxBusPlein plein = new FauxBusPlein();
    FauxBusVide vide = new FauxBusVide();
    zoe.accepterPlaceAssise();

    zoe.choixChangerPlace(plein, 7);
    assertEquals(":demanderChangerEnDebout:", plein.message);
    assertTrue(zoe.estAssis());

    zoe.choixChangerPlace(vide, 8);
    assertEquals(":demanderChangerEnDebout:", vide.message);
    assertTrue(zoe.estDebout());
  }

  @Test
  public void testMonterDansBusEnErreurPlaceAssise() {
    PassagerStresse zoe = new PassagerStresse("Zoe", 10);
    FauxBusErreur bus = new FauxBusErreur();
    try {
      zoe.monterDans(bus);
      fail("bus en erreur : UsagerInvalideException attendue");
    } catch (UsagerInvalideException e) {
      assertEquals(":demanderPlaceAssise:", bus.message);
      assertSame(zoe, e.quelUsager);
      assertTrue(zoe.estDehors());
    }
  }

  @Test
  public void testNouvelArretBusEnErreur() {
    PassagerStresse zoe = new PassagerStresse("Zoe", 10);
    FauxBusErreur bus = new FauxBusErreur();
    zoe.accepterPlaceAssise();
    try {
      zoe.nouvelArret(bus, 8);
      fail("bus en erreur : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals(":demanderChangerEnDebout:", bus.message);
      assertTrue(zoe.estAssis());
    }
  }
}
