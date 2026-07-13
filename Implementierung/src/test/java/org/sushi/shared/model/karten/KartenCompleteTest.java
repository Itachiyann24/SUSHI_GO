package org.sushi.shared.model.karten;

import org.junit.jupiter.api.*;
import org.sushi.shared.enums.KartenTyp;
import static org.junit.jupiter.api.Assertions.*;

class KartenCompleteTest {

    // ============================================================
    // Maki Tests
    // ============================================================
    @Test
    void testMaki_1Rolle() {
        Maki maki = new Maki(1);
        assertEquals(1, maki.getRollen());
        assertEquals(KartenTyp.MAKI, maki.getTyp());
        assertEquals("Maki (1 Rollen)", maki.getName());
    }

    @Test
    void testMaki_2Rollen() {
        Maki maki = new Maki(2);
        assertEquals(2, maki.getRollen());
        assertEquals("Maki (2 Rollen)", maki.getName());
    }

    @Test
    void testMaki_3Rollen() {
        Maki maki = new Maki(3);
        assertEquals(3, maki.getRollen());
        assertEquals("Maki (3 Rollen)", maki.getName());
    }

    @Test
    void testMaki_Invalid_Throws() {
        assertThrows(IllegalArgumentException.class, () -> new Maki(0));
        assertThrows(IllegalArgumentException.class, () -> new Maki(4));
    }

    @Test
    void testMaki_ToString() {
        Maki maki = new Maki(2);
        assertTrue(maki.toString().contains("2"));
    }

    // ============================================================
    // Tempura Tests
    // ============================================================
    @Test
    void testTempura() {
        Tempura tempura = new Tempura();
        assertEquals(KartenTyp.TEMPURA, tempura.getTyp());
        assertEquals("Tempura", tempura.getName());
        assertEquals(0, tempura.berechnePunkte(null));
    }

    // ============================================================
    // Sashimi Tests
    // ============================================================
    @Test
    void testSashimi() {
        Sashimi sashimi = new Sashimi();
        assertEquals(KartenTyp.SASHIMI, sashimi.getTyp());
        assertEquals("Sashimi", sashimi.getName());
        assertEquals(0, sashimi.berechnePunkte(null));
    }

    // ============================================================
    // Wasabi Tests
    // ============================================================
    @Test
    void testWasabi() {
        Wasabi wasabi = new Wasabi();
        assertEquals(KartenTyp.WASABI, wasabi.getTyp());
        assertEquals("Wasabi", wasabi.getName());
        assertEquals(0, wasabi.berechnePunkte(null));
    }

    // ============================================================
    // Pudding Tests
    // ============================================================
    @Test
    void testPudding() {
        Pudding pudding = new Pudding();
        assertEquals(KartenTyp.PUDDING, pudding.getTyp());
        assertEquals("Pudding", pudding.getName());
        assertEquals(0, pudding.berechnePunkte(null));
    }

    // ============================================================
    // Teigtasche Tests
    // ============================================================
    @Test
    void testTeigtasche() {
        Teigtasche t = new Teigtasche();
        assertEquals(KartenTyp.TEIGTASCHE, t.getTyp());
        assertEquals("Teigtasche", t.getName());
        assertEquals(0, t.berechnePunkte(null));
    }

    // ============================================================
    // Staebchen Tests
    // ============================================================
    @Test
    void testStaebchen() {
        Staebchen s = new Staebchen();
        assertEquals(KartenTyp.STAEBCHE, s.getTyp());
        assertEquals("Stäbchen", s.getName());
        assertEquals(0, s.berechnePunkte(null));
    }

    // ============================================================
    // Nigiri Tests
    // ============================================================
    @Test
    void testNigiri_Lachs() {
        Nigiri n = new Nigiri(NigiriTyp.LACHS);
        assertEquals(NigiriTyp.LACHS, n.getNigiriTyp());
        assertEquals(2, n.getWert());
        assertEquals(2, n.berechnePunkte(null));
    }

    @Test
    void testNigiri_Thunfisch() {
        Nigiri n = new Nigiri(NigiriTyp.THUNFISCH);
        assertEquals(3, n.getWert());
        assertEquals(3, n.berechnePunkte(null));
    }

    @Test
    void testNigiri_Ei() {
        Nigiri n = new Nigiri(NigiriTyp.EI);
        assertEquals(1, n.getWert());
        assertEquals(1, n.berechnePunkte(null));
    }

    @Test
    void testNigiriTyp_Values() {
        assertEquals(2, NigiriTyp.LACHS.getPunkte());
        assertEquals(3, NigiriTyp.THUNFISCH.getPunkte());
        assertEquals(1, NigiriTyp.EI.getPunkte());
    }
}
