package org.sushi.shared.model;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Verwaltet eine Spielsession fuer einen Raum.
 * <p>
 * Diese Klasse ist die zentrale Verwaltungseinheit fuer ein laufendes Spiel.
 * Sie speichert alle spielbezogenen Daten wie Spieler, Kartenwahlen,
 * Runden, Timer und Spielstatus. Die Session wird waehrend des gesamten
 * Spiels aktiv gehalten und synchronisiert den Spielzustand zwischen
 * Client und Server.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 12.0 - Mit Gewinner und Punktestaenden
 * @see Spieler
 * @see Runde
 * @see Karte
 */
public class SpielSession {

    // ============================================================
    // FELDER
    // ============================================================

    private final String raumId;
    private final String raumName;
    private final Map<String, Spieler> spieler;
    private final List<String> spielerReihenfolge;
    private final Map<Integer, Map<String, String>> gewaehlteKarten;
    private Map<String, String> kartenFuerEnthuellung;
    private Map<String, String> letzteAngezeigteKarten;
    private final List<Runde> runden;

    private int aktuelleRunde;
    private int aktuellerZug;
    private int maxZuegeProRunde;
    private String spielStatus;
    private int timerSekunden;
    private boolean aktiv;

    // Neu: Fuer Spielende
    private String gewinner;
    private Map<String, Integer> punktestaende;

    private static final int MAX_TIMER_SEKUNDEN = 30;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    /**
     * Konstruktor fuer eine neue Spielsession.
     *
     * @param raumId Die ID des Raums
     * @param raumName Der Name des Raums
     */
    public SpielSession(String raumId, String raumName) {
        this.raumId = raumId;
        this.raumName = raumName;
        this.spieler = new LinkedHashMap<>();
        this.spielerReihenfolge = new ArrayList<>();
        this.gewaehlteKarten = new ConcurrentHashMap<>();
        this.kartenFuerEnthuellung = new HashMap<>();
        this.letzteAngezeigteKarten = new HashMap<>();
        this.runden = new ArrayList<>();
        this.aktuelleRunde = 1;
        this.aktuellerZug = 1;
        this.spielStatus = "WAITING";
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        this.aktiv = true;
        this.gewinner = null;
        this.punktestaende = new HashMap<>();

        this.gewaehlteKarten.put(1, new ConcurrentHashMap<>());

        System.out.println("SpielSession erstellt: " + raumName);
    }

    // ============================================================
    // SPIELER-VERWALTUNG
    // ============================================================

    /**
     * Fuegt einen Spieler zur Session hinzu oder aktualisiert ihn.
     *
     * @param spieler Der hinzuzufuegende Spieler
     */
    public void addSpieler(Spieler spieler) {
        if (spieler == null) return;
        if (!this.spieler.containsKey(spieler.getId())) {
            this.spieler.put(spieler.getId(), spieler);
            if (!this.spielerReihenfolge.contains(spieler.getId())) {
                this.spielerReihenfolge.add(spieler.getId());
            }
            System.out.println("Spieler hinzugefuegt: " + spieler.getBenutzername());
        } else {
            // Spieler aktualisieren (z.B. nach Neuverteilung)
            this.spieler.put(spieler.getId(), spieler);
            System.out.println("Spieler aktualisiert: " + spieler.getBenutzername());
        }
    }

    /**
     * Entfernt einen Spieler aus der Session.
     *
     * @param spielerId Die ID des zu entfernenden Spielers
     */
    public void removeSpieler(String spielerId) {
        Spieler entfernt = this.spieler.remove(spielerId);
        if (entfernt != null) {
            this.spielerReihenfolge.remove(spielerId);
            System.out.println("Spieler entfernt: " + entfernt.getBenutzername());
        }
    }

    /**
     * Gibt die Spieler in der ursprünglichen Reihenfolge zurueck.
     *
     * @return Liste der Spieler in der Reihenfolge des Beitritts
     */
    public List<Spieler> getSpielerInReihenfolge() {
        List<Spieler> result = new ArrayList<>();
        for (String id : spielerReihenfolge) {
            Spieler s = spieler.get(id);
            if (s != null) result.add(s);
        }
        return result;
    }

    /**
     * Gibt die Map aller Spieler zurueck.
     *
     * @return Map mit Spieler-ID und Spieler-Objekt
     */
    public Map<String, Spieler> getSpieler() {
        return spieler;
    }

    /**
     * Gibt die Anzahl der Spieler zurueck.
     *
     * @return Die Anzahl der Spieler
     */
    public int getSpielerAnzahl() {
        return spieler.size();
    }

    /**
     * Gibt die IDs aller Spieler zurueck.
     *
     * @return Liste der Spieler-IDs
     */
    public List<String> getSpielerIds() {
        return new ArrayList<>(spieler.keySet());
    }

    // ============================================================
    // KARTENAUSWAHL
    // ============================================================

    /**
     * Gibt die Map aller gewaehlten Karten zurueck.
     *
     * @return Map mit Zugnummer und gewaehlten Karten
     */
    public Map<Integer, Map<String, String>> getGewaehlteKarten() {
        return gewaehlteKarten;
    }

    /**
     * Speichert die Kartenwahl eines Spielers.
     *
     * @param spielerId Die ID des Spielers
     * @param kartenName Der Name der gewaehlten Karte
     * @param zug Der aktuelle Zug
     * @return true, wenn die Wahl erfolgreich gespeichert wurde
     */
    public boolean karteWaehlen(String spielerId, String kartenName, int zug) {
        if (!spieler.containsKey(spielerId)) {
            System.err.println("Spieler nicht in Session: " + spielerId);
            return false;
        }

        gewaehlteKarten.computeIfAbsent(zug, k -> new ConcurrentHashMap<>())
                .put(spielerId, kartenName);
        System.out.println("Karte gespeichert: " + spielerId + " -> " + kartenName);
        return true;
    }

    /**
     * Prueft, ob ein Spieler bereits gewaehlt hat.
     *
     * @param spielerId Die ID des Spielers
     * @param zug Der aktuelle Zug
     * @return true, wenn der Spieler bereits gewaehlt hat
     */
    public boolean spielerHatGewaehlt(String spielerId, int zug) {
        Map<String, String> karten = gewaehlteKarten.get(zug);
        return karten != null && karten.containsKey(spielerId);
    }

    /**
     * Prueft, ob alle Spieler gewaehlt haben.
     *
     * @param zug Der aktuelle Zug
     * @return true, wenn alle Spieler gewaehlt haben
     */
    public boolean alleSpielerHabenGewaehlt(int zug) {
        Map<String, String> karten = gewaehlteKarten.get(zug);
        return karten != null && karten.size() >= spieler.size();
    }

    /**
     * Gibt die Anzahl der Spieler zurueck, die im aktuellen Zug gewaehlt haben.
     *
     * @param zug Der aktuelle Zug
     * @return Die Anzahl der Spieler, die gewaehlt haben
     */
    public int getAnzahlGewaehlt(int zug) {
        Map<String, String> karten = gewaehlteKarten.get(zug);
        return karten != null ? karten.size() : 0;
    }

    /**
     * Gibt die Spieler zurueck, die noch nicht gewaehlt haben.
     *
     * @param zug Der aktuelle Zug
     * @return Liste der Spieler-IDs ohne Wahl
     */
    public List<String> getSpielerOhneWahl(int zug) {
        List<String> result = new ArrayList<>();
        Map<String, String> wahlen = gewaehlteKarten.getOrDefault(zug, new HashMap<>());
        for (String spielerId : spieler.keySet()) {
            if (!wahlen.containsKey(spielerId)) {
                result.add(spielerId);
            }
        }
        return result;
    }

    /**
     * Gibt die gewaehlten Karten fuer einen bestimmten Zug zurueck.
     *
     * @param zug Der Zug
     * @return Map mit Spieler-ID und Kartenname
     */
    public Map<String, String> getKartenFuerZug(int zug) {
        return gewaehlteKarten.getOrDefault(zug, new HashMap<>());
    }

    /**
     * Gibt die aktuellen Karten mit Spielernamen zurueck.
     *
     * @return Map mit Spielername und Kartenname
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

    /**
     * Loescht die gewaehlten Karten fuer einen bestimmten Zug.
     *
     * @param zug Der Zug
     */
    public void clearChoicesForTurn(int zug) {
        gewaehlteKarten.remove(zug);
        System.out.println("Wahlen fuer Zug " + zug + " geloescht");
    }

    /**
     * Setzt die Wahlen fuer den aktuellen Zug zurueck.
     */
    public void resetChoicesForCurrentTurn() {
        gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
        System.out.println("Choices reset for turn " + aktuellerZug);
    }

    // ============================================================
    // ENTHUELLUNG
    // ============================================================

    /**
     * Setzt die Karten fuer die Enthuellung.
     *
     * @param karten Map mit Spielername und Kartenname
     */
    public void setGewaehlteKartenFuerEnthuellung(Map<String, String> karten) {
        this.kartenFuerEnthuellung = new HashMap<>(karten);
        this.letzteAngezeigteKarten = new HashMap<>(karten);
        System.out.println("Karten fuer Enthuellung gespeichert: " + karten.size() + " Karten");
    }

    /**
     * Gibt die Karten fuer die Enthuellung zurueck.
     *
     * @return Map mit Spielername und Kartenname
     */
    public Map<String, String> getGewaehlteKartenFuerEnthuellung() {
        return kartenFuerEnthuellung != null ? new HashMap<>(kartenFuerEnthuellung) : Map.of();
    }

    /**
     * Loescht die Enthuellungs-Karten.
     */
    public void clearEnthuellung() {
        this.kartenFuerEnthuellung = new HashMap<>();
        System.out.println("Enthuellung geloescht");
    }

    /**
     * Gibt die zuletzt angezeigten Karten zurueck.
     *
     * @return Map mit Spielername und Kartenname
     */
    public Map<String, String> getLetzteAngezeigteKarten() {
        if (kartenFuerEnthuellung != null && !kartenFuerEnthuellung.isEmpty()) {
            return new HashMap<>(kartenFuerEnthuellung);
        }
        if (letzteAngezeigteKarten != null && !letzteAngezeigteKarten.isEmpty()) {
            return new HashMap<>(letzteAngezeigteKarten);
        }
        return getAktuelleKartenMitNamen();
    }

    /**
     * Loescht die zuletzt angezeigten Karten.
     */
    public void clearLetzteAngezeigteKarten() {
        this.letzteAngezeigteKarten = new HashMap<>();
    }

    // ============================================================
    // RUNDEN
    // ============================================================

    /**
     * Fuegt eine Runde zur Session hinzu.
     *
     * @param runde Die hinzuzufuegende Runde
     */
    public void addRunde(Runde runde) {
        if (runde != null) {
            this.runden.add(runde);
            System.out.println("Runde " + runde.getRundenNummer() + " gespeichert");
        }
    }

    /**
     * Gibt alle Runden zurueck.
     *
     * @return Liste aller Runden
     */
    public List<Runde> getRunden() {
        return new ArrayList<>(runden);
    }

    // ============================================================
    // STEUERUNG
    // ============================================================

    /**
     * Geht zum naechsten Zug ueber.
     */
    public void naechsterZug() {
        aktuellerZug++;
        resetTimer();
        gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
        kartenFuerEnthuellung = new HashMap<>();
        System.out.println("Naechster Zug: " + aktuellerZug);
    }

    /**
     * Geht zur naechsten Runde ueber.
     */
    public void naechsteRunde() {
        aktuelleRunde++;
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        gewaehlteKarten.put(1, new ConcurrentHashMap<>());
        kartenFuerEnthuellung = new HashMap<>();
        letzteAngezeigteKarten = new HashMap<>();
        resetTimer();
        System.out.println("Naechste Runde: " + aktuelleRunde);
    }

    // ============================================================
    // TIMER
    // ============================================================

    /**
     * Gibt die verbleibenden Timer-Sekunden zurueck.
     *
     * @return Die verbleibenden Sekunden
     */
    public int getTimerSekunden() { return timerSekunden; }

    /**
     * Setzt die Timer-Sekunden.
     *
     * @param timerSekunden Die neuen Sekunden (0-30)
     */
    public void setTimerSekunden(int timerSekunden) {
        this.timerSekunden = Math.max(0, Math.min(timerSekunden, MAX_TIMER_SEKUNDEN));
    }

    /**
     * Dekrementiert den Timer um 1 Sekunde.
     */
    public void decrementTimer() {
        if (timerSekunden > 0) timerSekunden--;
    }

    /**
     * Setzt den Timer auf den Maximalwert zurueck.
     */
    public void resetTimer() {
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        System.out.println("Timer zurueckgesetzt auf " + MAX_TIMER_SEKUNDEN + "s");
    }

    /**
     * Gibt die maximale Timer-Dauer zurueck.
     *
     * @return Die maximale Timer-Dauer
     */
    public int getMaxTimerSekunden() { return MAX_TIMER_SEKUNDEN; }

    // ============================================================
    // SESSION-STATUS
    // ============================================================

    /**
     * Prueft, ob die Session aktiv ist.
     *
     * @return true, wenn die Session aktiv ist
     */
    public boolean isAktiv() { return aktiv; }

    /**
     * Setzt den Aktiv-Status der Session.
     *
     * @param aktiv true, wenn die Session aktiv sein soll
     */
    public void setAktiv(boolean aktiv) { this.aktiv = aktiv; }

    // ============================================================
    // GETTER/SETTER
    // ============================================================

    /**
     * Gibt die Raum-ID zurueck.
     *
     * @return Die Raum-ID
     */
    public String getRaumId() { return raumId; }

    /**
     * Gibt den Raum-Namen zurueck.
     *
     * @return Der Raum-Name
     */
    public String getRaumName() { return raumName; }

    /**
     * Gibt die aktuelle Runde zurueck.
     *
     * @return Die aktuelle Runde
     */
    public int getAktuelleRunde() { return aktuelleRunde; }

    /**
     * Setzt die aktuelle Runde.
     *
     * @param runde Die neue Runde
     */
    public void setAktuelleRunde(int runde) { this.aktuelleRunde = runde; }

    /**
     * Gibt den aktuellen Zug zurueck.
     *
     * @return Der aktuelle Zug
     */
    public int getAktuellerZug() { return aktuellerZug; }

    /**
     * Setzt den aktuellen Zug.
     *
     * @param zug Der neue Zug
     */
    public void setAktuellerZug(int zug) { this.aktuellerZug = zug; }

    /**
     * Gibt die maximale Anzahl der Zuege pro Runde zurueck.
     *
     * @return Die maximale Anzahl der Zuege
     */
    public int getMaxZuegeProRunde() { return maxZuegeProRunde; }

    /**
     * Setzt die maximale Anzahl der Zuege pro Runde.
     *
     * @param max Die neue maximale Anzahl
     */
    public void setMaxZuegeProRunde(int max) { this.maxZuegeProRunde = max; }

    /**
     * Gibt den Spielstatus zurueck.
     *
     * @return Der Spielstatus
     */
    public String getSpielStatus() { return spielStatus; }

    /**
     * Setzt den Spielstatus.
     *
     * @param status Der neue Spielstatus
     */
    public void setSpielStatus(String status) {
        this.spielStatus = status;
        if ("REVEAL".equals(status) || "GAME_END".equals(status)) {
            setTimerSekunden(0);
        }
        System.out.println("Spielstatus: " + status);
    }

    // ============================================================
    // GEWINNER UND PUNKTESTAENDE
    // ============================================================

    /**
     * Gibt den Gewinner des Spiels zurueck.
     *
     * @return Der Name des Gewinners
     */
    public String getGewinner() {
        return gewinner;
    }

    /**
     * Setzt den Gewinner des Spiels.
     *
     * @param gewinner Der Name des Gewinners
     */
    public void setGewinner(String gewinner) {
        this.gewinner = gewinner;
        System.out.println("Gewinner gesetzt: " + gewinner);
    }

    /**
     * Gibt die Punktestaende aller Spieler zurueck.
     *
     * @return Map mit Spielername und Punkten
     */
    public Map<String, Integer> getPunktestaende() {
        return punktestaende != null ? new HashMap<>(punktestaende) : new HashMap<>();
    }

    /**
     * Setzt die Punktestaende aller Spieler.
     *
     * @param punktestaende Map mit Spielername und Punkten
     */
    public void setPunktestaende(Map<String, Integer> punktestaende) {
        this.punktestaende = punktestaende != null ? new HashMap<>(punktestaende) : new HashMap<>();
        System.out.println("Punktestaende gesetzt: " + this.punktestaende);
    }

    /**
     * Fuegt einen Punktestand fuer einen Spieler hinzu oder aktualisiert ihn.
     *
     * @param spielerName Der Name des Spielers
     * @param punkte Die Punkte des Spielers
     */
    public void addPunktestand(String spielerName, int punkte) {
        if (punktestaende == null) {
            punktestaende = new HashMap<>();
        }
        punktestaende.put(spielerName, punkte);
    }

    // ============================================================
    // TO-STRING
    // ============================================================

    /**
     * Gibt eine String-Repraesentation der Spielsession zurueck.
     *
     * @return Die String-Repraesentation
     */
    @Override
    public String toString() {
        return "SpielSession{" +
                "raumName='" + raumName + '\'' +
                ", spieler=" + spieler.size() +
                ", runde=" + aktuelleRunde +
                ", zug=" + aktuellerZug +
                ", status='" + spielStatus + '\'' +
                ", timer=" + timerSekunden + 's' +
                ", gewinner='" + gewinner + '\'' +
                '}';
    }
}