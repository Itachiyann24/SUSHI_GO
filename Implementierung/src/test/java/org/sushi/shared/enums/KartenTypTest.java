package org.sushi.sahred.enums;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for KartenTyp Enum.
 * 
 * equivalent Classes:
 * 1. All 8 Type of Card exist
 * 2. Enum isn't null
 */


public class KartenTypTest {

    @Test
    public void testAlleKartenTypenExistieren() {
        assertEquals(8, KartenTyp.values().length);
    }

    @Test
    public void testMakiExists() {
        assertNotNull(KartenTyp.MAKI);
    }

    @Test
    public void testNigiriExists() {
        assertNotNull(KartenTyp.NIGIRI);
    }

    @Test
    public void testTempuraExists(){
        assertNotNull(KartenTyp.TEMPURA);
    }

    @Test
    public void testSashimiExists(){
        assertNotNull(KartenTyp.SASHIMI);
    }

    @Test
    public void testTeigtascheExists(){
        assertNotNull(KartenTyp.TEIGTASCHE);
    }

    @Test
    public void testPuddingExists(){
        assertNotNull(KartenTyp.PUDDING);
    }


    @Test
    public void testWasabiExists(){
        assertNotNull(KartenTyp.WASABI);
    }

    @Test
    public void testStaebchenExists(){
        assertNotNull(KartenTyp.STAEBCHEN);
    }
}