package tec;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Tests de la classe PassagerStandard.
 * <p>
 * Les bus sont remplaces par les faussaires FauxBusVide, FauxBusAssis,
 * FauxBusDebout et FauxBusPlein. La variable message d'un faux bus donne
 * la derniere methode appelee par le passager.
 */
public class PassagerStandardTest {

  /**
   * Un passager est toujours dehors a sa creation : un seul cas.
   */
  @Test
  public void testInstanciation() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    assertEquals("Kaylee", kaylee.nom());
    assertTrue(kaylee.estDehors());
    assertFalse(kaylee.estAssis());
    assertFalse(kaylee.estDebout());
  }

  @Test
  public void testAccepterPlaceAssise() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    kaylee.accepterPlaceAssise();
    assertFalse(kaylee.estDehors());
    assertTrue(kaylee.estAssis());
    assertFalse(kaylee.estDebout());
  }

  @Test
  public void testAccepterPlaceDebout() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    kaylee.accepterPlaceDebout();
    assertFalse(kaylee.estDehors());
    assertFalse(kaylee.estAssis());
    assertTrue(kaylee.estDebout());
  }

  @Test
  public void testAccepterSortie() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    kaylee.accepterPlaceAssise();
    kaylee.accepterSortie();
    assertTrue(kaylee.estDehors());
    assertFalse(kaylee.estAssis());
    assertFalse(kaylee.estDebout());
  }

  /**
   * Bus vide : le passager obtient une place assise des la premiere demande.
   */
  @Test
  public void testMonterDansBusVide() throws UsagerInvalideException {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();

    kaylee.monterDans(bus);
    assertEquals(":demanderPlaceAssise:", bus.message);
    assertTrue(kaylee.estAssis());
  }

  @Test
  public void testMonterDansBusAssis() throws UsagerInvalideException {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusAssis bus = new FauxBusAssis();

    kaylee.monterDans(bus);
    assertEquals(":demanderPlaceAssise:", bus.message);
    assertTrue(kaylee.estAssis());
  }

  /**
   * La place assise est refusee, le passager se rabat sur une place debout.
   */
  @Test
  public void testMonterDansBusDebout() throws UsagerInvalideException {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusDebout bus = new FauxBusDebout();

    kaylee.monterDans(bus);
    assertEquals(":demanderPlaceDebout:", bus.message);
    assertTrue(kaylee.estDebout());
  }

  /**
   * Les deux demandes sont refusees : le passager reste dehors.
   */
  @Test
  public void testMonterDansBusPlein() throws UsagerInvalideException {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusPlein bus = new FauxBusPlein();

    kaylee.monterDans(bus);
    assertEquals(":demanderPlaceDebout:", bus.message);
    assertTrue(kaylee.estDehors());
  }

  /**
   * Avant sa destination, le passager n'envoie aucun message au bus.
   */
  @Test
  public void testNouvelArretAvantDestination() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    kaylee.accepterPlaceAssise();

    kaylee.nouvelArret(bus, 4);
    assertEquals("???", bus.message);
    assertTrue(kaylee.estAssis());
  }

  @Test
  public void testNouvelArretDestination() {
    PassagerStandard kaylee = new PassagerStandard("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    kaylee.accepterPlaceDebout();

    kaylee.nouvelArret(bus, 5);
    assertEquals(":demanderSortie:", bus.message);
    assertTrue(kaylee.estDehors());
  }

  /**
   * Teste le format d'affichage utilise par Simple.
   */
  @Test
  public void testToString() {
    PassagerStandard jayne = new PassagerStandard("Jayne", 4);
    assertEquals("Jayne dehors", jayne.toString());
    jayne.accepterPlaceAssise();
    assertEquals("Jayne assis", jayne.toString());
    jayne.accepterPlaceDebout();
    assertEquals("Jayne debout", jayne.toString());
  }

  /**
   * Partie 4 : le nom est la concatenation du nom de la classe et de la
   * destination.
   */
  @Test
  public void testConstructeurUnParametre() {
    PassagerStandard p = new PassagerStandard(7);
    assertEquals("PassagerStandard7", p.nom());
    assertTrue(p.estDehors());
  }
}
