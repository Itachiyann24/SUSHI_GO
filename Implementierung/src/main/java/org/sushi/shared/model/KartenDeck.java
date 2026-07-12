package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Erzeugt und verwaltet den Kartenstapel für Sushi Go!
 *
 * @author SEP Gruppe 06
 * @version 11.0
 */
public class KartenDeck {

    public static List<Karte> erstelleDeck(int spielerAnzahl) {
        if (spielerAnzahl < 2 || spielerAnzahl > 5) {
            throw new IllegalArgumentException("Spieleranzahl muss zwischen 2 und 5 liegen! (gemäß /LB60/)");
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

        // STÄBCHEN - 4-6 Karten
        int staebchenAnzahl = (spielerAnzahl <= 3) ? 4 : 6;
        for (int i = 0; i < staebchenAnzahl; i++) {
            deck.add(new DummyKarte("Stäbchen", KartenTyp.STAEBCHE));
        }

        Collections.shuffle(deck);

        System.out.println("📊 [KartenDeck] " + deck.size() + " Karten für " + spielerAnzahl + " Spieler erstellt");
        return deck;
    }

    public static List<List<Karte>> verteileKarten(List<Karte> deck, int spielerAnzahl) {
        if (deck == null || deck.isEmpty()) {
            throw new IllegalArgumentException("Deck darf nicht leer sein!");
        }

        int kartenProSpieler = getKartenProSpieler(spielerAnzahl);
        int gesamtKarten = spielerAnzahl * kartenProSpieler;

        if (deck.size() < gesamtKarten) {
            System.err.println("⚠️ [KartenDeck] Nicht genug Karten im Deck: " + deck.size() + " < " + gesamtKarten);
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

        System.out.println("📊 [KartenDeck] " + kartenProSpieler + " Karten pro Spieler verteilt");
        return haende;
    }

    public static int getKartenProSpieler(int spielerAnzahl) {
        switch (spielerAnzahl) {
            case 2: return 10;
            case 3: return 9;
            case 4: return 8;
            case 5: return 7;
            default: throw new IllegalArgumentException("Ungültige Spieleranzahl: " + spielerAnzahl);
        }
    }

    public static int getGesamtKartenAnzahl(int spielerAnzahl) {
        return spielerAnzahl * getKartenProSpieler(spielerAnzahl);
    }
}