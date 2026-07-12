package org.sushi.server.logic;

import org.sushi.shared.model.Hand;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

import java.util.ArrayList;
import java.util.List;

/**
 * Verwaltet die Weitergabe der Karten nach jedem Zug.
 * <p>
 * Die Karten werden an den linken Nachbarn weitergegeben.
 * Dies entspricht der Regel des Sushi Go!-Spiels, bei dem nach jedem Zug
 * die verbleibenden Karten an den Spieler links weitergegeben werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Spieler
 * @see Hand
 * @see Karte
 */
public class Kartenweitergabe {

    /**
     * Gibt die Karten aller Spieler an den linken Nachbarn weiter.
     * <p>
     * Spieler 0 bekommt von Spieler 1, Spieler 1 von Spieler 2, etc.
     * Der letzte Spieler bekommt von Spieler 0.
     * </p>
     *
     * @param spieler Liste der Spieler (2-5 Spieler)
     * @throws IllegalArgumentException wenn weniger als 2 Spieler vorhanden sind
     */
    public void gebeKartenWeiter(List<Spieler> spieler) {
        if (spieler == null || spieler.size() < 2) {
            throw new IllegalArgumentException("Mindestens 2 Spieler benoetigt fuer Weitergabe!");
        }

        System.out.println("\n--- Kartenweitergabe (nach links) ---");

        // Aktuelle Haende speichern
        List<Hand> haende = new ArrayList<>();
        for (Spieler s : spieler) {
            haende.add(s.getHand());
            System.out.println("  " + s.getBenutzername() + " gibt " +
                    s.getHand().getAnzahlKarten() + " Karten weiter");
        }

        // Nach links weitergeben (Index 0 bekommt von Index 1)
        for (int i = 0; i < spieler.size(); i++) {
            int vonIndex = (i + 1) % spieler.size(); // Linker Nachbar
            List<Karte> neueKarten = haende.get(vonIndex).getKarten();
            spieler.get(i).setHand(new Hand(neueKarten));
            System.out.println("  " + spieler.get(i).getBenutzername() +
                    " erhaelt " + neueKarten.size() + " Karten von " +
                    spieler.get(vonIndex).getBenutzername());
        }
    }

    /**
     * Gibt die Karten an den linken Nachbarn weiter, aber nur fuer einen bestimmten Spieler.
     * <p>
     * Diese Methode ist fuer Einzeloperationen gedacht, wenn nur zwei Spieler
     * betroffen sind.
     * </p>
     *
     * @param spieler Der Spieler, der die Karten erhaelt
     * @param vonSpieler Der Spieler, der die Karten gibt
     * @throws IllegalArgumentException wenn einer der Spieler null ist
     */
    public void gebeKartenWeiter(Spieler spieler, Spieler vonSpieler) {
        if (spieler == null || vonSpieler == null) {
            throw new IllegalArgumentException("Spieler duerfen nicht null sein!");
        }

        List<Karte> neueKarten = vonSpieler.getHand().getKarten();
        spieler.setHand(new Hand(neueKarten));

        System.out.println("  " + spieler.getBenutzername() +
                " erhaelt " + neueKarten.size() + " Karten von " +
                vonSpieler.getBenutzername());
    }
}