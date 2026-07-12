package org.sushi.shared.model;

import java.util.*;

/**
 * Repraesentiert ein Spiel Sushi Go!
 * <p>
 * Diese Klasse ist die zentrale Steuerungseinheit fuer ein laufendes Spiel.
 * Sie verwaltet die Spieler, die aktuelle Runde, den aktuellen Zug und
 * den Spielstatus. Die Klasse synchronisiert sich mit der zugehoerigen
 * {@link SpielSession}.
 * </p>
 * <p>
 * Ein Spiel durchlaeuft verschiedene Status:
 * <ul>
 *   <li>WAITING - Warten auf Spieleraktionen</li>
 *   <li>REVEAL - Karten werden aufgedeckt</li>
 *   <li>NEW_ROUND - Neue Runde beginnt</li>
 *   <li>GAME_END - Spiel ist beendet</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 11.0
 * @see Spieler
 * @see SpielSession
 * @see KartenDeck
 */
public class Spiel {

    // ============================================================
    // FELDER
    // ============================================================

    private final List<Spieler> spieler;
    private int aktuelleRunde = 1;
    private int aktuellerZug = 1;
    private int kartenProSpieler = 0;
    private String status = "WAITING";
    private SpielSession session;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    /**
     * Konstruktor fuer ein neues Spiel.
     *
     * @param spieler Die Liste der Spieler (2-5 Spieler)
     * @throws IllegalArgumentException wenn die Spieleranzahl ausserhalb des Bereichs liegt
     */
    public Spiel(List<Spieler> spieler) {
        if (spieler == null || spieler.size() < 2 || spieler.size() > 5) {
            throw new IllegalArgumentException("Spiel benoetigt 2 bis 5 Spieler (gemass /LB60/)");
        }
        this.spieler = new ArrayList<>(spieler);
        System.out.println("Spiel erstellt mit " + spieler.size() + " Spielern");
    }

    // ============================================================
    // SPIEL-STEUERUNG
    // ============================================================

    /**
     * Startet das Spiel.
     * <p>
     * Setzt den Status auf "WAITING", die aktuelle Runde auf 1 und
     * den aktuellen Zug auf 1. Die Anzahl der Karten pro Spieler wird
     * basierend auf der Spieleranzahl ermittelt.
     * </p>
     */
    public void starteSpiel() {
        System.out.println("=== [Spiel] starteSpiel ===");

        this.kartenProSpieler = KartenDeck.getKartenProSpieler(spieler.size());
        System.out.println("Karten pro Spieler: " + kartenProSpieler);

        this.status = "WAITING";
        this.aktuelleRunde = 1;
        this.aktuellerZug = 1;

        if (session != null) {
            updateSessionStatus(session);
        }

        System.out.println("Spiel gestartet!");
    }

    // ============================================================
    // SESSION-SYNCHRONISATION
    // ============================================================

    /**
     * Setzt die zugehoerige Spiel-Session.
     *
     * @param session Die Spiel-Session
     */
    public void setSession(SpielSession session) {
        this.session = session;
        if (session != null) {
            updateSessionStatus(session);
        }
    }

    /**
     * Aktualisiert den Status der Spiel-Session.
     *
     * @param session Die Spiel-Session
     */
    public void updateSessionStatus(SpielSession session) {
        if (session == null) return;
        session.setSpielStatus(this.status);
        session.setAktuelleRunde(this.aktuelleRunde);
        session.setAktuellerZug(this.aktuellerZug);
        session.setMaxZuegeProRunde(this.kartenProSpieler);
    }

    // ============================================================
    // GETTER
    // ============================================================

    /**
     * Gibt die Liste der Spieler zurueck.
     *
     * @return Eine Kopie der Spielerliste
     */
    public List<Spieler> getSpieler() {
        return new ArrayList<>(spieler);
    }

    /**
     * Gibt die aktuelle Runde zurueck.
     *
     * @return Die aktuelle Runde
     */
    public int getAktuelleRunde() {
        return aktuelleRunde;
    }

    /**
     * Gibt den aktuellen Zug zurueck.
     *
     * @return Der aktuelle Zug
     */
    public int getAktuellerZug() {
        return aktuellerZug;
    }

    /**
     * Gibt die Anzahl der Karten pro Spieler zurueck.
     *
     * @return Die Anzahl der Karten pro Spieler
     */
    public int getKartenProSpieler() {
        return kartenProSpieler;
    }

    /**
     * Gibt den aktuellen Spielstatus zurueck.
     *
     * @return Der Spielstatus als String
     */
    public String getStatus() {
        return status;
    }

    /**
     * Setzt den Spielstatus.
     *
     * @param status Der neue Spielstatus
     */
    public void setStatus(String status) {
        this.status = status;
    }
}