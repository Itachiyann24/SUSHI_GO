package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Erzeugt und verwaltet den Kartenstapel fuer Sushi Go!
 * <p>
 * Diese Klasse ist verantwortlich fuer die Erstellung des Karten-Decks
 * basierend auf der Anzahl der Spieler. Sie stellt sicher, dass das Deck
 * den Regeln von Sushi Go! entspricht und die richtige Anzahl von Karten
 * jedes Typs enthaelt.
 * </p>
 * <p>
 * Die Kartenverteilung erfolgt gemass den Spielregeln:
 * <ul>
 *   <li>2 Spieler: 10 Karten pro Spieler</li>
 *   <li>3 Spieler: 9 Karten pro Spieler</li>
 *   <li>4 Spieler: 8 Karten pro Spieler</li>
 *   <li>5 Spieler: 7 Karten pro Spieler</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 11.0
 * @see Karte
 * @see KartenTyp
 * @see DummyKarte
 */
public class KartenDeck {

    /**
     * Erstellt ein neues Karten-Deck basierend auf der Spieleranzahl.
     * <p>
     * Das Deck enthaelt die folgenden Karten in variabler Anzahl:
     * <ul>
     *   <li>MAKI: 8 + (spielerAnzahl - 2) * 2</li>
     *   <li>TEMPURA: 8-10</li>
     *   <li>SASHIMI: 6-8</li>
     *   <li>NIGIRI: 8-10 (mit verschiedenen Werten)</li>
     *   <li>WASABI: 4-6</li>
     *   <li>PUDDING: 6-8</li>
     *   <li>TEIGTASCHE: 6-8</li>
     *   <li>STAEBCHE: 4-6</li>
     * </ul>
     * </p>
     *
     * @param spielerAnzahl Die Anzahl der Spieler (2-5)
     * @return Ein gemischtes Karten-Deck
     * @throws IllegalArgumentException wenn die Spieleranzahl ausserhalb des Bereichs liegt
     */
    public static List<Karte> erstelleDeck(int spielerAnzahl) {
        if (spielerAnzahl < 2 || spielerAnzahl > 5) {
            throw new IllegalArgumentException("Spieleranzahl muss zwischen 2 und 5 liegen! (gemass /LB60/)");
        }

        List<Karte> deck = new ArrayList<>();

        // MAKI - 8-16 Karten
        int makiAnzahl = 8 + (spielerAnzahl - 2) * 2;
        for (int i = 0; i < makiAnzahl; i++) {
            int rollen = (i % 3 == 0) ? 3 : (i % 3 == 1) ? 2 : 1;
            deck.add(new DummyKarte("Maki (" + rollen + " Rollen)", KartenTyp.MAKI));
        }

        // TEMPURA - 8-10 Karten
        int tempuraAnzahl = (spielerAnzahl <= 3) ? 8 : 10;
        for (int i = 0; i < tempuraAnzahl; i++) {
            deck.add(new DummyKarte("Tempura", KartenTyp.TEMPURA));
        }

        // SASHIMI - 6-8 Karten
        int sashimiAnzahl = (spielerAnzahl <= 3) ? 6 : 8;
        for (int i = 0; i < sashimiAnzahl; i++) {
            deck.add(new DummyKarte("Sashimi", KartenTyp.SASHIMI));
        }

        // NIGIRI - 8-10 Karten
        int nigiriAnzahl = (spielerAnzahl <= 3) ? 8 : 10;
        for (int i = 0; i < nigiriAnzahl; i++) {
            if (i % 3 == 0) {
                deck.add(new DummyKarte("Nigiri (EI)", KartenTyp.NIGIRI, 1));
            } else if (i % 3 == 1) {
                deck.add(new DummyKarte("Nigiri (LACHS)", KartenTyp.NIGIRI, 2));
            } else {
                deck.add(new DummyKarte("Nigiri (THUNFISCH)", KartenTyp.NIGIRI, 3));
            }
        }

        // WASABI - 4-6 Karten
        int wasabiAnzahl = (spielerAnzahl <= 3) ? 4 : 6;
        for (int i = 0; i < wasabiAnzahl; i++) {
            deck.add(new DummyKarte("Wasabi", KartenTyp.WASABI));
        }

        // PUDDING - 6-8 Karten
        int puddingAnzahl = (spielerAnzahl <= 3) ? 6 : 8;
        for (int i = 0; i < puddingAnzahl; i++) {
            deck.add(new DummyKarte("Pudding", KartenTyp.PUDDING));
        }

        // TEIGTASCHE - 6-8 Karten
        int teigtascheAnzahl = (spielerAnzahl <= 3) ? 6 : 8;
        for (int i = 0; i < teigtascheAnzahl; i++) {
            deck.add(new DummyKarte("Teigtasche", KartenTyp.TEIGTASCHE));
        }

        // STAEBCHE - 4-6 Karten
        int staebchenAnzahl = (spielerAnzahl <= 3) ? 4 : 6;
        for (int i = 0; i < staebchenAnzahl; i++) {
            deck.add(new DummyKarte("Staebchen", KartenTyp.STAEBCHE));
        }

        Collections.shuffle(deck);

        System.out.println("[KartenDeck] " + deck.size() + " Karten fuer " + spielerAnzahl + " Spieler erstellt");
        return deck;
    }

    /**
     * Verteilt die Karten des Decks an die Spieler.
     * <p>
     * Jeder Spieler erhaelt die gleiche Anzahl an Karten gemass der
     * Spieleranzahl. Falls nicht genug Karten im Deck sind, werden
     * Dummy-Karten ergaenzt.
     * </p>
     *
     * @param deck Das Karten-Deck
     * @param spielerAnzahl Die Anzahl der Spieler
     * @return Eine Liste von Haenden fuer jeden Spieler
     * @throws IllegalArgumentException wenn das Deck leer ist
     */
    public static List<List<Karte>> verteileKarten(List<Karte> deck, int spielerAnzahl) {
        if (deck == null || deck.isEmpty()) {
            throw new IllegalArgumentException("Deck darf nicht leer sein!");
        }

        int kartenProSpieler = getKartenProSpieler(spielerAnzahl);
        int gesamtKarten = spielerAnzahl * kartenProSpieler;

        if (deck.size() < gesamtKarten) {
            System.err.println("[KartenDeck] Nicht genug Karten im Deck: " + deck.size() + " < " + gesamtKarten);
            while (deck.size() < gesamtKarten) {
                deck.add(new DummyKarte("Dummy", KartenTyp.MAKI));
            }
        }

        List<List<Karte>> haende = new ArrayList<>();
        int index = 0;

        for (int i = 0; i < spielerAnzahl; i++) {
            List<Karte> hand = new ArrayList<>();
            for (int j = 0; j < kartenProSpieler && index < deck.size(); j++) {
                hand.add(deck.get(index++));
            }
            haende.add(hand);
        }

        System.out.println("[KartenDeck] " + kartenProSpieler + " Karten pro Spieler verteilt");
        return haende;
    }

    /**
     * Gibt die Anzahl der Karten pro Spieler zurueck.
     *
     * @param spielerAnzahl Die Anzahl der Spieler (2-5)
     * @return Die Anzahl der Karten pro Spieler
     * @throws IllegalArgumentException wenn die Spieleranzahl ungueltig ist
     */
    public static int getKartenProSpieler(int spielerAnzahl) {
        switch (spielerAnzahl) {
            case 2: return 10;
            case 3: return 9;
            case 4: return 8;
            case 5: return 7;
            default: throw new IllegalArgumentException("Ungueltige Spieleranzahl: " + spielerAnzahl);
        }
    }

    /**
     * Gibt die Gesamtanzahl der Karten fuer ein Spiel zurueck.
     *
     * @param spielerAnzahl Die Anzahl der Spieler
     * @return Die Gesamtanzahl der Karten
     */
    public static int getGesamtKartenAnzahl(int spielerAnzahl) {
        return spielerAnzahl * getKartenProSpieler(spielerAnzahl);
    }
}