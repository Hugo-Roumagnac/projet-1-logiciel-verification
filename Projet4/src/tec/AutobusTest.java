package tec;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Tests de la classe Autobus.
 * <p>
 * Les passagers sont des instances de FauxPassager : son etat est fixe par
 * le test (variable status) et la variable message donne la derniere
 * methode appelee par le bus. Chaque test cree sa propre instance.
 */
public class AutobusTest {

  /**
   * Bus avec des places assises et debout.
   */
  @Test
  public void testInstanciationPlacesAssisesEtDebout() {
    Autobus serenity = new Autobus(1, 2);
    assertTrue(serenity.aPlaceAssise());
    assertTrue(serenity.aPlaceDebout());
  }

  /**
   * Bus avec seulement des places assises.
   */
  @Test
  public void testInstanciationSeulementAssis() {
    Autobus serenity = new Autobus(3, 0);
    assertTrue(serenity.aPlaceAssise());
    assertFalse(serenity.aPlaceDebout());
  }

  /**
   * Bus avec seulement des places debout.
   */
  @Test
  public void testInstanciationSeulementDebout() {
    Autobus serenity = new Autobus(0, 4);
    assertFalse(serenity.aPlaceAssise());
    assertTrue(serenity.aPlaceDebout());
  }

  /**
   * Bus sans aucune place.
   */
  @Test
  public void testInstanciationSansPlace() {
    Autobus serenity = new Autobus(0, 0);
    assertFalse(serenity.aPlaceAssise());
    assertFalse(serenity.aPlaceDebout());
  }

  /**
   * Teste la demande d'une place assise acceptee puis refusee.
   */
  @Test
  public void testDemanderPlaceAssise() {
    Autobus serenity = new Autobus(1, 2);
    FauxPassager p1 = new FauxPassager();

    serenity.demanderPlaceAssise(p1);
    assertEquals(":accepterPlaceAssise:", p1.message);
    assertFalse(serenity.aPlaceAssise());
    assertTrue(serenity.aPlaceDebout());

    // Refus : le bus ne doit envoyer aucun message au passager.
    FauxPassager p2 = new FauxPassager();
    serenity.demanderPlaceAssise(p2);
    assertEquals("???", p2.message);
  }

  /**
   * Teste la demande d'une place debout acceptee puis refusee.
   */
  @Test
  public void testDemanderPlaceDebout() {
    Autobus serenity = new Autobus(1, 2);
    FauxPassager p1 = new FauxPassager();
    FauxPassager p2 = new FauxPassager();

    serenity.demanderPlaceDebout(p1);
    assertEquals(":accepterPlaceDebout:", p1.message);
    assertTrue(serenity.aPlaceDebout());

    serenity.demanderPlaceDebout(p2);
    assertEquals(":accepterPlaceDebout:", p2.message);
    assertFalse(serenity.aPlaceDebout());
    assertTrue(serenity.aPlaceAssise());

    FauxPassager p3 = new FauxPassager();
    serenity.demanderPlaceDebout(p3);
    assertEquals("???", p3.message);
  }

  /**
   * Teste le passage d'une place assise a une place debout.
   */
  @Test
  public void testDemanderChangerEnDebout() {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager p = new FauxPassager();
    serenity.demanderPlaceAssise(p);
    p.status = FauxPassager.ASSIS;

    serenity.demanderChangerEnDebout(p);
    assertEquals(":accepterPlaceDebout:", p.message);
    assertTrue(serenity.aPlaceAssise());
    assertFalse(serenity.aPlaceDebout());
  }

  /**
   * Teste le passage d'une place debout a une place assise.
   */
  @Test
  public void testDemanderChangerEnAssis() {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager p = new FauxPassager();
    serenity.demanderPlaceDebout(p);
    p.status = FauxPassager.DEBOUT;

    serenity.demanderChangerEnAssis(p);
    assertEquals(":accepterPlaceAssise:", p.message);
    assertFalse(serenity.aPlaceAssise());
    assertTrue(serenity.aPlaceDebout());
  }

  /**
   * Teste un changement de place refuse faute de place libre.
   */
  @Test
  public void testDemanderChangerSansPlace() {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager assis = new FauxPassager();
    FauxPassager debout = new FauxPassager();
    serenity.demanderPlaceAssise(assis);
    assis.status = FauxPassager.ASSIS;
    serenity.demanderPlaceDebout(debout);
    debout.status = FauxPassager.DEBOUT;

    serenity.demanderChangerEnDebout(assis);
    assertEquals(":accepterPlaceAssise:", assis.message);
    serenity.demanderChangerEnAssis(debout);
    assertEquals(":accepterPlaceDebout:", debout.message);
    assertFalse(serenity.aPlaceAssise());
    assertFalse(serenity.aPlaceDebout());
  }

  /**
   * Teste la sortie d'un passager assis puis d'un passager debout.
   */
  @Test
  public void testDemanderSortie() {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager assis = new FauxPassager();
    FauxPassager debout = new FauxPassager();
    serenity.demanderPlaceAssise(assis);
    assis.status = FauxPassager.ASSIS;
    serenity.demanderPlaceDebout(debout);
    debout.status = FauxPassager.DEBOUT;

    // La place liberee depend de l'etat du passager au moment de la demande.
    serenity.demanderSortie(assis);
    assertEquals(":accepterSortie:", assis.message);
    assertTrue(serenity.aPlaceAssise());
    assertFalse(serenity.aPlaceDebout());

    serenity.demanderSortie(debout);
    assertEquals(":accepterSortie:", debout.message);
    assertTrue(serenity.aPlaceDebout());
  }

  /**
   * Un passager absent du tableau ne peut pas sortir du bus.
   * Partie 4 : la demande leve une IllegalStateException, sans appel au
   * passager et sans changer les jauges.
   */
  @Test
  public void testDemanderSortiePassagerAbsent() {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager inconnu = new FauxPassager();
    inconnu.status = FauxPassager.ASSIS;

    try {
      serenity.demanderSortie(inconnu);
      fail("passager absent : IllegalStateException attendue");
    } catch (IllegalStateException e) {
      assertEquals("???", inconnu.message);
      assertTrue(serenity.aPlaceAssise());
    }
  }

  /**
   * Teste que chaque passager du bus est prevenu du numero d'arret.
   */
  @Test
  public void testAllerArretSuivant() throws UsagerInvalideException {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager p1 = new FauxPassager();
    FauxPassager p2 = new FauxPassager();
    serenity.demanderPlaceAssise(p1);
    serenity.demanderPlaceDebout(p2);

    serenity.allerArretSuivant();
    assertEquals(":nouvelArret 1:", p1.message);
    assertEquals(":nouvelArret 1:", p2.message);

    serenity.allerArretSuivant();
    assertEquals(":nouvelArret 2:", p1.message);
    assertEquals(":nouvelArret 2:", p2.message);
  }

  /**
   * Un passager sorti est retire du tableau et n'est plus prevenu.
   */
  @Test
  public void testAllerArretSuivantApresSortie() throws UsagerInvalideException {
    Autobus serenity = new Autobus(1, 1);
    FauxPassager p = new FauxPassager();
    serenity.demanderPlaceAssise(p);
    p.status = FauxPassager.ASSIS;
    serenity.demanderSortie(p);

    serenity.allerArretSuivant();
    assertEquals(":accepterSortie:", p.message);
  }

  /**
   * Une place liberee par une sortie peut etre reprise par un autre passager.
   */
  @Test
  public void testReutilisationPlaceTableau() throws UsagerInvalideException {
    Autobus serenity = new Autobus(1, 0);
    FauxPassager p1 = new FauxPassager();
    FauxPassager p2 = new FauxPassager();
    serenity.demanderPlaceAssise(p1);
    p1.status = FauxPassager.ASSIS;
    serenity.demanderSortie(p1);

    serenity.demanderPlaceAssise(p2);
    assertEquals(":accepterPlaceAssise:", p2.message);
    serenity.allerArretSuivant();
    assertEquals(":nouvelArret 1:", p2.message);
  }

  /**
   * Teste le format d'affichage utilise par Simple.
   */
  @Test
  public void testToString() throws UsagerInvalideException {
    Autobus serenity = new Autobus(1, 2);
    assertEquals("[arret:0, assis:0, debout:0]", serenity.toString());

    serenity.allerArretSuivant();
    serenity.demanderPlaceAssise(new FauxPassager());
    serenity.demanderPlaceDebout(new FauxPassager());
    assertEquals("[arret:1, assis:1, debout:1]", serenity.toString());
  }

  /**
   * Partie 4 : le constructeur a un parametre donne autant de places assises
   * que de places debout.
   */
  @Test
  public void testConstructeurUnParametre() {
    Autobus serenity = new Autobus(1);
    FauxPassager p1 = new FauxPassager();
    FauxPassager p2 = new FauxPassager();
    serenity.demanderPlaceAssise(p1);
    serenity.demanderPlaceDebout(p2);
    assertFalse(serenity.aPlaceAssise());
    assertFalse(serenity.aPlaceDebout());
    assertEquals("[arret:0, assis:1, debout:1]", serenity.toString());

    Autobus vide = new Autobus(0);
    assertFalse(vide.aPlaceAssise());
    assertFalse(vide.aPlaceDebout());
  }
}
