package org.sushi.shared.model;

import org.junit.jupiter.api.Test;
import org.sushi.shared.enums.KartenTyp;
import static org.junit.jupiter.api.Assertions.*;

class DummyKarteTest {

    @Test
    void testConstructorWithStringTyp() {
        DummyKarte karte = new DummyKarte("TestKarte", "maki");
        assertEquals("TestKarte", karte.getName());
        assertEquals(KartenTyp.MAKI, karte.getTyp());
    }

    @Test
    void testConstructorWithKartenTyp() {
        DummyKarte karte = new DummyKarte("TestKarte", KartenTyp.NIGIRI);
        assertEquals("TestKarte", karte.getName());
        assertEquals(KartenTyp.NIGIRI, karte.getTyp());
    }

    @Test
    void testConstructorWithWert() {
        DummyKarte karte = new DummyKarte("TestKarte", KartenTyp.NIGIRI, 3);
        assertEquals("TestKarte", karte.getName());
        assertEquals(KartenTyp.NIGIRI, karte.getTyp());
        assertEquals(3, karte.getWert());
    }

    @Test
    void testBerechnePunkte() {
        DummyKarte karte = new DummyKarte("Test", KartenTyp.MAKI, 5);
        assertEquals(5, karte.berechnePunkte(null));
    }

    @Test
    void testToString() {
        DummyKarte karte = new DummyKarte("TestKarte", KartenTyp.MAKI);
        assertEquals("TestKarte", karte.toString());
    }

    @Test
    void testEqualsSameObject() {
        DummyKarte karte = new DummyKarte("Test", KartenTyp.MAKI);
        assertEquals(karte, karte);
    }

    @Test
    void testEqualsDifferentObjectsSameName() {
        DummyKarte karte1 = new DummyKarte("Test", KartenTyp.MAKI);
        DummyKarte karte2 = new DummyKarte("Test", KartenTyp.NIGIRI);
        assertEquals(karte1, karte2);
    }

    @Test
    void testEqualsDifferentObjectsDifferentName() {
        DummyKarte karte1 = new DummyKarte("Test1", KartenTyp.MAKI);
        DummyKarte karte2 = new DummyKarte("Test2", KartenTyp.MAKI);
        assertNotEquals(karte1, karte2);
    }

    @Test
    void testEqualsWithNull() {
        DummyKarte karte = new DummyKarte("Test", KartenTyp.MAKI);
        assertNotEquals(null, karte);
    }

    @Test
    void testHashCode() {
        DummyKarte karte = new DummyKarte("Test", KartenTyp.MAKI);
        assertNotNull(karte.hashCode());
    }

    @Test
    void testGetTypFromStringMaki() {
        DummyKarte karte = new DummyKarte("Maki Test", "maki");
        assertEquals(KartenTyp.MAKI, karte.getTyp());
    }

    @Test
    void testGetTypFromStringTempura() {
        DummyKarte karte = new DummyKarte("Tempura Test", "tempura");
        assertEquals(KartenTyp.TEMPURA, karte.getTyp());
    }

    @Test
    void testGetTypFromStringSashimi() {
        DummyKarte karte = new DummyKarte("Sashimi Test", "sashimi");
        assertEquals(KartenTyp.SASHIMI, karte.getTyp());
    }

    @Test
    void testGetTypFromStringNigiri() {
        DummyKarte karte = new DummyKarte("Nigiri Test", "nigiri");
        assertEquals(KartenTyp.NIGIRI, karte.getTyp());
    }

    @Test
    void testGetTypFromStringWasabi() {
        DummyKarte karte = new DummyKarte("Wasabi Test", "wasabi");
        assertEquals(KartenTyp.WASABI, karte.getTyp());
    }

    @Test
    void testGetTypFromStringPudding() {
        DummyKarte karte = new DummyKarte("Pudding Test", "pudding");
        assertEquals(KartenTyp.PUDDING, karte.getTyp());
    }

    @Test
    void testGetTypFromStringStaebchen() {
        DummyKarte karte = new DummyKarte("Staebchen Test", "staebchen");
        assertEquals(KartenTyp.STAEBCHE, karte.getTyp());
    }

    @Test
    void testGetTypFromStringTeigtasche() {
        DummyKarte karte = new DummyKarte("Teigtasche Test", "teigtasche");
        assertEquals(KartenTyp.TEIGTASCHE, karte.getTyp());
    }

    @Test
    void testGetTypFromStringDefault() {
        DummyKarte karte = new DummyKarte("Unknown Test", "unknown");
        assertEquals(KartenTyp.MAKI, karte.getTyp());
    }
}
