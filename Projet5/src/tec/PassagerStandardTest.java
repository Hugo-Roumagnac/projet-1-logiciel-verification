package tec;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Tests specifiques a PassagerStandard. Les tests communs sont herites de
 * PassagerAbstraitTest.
 * <p>
 * Le caractere est teste directement par choixPlaceMontee() et
 * choixChangerPlace(), sans passer par monterDans() et nouvelArret() qui
 * sont testees dans PassagerAbstraitTest.
 */
public class PassagerStandardTest extends PassagerAbstraitTest {

  @Override
  protected PassagerAbstrait creerPassager(String nom, int destination) {
    return new PassagerStandard(nom, destination);
  }

  /**
   * Bus vide : le passager obtient une place assise des la premiere demande.
   */
  @Test
  public void testChoixPlaceMonteeBusVide() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();

    kaylee.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceAssise:", bus.message);
    assertTrue(kaylee.estAssis());
  }

  @Test
  public void testChoixPlaceMonteeBusAssis() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusAssis bus = new FauxBusAssis();

    kaylee.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceAssise:", bus.message);
    assertTrue(kaylee.estAssis());
  }

  /**
   * La place assise est refusee, le passager se rabat sur une place debout.
   */
  @Test
  public void testChoixPlaceMonteeBusDebout() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusDebout bus = new FauxBusDebout();

    kaylee.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceDebout:", bus.message);
    assertTrue(kaylee.estDebout());
  }

  /**
   * Les deux demandes sont refusees : le passager reste dehors.
   */
  @Test
  public void testChoixPlaceMonteeBusPlein() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusPlein bus = new FauxBusPlein();

    kaylee.choixPlaceMontee(bus);
    assertEquals(":demanderPlaceDebout:", bus.message);
    assertTrue(kaylee.estDehors());
  }

  /**
   * Avant le dernier arret, le passager n'envoie aucun message au bus.
   */
  @Test
  public void testChoixChangerPlaceAvantDernierArret() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    kaylee.accepterPlaceAssise();

    kaylee.choixChangerPlace(bus, 3);
    assertEquals("???", bus.message);
    assertTrue(kaylee.estAssis());
  }

  /**
   * Au dernier arret avant sa destination, le passager assis se met debout.
   */
  @Test
  public void testChoixChangerPlaceDernierArret() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    kaylee.accepterPlaceAssise();

    kaylee.choixChangerPlace(bus, 4);
    assertEquals(":demanderChangerEnDebout:", bus.message);
    assertTrue(kaylee.estDebout());
  }

  /**
   * Deja debout au dernier arret : aucune demande.
   */
  @Test
  public void testChoixChangerPlaceDernierArretDebout() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    kaylee.accepterPlaceDebout();

    kaylee.choixChangerPlace(bus, 4);
    assertEquals("???", bus.message);
    assertTrue(kaylee.estDebout());
  }

  /**
   * Le bus refuse le changement par une exception : nouvelArret() la
   * laisse passer sans changer l'etat du passager.
   */
  @Test
  public void testNouvelArretBusEnErreur() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusErreur bus = new FauxBusErreur();
    kaylee.accepterPlaceAssise();
    try {
      kaylee.nouvelArret(bus, 4);
      fail("bus en erreur : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals(":demanderChangerEnDebout:", bus.message);
      assertTrue(kaylee.estAssis());
    }
  }

  /**
   * Le nom est la concatenation du nom de la classe et de la destination.
   */
  @Test
  public void testConstructeurUnParametre() {
    PassagerStandard p = new PassagerStandard(7);
    assertEquals("PassagerStandard7", p.nom());
    assertTrue(p.estDehors());
    try {
      new PassagerStandard(-2);
      fail("destination negative : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
  }
}
