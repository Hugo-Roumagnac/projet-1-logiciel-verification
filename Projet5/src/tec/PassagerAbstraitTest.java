package tec;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Tests du code contenu dans PassagerAbstrait, valables pour tous les
 * caracteres de passager.
 * <p>
 * Chaque sous-classe de test redefinit creerPassager() pour instancier le
 * caractere a tester (methode de fabrication). Comme le choix de la place
 * depend du caractere, ces tests ne connaissent pas toujours la valeur
 * exacte de la variable message du faux bus : ils verifient alors
 * seulement qu'une demande a ete faite (message different de "???").
 */
public abstract class PassagerAbstraitTest {

  abstract protected PassagerAbstrait creerPassager(String nom, int destination);

  /**
   * Un passager est toujours dehors a sa creation : un seul cas.
   */
  @Test
  public void testInstanciation() {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    assertEquals("Kaylee", kaylee.nom());
    assertTrue(kaylee.estDehors());
    assertFalse(kaylee.estAssis());
    assertFalse(kaylee.estDebout());
  }

  @Test
  public void testAccepterPlaceAssise() {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    kaylee.accepterPlaceAssise();
    assertFalse(kaylee.estDehors());
    assertTrue(kaylee.estAssis());
    assertFalse(kaylee.estDebout());
  }

  @Test
  public void testAccepterPlaceDebout() {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    kaylee.accepterPlaceDebout();
    assertFalse(kaylee.estDehors());
    assertFalse(kaylee.estAssis());
    assertTrue(kaylee.estDebout());
  }

  @Test
  public void testAccepterSortie() {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    kaylee.accepterPlaceAssise();
    kaylee.accepterSortie();
    assertTrue(kaylee.estDehors());
    assertFalse(kaylee.estAssis());
    assertFalse(kaylee.estDebout());
  }

  /**
   * Teste le format d'affichage utilise par Simple.
   */
  @Test
  public void testToString() {
    PassagerAbstrait jayne = creerPassager("Jayne", 4);
    assertEquals("Jayne dehors", jayne.toString());
    jayne.accepterPlaceAssise();
    assertEquals("Jayne assis", jayne.toString());
    jayne.accepterPlaceDebout();
    assertEquals("Jayne debout", jayne.toString());
  }

  /**
   * Bus vide : quel que soit son caractere, le passager fait une demande
   * et elle est acceptee.
   */
  @Test
  public void testMonterDansBusVide() throws UsagerInvalideException {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();

    kaylee.monterDans(bus);
    assertNotEquals("???", bus.message);
    assertFalse(kaylee.estDehors());
  }

  /**
   * Bus plein : toutes les demandes sont refusees, le passager reste dehors.
   */
  @Test
  public void testMonterDansBusPlein() throws UsagerInvalideException {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    FauxBusPlein bus = new FauxBusPlein();

    kaylee.monterDans(bus);
    assertNotEquals("???", bus.message);
    assertTrue(kaylee.estDehors());
  }

  /**
   * A sa destination, tout passager demande a sortir.
   */
  @Test
  public void testNouvelArretDestination() {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    FauxBusVide bus = new FauxBusVide();
    kaylee.accepterPlaceDebout();

    kaylee.nouvelArret(bus, 5);
    assertEquals(":demanderSortie:", bus.message);
    assertTrue(kaylee.estDehors());
  }

  /**
   * Avant la destination, un bus plein refuse tout changement : le passager
   * garde sa place a chaque arret.
   */
  @Test
  public void testNouvelArretAvantDestinationBusPlein() {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    FauxBusPlein bus = new FauxBusPlein();
    kaylee.accepterPlaceAssise();

    for (int arret = 1; arret < 5; arret++) {
      kaylee.nouvelArret(bus, arret);
      assertTrue(kaylee.estAssis());
    }
  }

  // Cas d'erreur (partie 4)

  @Test
  public void testInstanciationNonValide() {
    try {
      creerPassager(null, 3);
      fail("nom null : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
    try {
      creerPassager("", 3);
      fail("nom vide : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
    try {
      creerPassager("Kaylee", 0);
      fail("destination nulle : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
    try {
      creerPassager("Kaylee", -2);
      fail("destination negative : IllegalArgumentException attendue");
    } catch (IllegalArgumentException e) {
    }
  }

  /** Changement d'etat vers l'etat courant : etat incoherent. */
  @Test
  public void testModificateursEtatIncoherent() {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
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
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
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
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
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
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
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
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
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
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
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
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    try {
      kaylee.monterDans(null);
      fail("transport null : UsagerInvalideException attendue");
    } catch (UsagerInvalideException e) {
      assertTrue(kaylee.estDehors());
    }
  }

  @Test
  public void testMonterDansPassagerDejaDedans() {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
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

  /**
   * Le bus leve une exception non controlee : elle devient controlee.
   * La premiere demande depend du caractere, d'ou assertNotEquals.
   */
  @Test
  public void testMonterDansBusEnErreur() {
    PassagerAbstrait kaylee = creerPassager("Kaylee", 5);
    FauxBusErreur bus = new FauxBusErreur();
    try {
      kaylee.monterDans(bus);
      fail("bus en erreur : UsagerInvalideException attendue");
    } catch (UsagerInvalideException e) {
      assertNotEquals("???", bus.message);
      assertTrue(e.getCause() instanceof IllegalStateException);
      assertTrue(kaylee.estDehors());
    }
  }
}
