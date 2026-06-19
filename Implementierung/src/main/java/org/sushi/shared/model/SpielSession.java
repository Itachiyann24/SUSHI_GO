package org.sushi.shared.model;

import org.sushi.shared.model.Spieler;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Verwaltet eine Spielsession für einen Raum.
 * Speichert die gewählten Karten der Spieler pro Zug.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class SpielSession {

    private final String raumId;
    private final String raumName;
    private final Map<String, Spieler> spieler;
    private final Map<Integer, Map<String, String>> gewaehlteKarten;
    private Map<String, String> kartenFuerEnthuellung;  // NEU
    private int aktuelleRunde;
    private int aktuellerZug;
    private String spielStatus;

    /**
     * Konstruktor für eine neue Spielsession.
     *
     * @param raumId   Die ID des Raums
     * @param raumName Der Name des Raums
     */
    public SpielSession(String raumId, String raumName) {
        this.raumId = raumId;
        this.raumName = raumName;
        this.spieler = new ConcurrentHashMap<>();
        this.gewaehlteKarten = new ConcurrentHashMap<>();
        this.kartenFuerEnthuellung = new HashMap<>();
        this.aktuelleRunde = 1;
        this.aktuellerZug = 1;
        this.spielStatus = "WAITING";
    }

    /**
     * Fügt einen Spieler zur Session hinzu.
     *
     * @param spieler Der Spieler
     */
    public void addSpieler(Spieler spieler) {
        this.spieler.put(spieler.getId(), spieler);
        System.out.println("Spieler " + spieler.getBenutzername() + " zur Session hinzugefügt");
    }

    /**
     * Entfernt einen Spieler aus der Session.
     *
     * @param spielerId Die ID des Spielers
     */
    public void removeSpieler(String spielerId) {
        Spieler entfernt = this.spieler.remove(spielerId);
        if (entfernt != null) {
            System.out.println("Spieler " + entfernt.getBenutzername() + " aus Session entfernt");
        }
    }

    /**
     * Speichert die gewählte Karte eines Spielers für einen bestimmten Zug.
     *
     * @param spielerId  Die ID des Spielers
     * @param kartenName Der Name der gewählten Karte
     * @param zug        Die Zugnummer
     */
    public void karteWaehlen(String spielerId, String kartenName, int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            gewaehlteKarten.put(zug, new ConcurrentHashMap<>());
        }
        gewaehlteKarten.get(zug).put(spielerId, kartenName);
        System.out.println("Spieler " + spielerId + " wählt Karte: " + kartenName + " (Zug " + zug + ")");
    }

    /**
     * Prüft, ob alle Spieler ihre Karte für einen Zug gewählt haben.
     *
     * @param zug Die Zugnummer
     * @return true wenn alle gewählt haben
     */
    public boolean alleSpielerHabenGewaehlt(int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            return false;
        }
        return gewaehlteKarten.get(zug).size() >= spieler.size();
    }

    /**
     * Gibt die gewählten Karten für einen Zug zurück.
     *
     * @param zug Die Zugnummer
     * @return Map von Spieler-ID zu Kartenname
     */
    public Map<String, String> getKartenFuerZug(int zug) {
        return gewaehlteKarten.getOrDefault(zug, new HashMap<>());
    }

    /**
     * Gibt die gewählten Karten für den aktuellen Zug zurück (mit Spielernamen).
     *
     * @return Map von Spielername zu Kartenname
     */
    public Map<String, String> getAktuelleKartenMitNamen() {
        Map<String, String> result = new HashMap<>();
        Map<String, String> karten = gewaehlteKarten.get(aktuellerZug);

        if (karten != null) {
            for (Map.Entry<String, String> entry : karten.entrySet()) {
                Spieler spieler = this.spieler.get(entry.getKey());
                if (spieler != null) {
                    result.put(spieler.getBenutzername(), entry.getValue());
                }
            }
        }
        return result;
    }

    // ========== NEUE METHODEN FÜR SYNCHRONISATION ==========

    /**
     * Setzt die Auswahl für den aktuellen Zug zurück (für neuen Durchgang).
     */
    public void resetChoicesForCurrentTurn() {
        gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
        System.out.println("Auswahl für Zug " + aktuellerZug + " zurückgesetzt");
    }

    /**
     * Gibt die Anzahl der Spieler zurück, die bereits gewählt haben.
     *
     * @param zug Die Zugnummer
     * @return Anzahl der Spieler die gewählt haben
     */
    public int getAnzahlGewaehlt(int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            return 0;
        }
        return gewaehlteKarten.get(zug).size();
    }

    /**
     * Setzt die Karten für die Enthüllung.
     *
     * @param karten Map von Spielername zu Kartenname
     */
    public void setGewaehlteKartenFuerEnthuellung(Map<String, String> karten) {
        this.kartenFuerEnthuellung = new HashMap<>(karten);
        System.out.println("Karten für Enthüllung gespeichert: " + karten);
    }

    /**
     * Gibt die Karten für die Enthüllung zurück.
     *
     * @return Map von Spielername zu Kartenname
     */
    public Map<String, String> getGewaehlteKartenFuerEnthuellung() {
        return kartenFuerEnthuellung != null ? new HashMap<>(kartenFuerEnthuellung) : Map.of();
    }

    /**
     * Löscht die Karten für die Enthüllung (nach der Anzeige).
     */
    public void clearEnthuellung() {
        kartenFuerEnthuellung = new HashMap<>();
    }

    // ========== EXISTIERENDE METHODEN ==========

    /**
     * Geht zum nächsten Zug über.
     */
    public void naechsterZug() {
        aktuellerZug++;
        System.out.println("Nächster Zug: " + aktuellerZug);
    }

    /**
     * Geht zur nächsten Runde über.
     */
    public void naechsteRunde() {
        aktuelleRunde++;
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        kartenFuerEnthuellung = new HashMap<>();
        System.out.println("Nächste Runde: " + aktuelleRunde);
    }

    /**
     * Setzt die Session zurück (für neuen Versuch).
     */
    public void reset() {
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        kartenFuerEnthuellung = new HashMap<>();
        System.out.println("Session wurde zurückgesetzt");
    }

    /**
     * Gibt die Anzahl der Spieler zurück.
     *
     * @return Anzahl der Spieler
     */
    public int getSpielerAnzahl() {
        return spieler.size();
    }

    /**
     * Gibt die Raum-ID zurück.
     *
     * @return Die Raum-ID
     */
    public String getRaumId() {
        return raumId;
    }

    /**
     * Gibt den Raumnamen zurück.
     *
     * @return Der Raumname
     */
    public String getRaumName() {
        return raumName;
    }

    /**
     * Gibt die aktuelle Runde zurück.
     *
     * @return Die aktuelle Runde
     */
    public int getAktuelleRunde() {
        return aktuelleRunde;
    }

    /**
     * Setzt die aktuelle Runde.
     *
     * @param aktuelleRunde Die neue Runde
     */
    public void setAktuelleRunde(int aktuelleRunde) {
        this.aktuelleRunde = aktuelleRunde;
    }

    /**
     * Gibt den aktuellen Zug zurück.
     *
     * @return Der aktuelle Zug
     */
    public int getAktuellerZug() {
        return aktuellerZug;
    }

    /**
     * Setzt den aktuellen Zug.
     *
     * @param aktuellerZug Der neue Zug
     */
    public void setAktuellerZug(int aktuellerZug) {
        this.aktuellerZug = aktuellerZug;
    }

    /**
     * Gibt den Spielstatus zurück.
     *
     * @return Der Spielstatus
     */
    public String getSpielStatus() {
        return spielStatus;
    }

    /**
     * Setzt den Spielstatus.
     *
     * @param spielStatus Der neue Status (WAITING, CARD_SELECTION, ROUND_END, GAME_END)
     */
    public void setSpielStatus(String spielStatus) {
        this.spielStatus = spielStatus;
        System.out.println("Spielstatus: " + spielStatus);
    }

    /**
     * Gibt alle Spieler zurück.
     *
     * @return Map von Spieler-ID zu Spieler
     */
    public Map<String, Spieler> getSpieler() {
        return new HashMap<>(spieler);
    }

    /**
     * Prüft, ob die Session leer ist.
     *
     * @return true wenn keine Spieler vorhanden
     */
    public boolean isEmpty() {
        return spieler.isEmpty();
    }
}