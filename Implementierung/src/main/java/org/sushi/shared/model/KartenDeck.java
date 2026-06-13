package org.sushi.shared.model;

import org.sushi.shared.model.karten.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Verwaltet das Kartendeck für Sushi Go!
 * Erstellt alle Karten und mischt sie.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class KartenDeck {

    /** Liste aller Karten im Deck */
    private List<Karte> karten;

    /**
     * Erstellt ein neues Kartendeck mit allen Karten
     */
    public KartenDeck() {
        karten = new ArrayList<>();
        erstelleAlleKarten();
    }

    /**
     * Erstellt alle Karten gemäß der Sushi Go! Regeln
     */
    private void erstelleAlleKarten() {
        // Maki Karten (12 Stück)
        for (int i = 0; i < 6; i++) {
            karten.add(new Maki(1));  // 6x Maki mit 1 Rolle
        }
        for (int i = 0; i < 4; i++) {
            karten.add(new Maki(2));  // 4x Maki mit 2 Rollen
        }
        for (int i = 0; i < 2; i++) {
            karten.add(new Maki(3));  // 2x Maki mit 3 Rollen
        }

        // Tempura Karten (8 Stück)
        for (int i = 0; i < 8; i++) {
            karten.add(new Tempura());
        }

        // Sashimi Karten (8 Stück)
        for (int i = 0; i < 8; i++) {
            karten.add(new Sashimi());
        }

        // Wasabi Karten (6 Stück)
        for (int i = 0; i < 6; i++) {
            karten.add(new Wasabi());
        }

        // Nigiri Karten (10 Stück)
        for (int i = 0; i < 5; i++) {
            karten.add(new Nigiri(NigiriTyp.LACHS));     // 5x Lachs (2 Punkte)
        }
        for (int i = 0; i < 3; i++) {
            karten.add(new Nigiri(NigiriTyp.THUNFISCH)); // 3x Thunfisch (3 Punkte)
        }
        for (int i = 0; i < 2; i++) {
            karten.add(new Nigiri(NigiriTyp.EI));        // 2x Ei (1 Punkt)
        }

        // Pudding Karten (6 Stück)
        for (int i = 0; i < 6; i++) {
            karten.add(new Pudding());
        }

        // Teigtasche Karten (8 Stück)
        for (int i = 0; i < 8; i++) {
            karten.add(new Teigtasche());
        }

        // Stäbchen Karten (4 Stück)
        for (int i = 0; i < 4; i++) {
            karten.add(new Staebchen());
        }

        System.out.println("Kartendeck erstellt mit " + karten.size() + " Karten");
    }

    /**
     * Mischt das Deck
     */
    public void mischen() {
        Collections.shuffle(karten);
        System.out.println("Deck wurde gemischt");
    }

    /**
     * Gibt die Anzahl der verbleibenden Karten zurück
     *
     * @return Anzahl der Karten
     */
    public int getAnzahlKarten() {
        return karten.size();
    }

    /**
     * Zieht eine Karte vom Deck
     *
     * @return Die gezogene Karte oder null, wenn kein Karten mehr da sind
     */
    public Karte zieheKarte() {
        if (karten.isEmpty()) {
            return null;
        }
        return karten.remove(0);
    }

    /**
     * Zieht mehrere Karten vom Deck
     *
     * @param anzahl Anzahl der zu ziehenden Karten
     * @return Liste der gezogenen Karten
     */
    public List<Karte> zieheKarten(int anzahl) {
        List<Karte> gezogeneKarten = new ArrayList<>();
        for (int i = 0; i < anzahl; i++) {
            Karte karte = zieheKarte();
            if (karte == null) {
                break;
            }
            gezogeneKarten.add(karte);
        }
        return gezogeneKarten;
    }

    /**
     * Gibt eine Kopie aller Karten zurück
     *
     * @return Liste aller Karten
     */
    public List<Karte> getAlleKarten() {
        return new ArrayList<>(karten);
    }

    /**
     * Setzt ein neues Deck (für neue Runde)
     */
    public void neuesDeck() {
        karten.clear();
        erstelleAlleKarten();
        mischen();
    }
}