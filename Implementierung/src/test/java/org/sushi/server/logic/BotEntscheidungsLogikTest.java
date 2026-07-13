package org.sushi.server.logic;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.*;
import org.sushi.shared.model.karten.*;
import org.sushi.shared.enums.KartenTyp;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class BotEntscheidungsLogikTest {

    private BotEntscheidungsLogik logic;
    private Spieler bot;
    private List<Spieler> alleSpieler;

    @BeforeEach
    void setUp() {
        logic = new BotEntscheidungsLogik();
        bot = new Spieler("Bot_1", "Bot", "Einfach", "hash123456", "bot@test.com");
        bot.setIstBot(true);
        alleSpieler = Arrays.asList(bot);
    }

    @Test
    void testConstructor() {
        assertNotNull(logic);
    }

    @Test
    void testBotEinfach_WaehltKarte() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, false);
        assertNotNull(gewaehlt);
        assertTrue(bot.getHand().getKarten().contains(gewaehlt));
    }

    @Test
    void testBotEinfach_KeineKarten_ReturnsNull() {
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, false);
        assertNull(gewaehlt);
    }

    @Test
    void testBotKomplex_WaehltKarte() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNotNull(gewaehlt);
        assertTrue(bot.getHand().getKarten().contains(gewaehlt));
    }

    @Test
    void testBotKomplex_KeineKarten_ReturnsNull() {
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNull(gewaehlt);
    }

    @Test
    void testBotKomplex_WasabiMitNigiri() {
        bot.getHand().karteHinzufuegen(new Wasabi());
        bot.getHand().karteHinzufuegen(new Nigiri(NigiriTyp.LACHS));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNotNull(gewaehlt);
        assertEquals(KartenTyp.WASABI, gewaehlt.getTyp());
    }

    @Test
    void testBotKomplex_PuddingRound3() {
        bot.getHand().karteHinzufuegen(new Pudding());
        bot.getHand().karteHinzufuegen(new Maki(1));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 3, 1, true);
        assertNotNull(gewaehlt);
    }

    @Test
    void testAutomatischeWahl_ErsteKarte() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        Karte gewaehlt = logic.automatischeWahl(bot);
        assertNotNull(gewaehlt);
    }

    @Test
    void testAutomatischeWahl_KeineKarten_ReturnsNull() {
        Karte gewaehlt = logic.automatischeWahl(bot);
        assertNull(gewaehlt);
    }
}
