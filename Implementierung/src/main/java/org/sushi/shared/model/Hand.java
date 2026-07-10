package org.sushi.shared.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Repraesentiert die Hand eines Spielers.
 *
 * @author SEP Gruppe 06
 * @version 11.0
 */
public class Hand {

    private final List<Karte> karten;

    public Hand() {
        this.karten = new ArrayList<>();
    }

    public Hand(List<Karte> karten) {
        this.karten = new ArrayList<>();
        if (karten != null) {
            this.karten.addAll(karten);
        }
    }

    public void karteHinzufuegen(Karte karte) {
        if (karte == null) {
            throw new IllegalArgumentException("Karte darf nicht null sein!");
        }
        karten.add(karte);
    }

    public void kartenHinzufuegen(List<Karte> neueKarten) {
        if (neueKarten != null) {
            karten.addAll(neueKarten);
        }
    }

    public boolean karteEntfernen(Karte karte) {
        if (karte == null) {
            throw new IllegalArgumentException("Karte darf nicht null sein!");
        }
        return karten.remove(karte);
    }

    public Karte karteEntfernen(String kartenName) {
        if (kartenName == null || kartenName.isEmpty()) {
            return null;
        }
        for (int i = 0; i < karten.size(); i++) {
            Karte k = karten.get(i);
            if (k != null && k.getName() != null && k.getName().equals(kartenName)) {
                return karten.remove(i);
            }
        }
        return null;
    }

    public boolean enthaeltKarte(String kartenName) {
        if (kartenName == null || kartenName.isEmpty()) {
            return false;
        }
        for (Karte k : karten) {
            if (k != null && k.getName() != null && k.getName().equals(kartenName)) {
                return true;
            }
        }
        return false;
    }

    public boolean enthaeltKarte(Karte karte) {
        if (karte == null) {
            return false;
        }
        return karten.contains(karte);
    }

    public List<Karte> getKarten() {
        return new ArrayList<>(karten);
    }

    public int getAnzahlKarten() {
        return karten.size();
    }

    public boolean isEmpty() {
        return karten.isEmpty();
    }

    public void clear() {
        karten.clear();
    }

    @Override
    public String toString() {
        return "Hand{" +
                "anzahlKarten=" + karten.size() +
                ", karten=" + karten +
                '}';
    }
}