package org.sushi.shared.model;

import org.junit.jupiter.api.Test;
import org.sushi.server.logic.BotEntscheidungsLogik;
import org.sushi.server.logic.Kartenweitergabe;
import org.sushi.server.logic.PunkteBerechnung;
import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.karten.Maki;
import org.sushi.shared.model.karten.Nigiri;
import org.sushi.shared.model.karten.NigiriTyp;
import org.sushi.shared.model.karten.Sashimi;
import org.sushi.shared.model.karten.Tempura;
import org.sushi.shared.model.karten.Teigtasche;
import org.sushi.shared.model.karten.Wasabi;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelLogicTest {

    private Spieler spieler(String name) {
        String uname = name.length() < 3 ? name + "_pl" : name;
        return new Spieler(uname, "Vor", "Nach", "geheim123", name + "@mail.com");
    }

    // ============================================================
    // Runde - Wertung
    // ============================================================

    @Test
    void testRunde_TempuraPaar_Gibt5Punkte() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(a, new Tempura());
        runde.karteAusspielen(a, new Tempura());
        runde.werteRundeAus();
        assertEquals(5, a.getPunkte());
        assertTrue(runde.istBeendet());
    }

    @Test
    void testRunde_EinzelnesTempura_GibtKeinePunkte() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(a, new Tempura());
        runde.werteRundeAus();
        assertEquals(0, a.getPunkte());
    }

    @Test
    void testRunde_SashimiTripel_Gibt10Punkte() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(a, new Sashimi());
        runde.karteAusspielen(a, new Sashimi());
        runde.karteAusspielen(a, new Sashimi());
        runde.werteRundeAus();
        assertEquals(10, a.getPunkte());
    }

    @Test
    void testRunde_NigiriMitWasabi_Verdreifacht() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(a, new Wasabi());
        runde.karteAusspielen(a, new Nigiri(NigiriTyp.LACHS)); // 2 * 3 = 6
        runde.werteRundeAus();
        assertEquals(6, a.getPunkte());
    }

    @Test
    void testRunde_NigiriOhneWasabi_Normal() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(a, new Nigiri(NigiriTyp.THUNFISCH)); // 3
        runde.werteRundeAus();
        assertEquals(3, a.getPunkte());
    }

    @Test
    void testRunde_Teigtaschen_Progressiv() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        // 3 Teigtaschen -> 6 Punkte
        runde.karteAusspielen(a, new Teigtasche());
        runde.karteAusspielen(a, new Teigtasche());
        runde.karteAusspielen(a, new Teigtasche());
        runde.werteRundeAus();
        assertEquals(6, a.getPunkte());
    }

    @Test
    void testRunde_Teigtaschen_MehrAls5_Gibt15() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        for (int i = 0; i < 6; i++) {
            runde.karteAusspielen(a, new Teigtasche());
        }
        runde.werteRundeAus();
        assertEquals(15, a.getPunkte());
    }

    @Test
    void testRunde_Maki_ErsterUndZweiterPlatz() {
        Spieler a = spieler("Alice");
        Spieler b = spieler("Bob");
        Runde runde = new Runde(1, List.of(a, b));
        runde.karteAusspielen(a, new Maki(3)); // meiste -> 6
        runde.karteAusspielen(b, new Maki(1)); // zweitmeiste -> 3
        runde.werteRundeAus();
        assertEquals(6, a.getPunkte());
        assertEquals(3, b.getPunkte());
    }

    @Test
    void testRunde_Maki_Gleichstand_TeiltPunkte() {
        Spieler a = spieler("Alice");
        Spieler b = spieler("Bob");
        Runde runde = new Runde(1, List.of(a, b));
        runde.karteAusspielen(a, new Maki(2));
        runde.karteAusspielen(b, new Maki(2));
        runde.werteRundeAus();
        assertEquals(3, a.getPunkte()); // 6 / 2
        assertEquals(3, b.getPunkte());
    }

    @Test
    void testRunde_Maki_KeineRollen_KeinePunkte() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(a, new Tempura());
        runde.werteRundeAus();
        assertEquals(0, a.getPunkte());
    }

    // ============================================================
    // Runde - Ablauf / Getter
    // ============================================================

    @Test
    void testRunde_IstRundeBeendet_LeereHand() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        assertTrue(runde.istRundeBeendet());
    }

    @Test
    void testRunde_IstRundeBeendet_MitKarten() {
        Spieler a = spieler("Alice");
        a.getHand().karteHinzufuegen(new Tempura());
        Runde runde = new Runde(1, List.of(a));
        assertFalse(runde.istRundeBeendet());
    }

    @Test
    void testRunde_AlleSpielerHabenGewaehlt() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        assertFalse(runde.alleSpielerHabenGewaehlt());
        runde.karteAusspielen(a, new Tempura());
        assertTrue(runde.alleSpielerHabenGewaehlt());
    }

    @Test
    void testRunde_SpieleZug_MitKartenGibtWeiter() {
        Spieler a = spieler("Alice");
        Spieler b = spieler("Bob");
        a.getHand().karteHinzufuegen(new Tempura());
        a.getHand().karteHinzufuegen(new Sashimi());
        b.getHand().karteHinzufuegen(new Maki(1));
        b.getHand().karteHinzufuegen(new Wasabi());
        Runde runde = new Runde(1, List.of(a, b));
        boolean beendet = runde.spieleZug(new Kartenweitergabe());
        assertFalse(beendet);
        assertEquals(1, runde.getAktuellerZug());
    }

    @Test
    void testRunde_SpieleZug_LeereHandBeendet() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        assertTrue(runde.spieleZug(new Kartenweitergabe()));
        assertTrue(runde.istBeendet());
    }

    @Test
    void testRunde_GetterUndKartenProSpieler() {
        assertEquals(10, new Runde(1, List.of(spieler("a"), spieler("b"))).getKartenProSpieler());
        assertEquals(9, new Runde(1, List.of(spieler("a"), spieler("b"), spieler("c"))).getKartenProSpieler());
        assertEquals(8, new Runde(1, List.of(spieler("a"), spieler("b"), spieler("c"), spieler("d"))).getKartenProSpieler());
        assertEquals(7, new Runde(1, List.of(spieler("a"), spieler("b"), spieler("c"), spieler("d"), spieler("e"))).getKartenProSpieler());
        Runde einer = new Runde(1, List.of(spieler("a")));
        assertEquals(8, einer.getKartenProSpieler()); // default
        assertEquals(1, einer.getRundenNummer());
        assertEquals(1, einer.getSpieler().size());
        einer.naechsterZug();
        assertEquals(1, einer.getAktuellerZug());
        assertNotNull(einer.toString());
    }

    @Test
    void testRunde_GetAusgespielteKarten() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(a, new Tempura());
        assertEquals(1, runde.getAusgespielteKarten(a).size());
        assertEquals(1, runde.getAlleAusgespielteKarten().get(a).size());
        assertTrue(runde.getAusgespielteKarten(spieler("Unbekannt")).isEmpty());
    }

    @Test
    void testRunde_KarteAusspielen_UnbekannterSpieler() {
        Spieler a = spieler("Alice");
        Spieler neu = spieler("Neu");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(neu, new Tempura()); // legt neue Liste an
        assertEquals(1, runde.getAusgespielteKarten(neu).size());
    }

    // ============================================================
    // PunkteBerechnung
    // ============================================================

    @Test
    void testPunkte_WerteRundeAus_NullWirftException() {
        assertThrows(IllegalArgumentException.class, () -> new PunkteBerechnung().werteRundeAus(null));
    }

    @Test
    void testPunkte_WerteRundeAus_LeereSpieler() {
        Runde leere = new Runde(1, new ArrayList<>());
        assertDoesNotThrow(() -> new PunkteBerechnung().werteRundeAus(leere));
    }

    @Test
    void testPunkte_WerteRundeAus_Vollständig() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(a, new Tempura());
        runde.karteAusspielen(a, new Tempura());
        runde.karteAusspielen(a, new Wasabi());
        runde.karteAusspielen(a, new Nigiri(NigiriTyp.EI));
        new PunkteBerechnung().werteRundeAus(runde);
        assertTrue(a.getPunkte() > 0);
    }

    @Test
    void testPunkte_PuddingBonus_MaxUndMin() {
        Spieler a = spieler("Alice");
        Spieler b = spieler("Bob");
        Runde runde = new Runde(1, List.of(a, b));
        runde.karteAusspielen(a, new DummyKarte("Pudding", KartenTyp.PUDDING));
        runde.karteAusspielen(a, new DummyKarte("Pudding", KartenTyp.PUDDING));
        // b hat keine Puddings -> min
        new PunkteBerechnung().berechnePuddingBonus(List.of(a, b), List.of(runde));
        assertEquals(6, a.getPunkte());
        assertEquals(-6, b.getPunkte());
    }

    @Test
    void testPunkte_PuddingBonus_Gleichstand_KeinMalus() {
        Spieler a = spieler("Alice");
        Spieler b = spieler("Bob");
        Runde runde = new Runde(1, List.of(a, b));
        runde.karteAusspielen(a, new DummyKarte("Pudding", KartenTyp.PUDDING));
        runde.karteAusspielen(b, new DummyKarte("Pudding", KartenTyp.PUDDING));
        new PunkteBerechnung().berechnePuddingBonus(List.of(a, b), List.of(runde));
        assertEquals(6, a.getPunkte());
        assertEquals(6, b.getPunkte());
    }

    @Test
    void testPunkte_PuddingBonus_KeinePuddings() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        runde.karteAusspielen(a, new Tempura());
        new PunkteBerechnung().berechnePuddingBonus(List.of(a), List.of(runde));
        assertEquals(0, a.getPunkte());
    }

    @Test
    void testPunkte_PuddingBonus_NullOderLeer() {
        PunkteBerechnung pb = new PunkteBerechnung();
        assertDoesNotThrow(() -> pb.berechnePuddingBonus(null, List.of()));
        assertDoesNotThrow(() -> pb.berechnePuddingBonus(List.of(spieler("a")), new ArrayList<>()));
    }

    @Test
    void testPunkte_Teigtaschen_MehrAls5() {
        Spieler a = spieler("Alice");
        Runde runde = new Runde(1, List.of(a));
        for (int i = 0; i < 7; i++) {
            runde.karteAusspielen(a, new Teigtasche());
        }
        new PunkteBerechnung().werteRundeAus(runde);
        assertEquals(15 + 2 * 5, a.getPunkte());
    }

    // ============================================================
    // BotEntscheidungsLogik
    // ============================================================

    @Test
    void testBot_LeereHand_GibtNull() {
        Spieler bot = spieler("Bot_1");
        assertNull(new BotEntscheidungsLogik().entscheide(bot, List.of(bot), 1, 0, false));
    }

    @Test
    void testBot_Zufaellig_GibtKarte() {
        Spieler bot = spieler("Bot_1");
        bot.getHand().karteHinzufuegen(new Tempura());
        Karte gewaehlt = new BotEntscheidungsLogik().entscheide(bot, List.of(bot), 1, 0, false);
        assertNotNull(gewaehlt);
    }

    @Test
    void testBot_Strategisch_WasabiVorNigiri() {
        Spieler bot = spieler("Bot_1");
        bot.getHand().karteHinzufuegen(new Wasabi());
        bot.getHand().karteHinzufuegen(new Nigiri(NigiriTyp.LACHS));
        Karte gewaehlt = new BotEntscheidungsLogik().entscheide(bot, List.of(bot), 1, 0, true);
        assertEquals(KartenTyp.WASABI, gewaehlt.getTyp());
    }

    @Test
    void testBot_Strategisch_PuddingInRunde3() {
        Spieler bot = spieler("Bot_1");
        bot.getHand().karteHinzufuegen(new DummyKarte("Pudding", KartenTyp.PUDDING));
        bot.getHand().karteHinzufuegen(new Sashimi());
        Karte gewaehlt = new BotEntscheidungsLogik().entscheide(bot, List.of(bot), 3, 0, true);
        assertEquals(KartenTyp.PUDDING, gewaehlt.getTyp());
    }

    @Test
    void testBot_Strategisch_MakiInRunde2() {
        Spieler bot = spieler("Bot_1");
        bot.getHand().karteHinzufuegen(new Maki(2));
        bot.getHand().karteHinzufuegen(new Sashimi());
        Karte gewaehlt = new BotEntscheidungsLogik().entscheide(bot, List.of(bot), 2, 0, true);
        assertEquals(KartenTyp.MAKI, gewaehlt.getTyp());
    }

    @Test
    void testBot_Strategisch_Teigtasche() {
        Spieler bot = spieler("Bot_1");
        bot.getHand().karteHinzufuegen(new Teigtasche());
        bot.getHand().karteHinzufuegen(new Sashimi());
        Karte gewaehlt = new BotEntscheidungsLogik().entscheide(bot, List.of(bot), 1, 0, true);
        assertEquals(KartenTyp.TEIGTASCHE, gewaehlt.getTyp());
    }

    @Test
    void testBot_Strategisch_HochwertigesNigiri() {
        Spieler bot = spieler("Bot_1");
        bot.getHand().karteHinzufuegen(new Nigiri(NigiriTyp.EI));
        bot.getHand().karteHinzufuegen(new Nigiri(NigiriTyp.THUNFISCH));
        Karte gewaehlt = new BotEntscheidungsLogik().entscheide(bot, List.of(bot), 1, 0, true);
        assertEquals(KartenTyp.NIGIRI, gewaehlt.getTyp());
        assertEquals(3, gewaehlt.getWert());
    }

    @Test
    void testBot_Strategisch_Staebchen() {
        Spieler bot = spieler("Bot_1");
        bot.getHand().karteHinzufuegen(new DummyKarte("Staebchen", KartenTyp.STAEBCHE));
        bot.getHand().karteHinzufuegen(new Sashimi());
        Karte gewaehlt = new BotEntscheidungsLogik().entscheide(bot, List.of(bot), 1, 0, true);
        assertEquals(KartenTyp.STAEBCHE, gewaehlt.getTyp());
    }

    @Test
    void testBot_Strategisch_FallbackZufaellig() {
        Spieler bot = spieler("Bot_1");
        bot.getHand().karteHinzufuegen(new Sashimi());
        Karte gewaehlt = new BotEntscheidungsLogik().entscheide(bot, List.of(bot), 1, 5, true);
        assertNotNull(gewaehlt);
    }

    @Test
    void testBot_AutomatischeWahl() {
        Spieler bot = spieler("Bot_1");
        assertNull(new BotEntscheidungsLogik().automatischeWahl(bot));
        Tempura t = new Tempura();
        bot.getHand().karteHinzufuegen(t);
        assertSame(t, new BotEntscheidungsLogik().automatischeWahl(bot));
    }

    @Test
    void testBot_EntscheideFuerBot_KomplexUndEinfach() {
        Spieler bot = spieler("Bot_1");
        bot.getHand().karteHinzufuegen(new Sashimi());
        BotEntscheidungsLogik logik = new BotEntscheidungsLogik();
        assertNotNull(logik.entscheideFuerBot(bot, List.of(bot), 1, 0, "KOMPLEX"));
        assertNotNull(logik.entscheideFuerBot(bot, List.of(bot), 1, 0, "EINFACH"));
    }

    // ============================================================
    // KartenDeck
    // ============================================================

    @Test
    void testDeck_ErstelleDeck_Gueltig() {
        for (int n = 2; n <= 5; n++) {
            List<Karte> deck = KartenDeck.erstelleDeck(n);
            assertFalse(deck.isEmpty());
        }
    }

    @Test
    void testDeck_ErstelleDeck_Ungueltig() {
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.erstelleDeck(1));
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.erstelleDeck(6));
    }

    @Test
    void testDeck_VerteileKarten_Normal() {
        List<Karte> deck = KartenDeck.erstelleDeck(2);
        List<List<Karte>> haende = KartenDeck.verteileKarten(deck, 2);
        assertEquals(2, haende.size());
        assertEquals(10, haende.get(0).size());
    }

    @Test
    void testDeck_VerteileKarten_NullOderLeer() {
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.verteileKarten(null, 2));
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.verteileKarten(new ArrayList<>(), 2));
    }

    @Test
    void testDeck_VerteileKarten_ErgaenztDummies() {
        List<Karte> kleinesDeck = new ArrayList<>();
        kleinesDeck.add(new DummyKarte("Tempura", KartenTyp.TEMPURA));
        List<List<Karte>> haende = KartenDeck.verteileKarten(kleinesDeck, 2);
        assertEquals(2, haende.size());
    }

    @Test
    void testDeck_GetKartenProSpieler() {
        assertEquals(10, KartenDeck.getKartenProSpieler(2));
        assertEquals(9, KartenDeck.getKartenProSpieler(3));
        assertEquals(8, KartenDeck.getKartenProSpieler(4));
        assertEquals(7, KartenDeck.getKartenProSpieler(5));
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.getKartenProSpieler(1));
    }

    @Test
    void testDeck_GetGesamtKartenAnzahl() {
        assertEquals(20, KartenDeck.getGesamtKartenAnzahl(2));
        assertEquals(32, KartenDeck.getGesamtKartenAnzahl(4));
    }

    // ============================================================
    // DummyKarte
    // ============================================================

    @Test
    void testDummy_StringKonstruktor_TypErkennung() {
        assertEquals(KartenTyp.MAKI, new DummyKarte("x", "maki").getTyp());
        assertEquals(KartenTyp.TEMPURA, new DummyKarte("x", "tempura").getTyp());
        assertEquals(KartenTyp.SASHIMI, new DummyKarte("x", "sashimi").getTyp());
        assertEquals(KartenTyp.NIGIRI, new DummyKarte("x", "nigiri").getTyp());
        assertEquals(KartenTyp.WASABI, new DummyKarte("x", "wasabi").getTyp());
        assertEquals(KartenTyp.PUDDING, new DummyKarte("x", "pudding").getTyp());
        assertEquals(KartenTyp.STAEBCHE, new DummyKarte("x", "staebchen").getTyp());
        assertEquals(KartenTyp.TEIGTASCHE, new DummyKarte("x", "dumpling").getTyp());
        assertEquals(KartenTyp.MAKI, new DummyKarte("x", "unbekannt").getTyp());
    }

    @Test
    void testDummy_WertAusName() {
        assertEquals(2, new DummyKarte("Nigiri Lachs", "nigiri").berechnePunkte(null));
        assertEquals(3, new DummyKarte("Nigiri Thunfisch", "nigiri").berechnePunkte(null));
        assertEquals(1, new DummyKarte("Nigiri Ei", "nigiri").berechnePunkte(null));
        assertEquals(0, new DummyKarte("Tempura", "tempura").berechnePunkte(null));
    }

    @Test
    void testDummy_WertKonstruktor() {
        DummyKarte k = new DummyKarte("Spezial", KartenTyp.MAKI, 7);
        assertEquals(7, k.berechnePunkte(null));
        assertEquals("Spezial", k.toString());
    }

    @Test
    void testDummy_EqualsUndHashCode() {
        DummyKarte a = new DummyKarte("Maki", KartenTyp.MAKI);
        DummyKarte b = new DummyKarte("Maki", KartenTyp.MAKI);
        DummyKarte c = new DummyKarte("Sashimi", KartenTyp.SASHIMI);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertEquals(a, a);
        assertNotEquals(a, null);
        assertNotEquals(a, "kein Karte");
    }
}
