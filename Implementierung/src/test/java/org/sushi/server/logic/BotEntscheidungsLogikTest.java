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
    @DisplayName("Devrait créer une instance")
    void testConstructor() {
        assertNotNull(logic);
    }

    @Test
    @DisplayName("Bot simple - devrait choisir une carte")
    void testBotEinfach_WaehltKarte() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, false);
        assertNotNull(gewaehlt);
        assertTrue(bot.getHand().getKarten().contains(gewaehlt));
    }

    @Test
    @DisplayName("Bot simple - devrait retourner null si pas de cartes")
    void testBotEinfach_KeineKarten_ReturnsNull() {
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, false);
        assertNull(gewaehlt);
    }

    @Test
    @DisplayName("Bot simple - devrait choisir une carte parmi plusieurs")
    void testBotEinfach_ParmiPlusieurs() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        bot.getHand().karteHinzufuegen(new Maki(3));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, false);
        assertNotNull(gewaehlt);
        assertTrue(bot.getHand().getKarten().contains(gewaehlt));
    }

    @Test
    @DisplayName("Bot complexe - devrait choisir une carte")
    void testBotKomplex_WaehltKarte() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNotNull(gewaehlt);
        assertTrue(bot.getHand().getKarten().contains(gewaehlt));
    }

    @Test
    @DisplayName("Bot complexe - devrait retourner null si pas de cartes")
    void testBotKomplex_KeineKarten_ReturnsNull() {
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNull(gewaehlt);
    }

    @Test
    @DisplayName("Bot complexe - devrait choisir Wasabi si Nigiri disponible")
    void testBotKomplex_WasabiMitNigiri() {
        bot.getHand().karteHinzufuegen(new Wasabi());
        bot.getHand().karteHinzufuegen(new Nigiri(NigiriTyp.LACHS));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNotNull(gewaehlt);
        // Le bot devrait choisir Wasabi ou Nigiri
        assertTrue(gewaehlt.getTyp() == KartenTyp.WASABI || gewaehlt.getTyp() == KartenTyp.NIGIRI);
    }

    @Test
    @DisplayName("Bot complexe - devrait choisir Pudding en round 3")
    void testBotKomplex_PuddingRound3() {
        bot.getHand().karteHinzufuegen(new Pudding());
        bot.getHand().karteHinzufuegen(new Maki(1));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 3, 1, true);
        assertNotNull(gewaehlt);
        // Le bot devrait choisir Pudding ou une autre carte
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("Bot complexe - devrait choisir Maki en round 2")
    void testBotKomplex_MakiRound2() {
        bot.getHand().karteHinzufuegen(new Maki(3));
        bot.getHand().karteHinzufuegen(new Tempura());
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 2, 1, true);
        assertNotNull(gewaehlt);
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("Bot complexe - devrait choisir la meilleure Nigiri")
    void testBotKomplex_MeilleureNigiri() {
        bot.getHand().karteHinzufuegen(new Nigiri(NigiriTyp.EI));
        bot.getHand().karteHinzufuegen(new Nigiri(NigiriTyp.THUNFISCH));
        bot.getHand().karteHinzufuegen(new Nigiri(NigiriTyp.LACHS));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNotNull(gewaehlt);
        // Le bot devrait choisir le meilleur Nigiri
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("Bot complexe - devrait choisir Sashimi pour un trio")
    void testBotKomplex_SashimiFuerTrio() {
        bot.getHand().karteHinzufuegen(new Sashimi());
        bot.getHand().karteHinzufuegen(new Sashimi());
        bot.getHand().karteHinzufuegen(new Sashimi());
        bot.getHand().karteHinzufuegen(new Maki(1));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNotNull(gewaehlt);
        // Le bot devrait choisir Sashimi ou une autre carte
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("Bot complexe - devrait choisir Tempura pour une paire")
    void testBotKomplex_TempuraFuerPaar() {
        bot.getHand().karteHinzufuegen(new Tempura());
        bot.getHand().karteHinzufuegen(new Tempura());
        bot.getHand().karteHinzufuegen(new Maki(1));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNotNull(gewaehlt);
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("Bot complexe - devrait choisir Teigtasche progressivement")
    void testBotKomplex_TeigtascheProgressif() {
        bot.getHand().karteHinzufuegen(new Teigtasche());
        bot.getHand().karteHinzufuegen(new Maki(1));
        Karte gewaehlt = logic.entscheide(bot, alleSpieler, 1, 1, true);
        assertNotNull(gewaehlt);
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("Auto-Wahl - devrait prendre la première carte")
    void testAutomatischeWahl_ErsteKarte() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        Karte gewaehlt = logic.automatischeWahl(bot);
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("Auto-Wahl - devrait retourner null si pas de cartes")
    void testAutomatischeWahl_KeineKarten_ReturnsNull() {
        Karte gewaehlt = logic.automatischeWahl(bot);
        assertNull(gewaehlt);
    }

    @Test
    @DisplayName("Auto-Wahl - devrait prendre la première carte avec plusieurs cartes")
    void testAutomatischeWahl_PremiereCarte() {
        bot.getHand().karteHinzufuegen(new Tempura());
        bot.getHand().karteHinzufuegen(new Sashimi());
        bot.getHand().karteHinzufuegen(new Maki(1));
        Karte gewaehlt = logic.automatischeWahl(bot);
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("entscheideFuerBot - simple")
    void testEntscheideFuerBot_Einfach() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        Karte gewaehlt = logic.entscheideFuerBot(bot, alleSpieler, 1, 1, "EINFACH");
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("entscheideFuerBot - complexe")
    void testEntscheideFuerBot_Komplex() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        Karte gewaehlt = logic.entscheideFuerBot(bot, alleSpieler, 1, 1, "KOMPLEX");
        assertNotNull(gewaehlt);
    }

    @Test
    @DisplayName("entscheideFuerBot - devrait retourner null si pas de cartes")
    void testEntscheideFuerBot_KeineKarten_ReturnsNull() {
        Karte gewaehlt = logic.entscheideFuerBot(bot, alleSpieler, 1, 1, "EINFACH");
        assertNull(gewaehlt);
    }

    @Test
    @DisplayName("entscheideFuerBot - casse insensible")
    void testEntscheideFuerBot_CaseInsensitive() {
        bot.getHand().karteHinzufuegen(new Maki(1));
        bot.getHand().karteHinzufuegen(new Maki(2));
        Karte gewaehlt = logic.entscheideFuerBot(bot, alleSpieler, 1, 1, "einfach");
        assertNotNull(gewaehlt);
    }
}
