package org.sushi.shared.model;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Verwaltet eine Spielsession für einen Raum.
 * Speichert die gewählten Karten der Spieler pro Zug.
 * Alle Spieler wählen simultan - es gibt keine Zugreihenfolge.
 *
 * Enthält jetzt auch den synchronisierten Timer für alle Spieler.
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class SpielSession {

    // ============================================================
    // FELDER
    // ============================================================

    /** Eindeutige ID des Raums */
    private final String raumId;

    /** Name des Raums */
    private final String raumName;

    /** Map mit allen Spielern in der Session (spielerId -> Spieler) */
    private final Map<String, Spieler> spieler;

    /** Liste der Spieler-IDs in Beitrittsreihenfolge */
    private final List<String> spielerReihenfolge;

    /** Map mit gewählten Karten pro Zug (zug -> (spielerId -> kartenName)) */
    private final Map<Integer, Map<String, String>> gewaehlteKarten;

    /** Karten für die Enthüllungsphase */
    private Map<String, String> kartenFuerEnthuellung;

    /** Aktuelle Runde (1-3) */
    private int aktuelleRunde;

    /** Aktueller Zug innerhalb der Runde */
    private int aktuellerZug;

    /** Maximale Anzahl Züge pro Runde (abhängig von der Kartenanzahl) */
    private int maxZuegeProRunde;

    /** Aktueller Spielstatus (WAITING, REVEAL, ROUND_END, GAME_END) */
    private String spielStatus;

    /** ⬇: Synchronisierter Timer für alle Spieler ⬇ */
    /** Verbleibende Sekunden für den aktuellen Zug */
    private int timerSekunden;

    /** Maximale Timer-Dauer in Sekunden */
    private static final int MAX_TIMER_SEKUNDEN = 30;

    /** Thread für den Timer (wird vom Service verwaltet) */
    private transient Thread timerThread;

    /** Flag, ob die Session aktiv ist */
    private boolean aktiv;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    /**
     * Konstruktor für eine neue Spiel-Session.
     *
     * @param raumId Die eindeutige ID des Raums
     * @param raumName Der Name des Raums
     */
    public SpielSession(String raumId, String raumName) {
        this.raumId = raumId;
        this.raumName = raumName;
        this.spieler = new LinkedHashMap<>();
        this.spielerReihenfolge = new ArrayList<>();
        this.gewaehlteKarten = new ConcurrentHashMap<>();
        this.kartenFuerEnthuellung = new HashMap<>();
        this.aktuelleRunde = 1;
        this.aktuellerZug = 1;
        this.maxZuegeProRunde = 0;
        this.spielStatus = "WAITING";
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        this.aktiv = true;
        System.out.println("SpielSession erstellt für Raum: " + raumName + " (ID: " + raumId + ")");
    }

    // ============================================================
    // VERWALTUNG DER SPIELER
    // ============================================================

    /**
     * Fügt einen Spieler zur Session hinzu.
     *
     * @param spieler Der hinzuzufügende Spieler
     */
    public void addSpieler(Spieler spieler) {
        if (spieler == null) {
            System.err.println("Spieler darf nicht null sein!");
            return;
        }
        this.spieler.put(spieler.getId(), spieler);
        this.spielerReihenfolge.add(spieler.getId());
        System.out.println("Spieler " + spieler.getBenutzername() + " zur Session hinzugefuegt");
    }

    /**
     * Entfernt einen Spieler aus der Session.
     *
     * @param spielerId Die ID des zu entfernenden Spielers
     */
    public void removeSpieler(String spielerId) {
        if (spielerId == null) return;
        Spieler entfernt = this.spieler.remove(spielerId);
        if (entfernt != null) {
            this.spielerReihenfolge.remove(spielerId);
            System.out.println("Spieler " + entfernt.getBenutzername() + " aus Session entfernt");
        }
    }

    /**
     * Gibt alle Spieler in Beitrittsreihenfolge zurück.
     *
     * @return Liste der Spieler
     */
    public List<Spieler> getSpielerInReihenfolge() {
        List<Spieler> result = new ArrayList<>();
        for (String id : spielerReihenfolge) {
            Spieler s = spieler.get(id);
            if (s != null) {
                result.add(s);
            }
        }
        return result;
    }

    /**
     * Gibt eine Kopie der Spieler-Map zurück.
     *
     * @return Map mit Spieler-ID und Spieler
     */
    public Map<String, Spieler> getSpieler() {
        return new HashMap<>(spieler);
    }

    /**
     * Gibt die Anzahl der Spieler in der Session zurück.
     *
     * @return Anzahl der Spieler
     */
    public int getSpielerAnzahl() {
        return spieler.size();
    }

    /**
     * Gibt alle Spieler-IDs zurück.
     *
     * @return Liste der Spieler-IDs
     */
    public List<String> getSpielerIds() {
        return new ArrayList<>(spieler.keySet());
    }

    // ============================================================
    // KARTENAUSWAHL (SIMULTAN)
    // ============================================================

    /**
     * Registriert die Kartenwahl eines Spielers für den aktuellen Zug.
     *
     * @param spielerId Die ID des Spielers
     * @param kartenName Der Name der gewählten Karte
     * @param zug Der aktuelle Zug
     * @return true, wenn die Wahl erfolgreich war
     */
    public boolean karteWaehlen(String spielerId, String kartenName, int zug) {
        if (!spieler.containsKey(spielerId)) {
            System.err.println("Spieler " + spielerId + " nicht in der Session");
            return false;
        }

        if (spielerHatGewaehlt(spielerId, zug)) {
            System.err.println("Spieler " + spielerId + " hat bereits gewaehlt");
            return false;
        }

        if (!gewaehlteKarten.containsKey(zug)) {
            gewaehlteKarten.put(zug, new ConcurrentHashMap<>());
        }

        gewaehlteKarten.get(zug).put(spielerId, kartenName);
        System.out.println("Spieler " + spielerId + " waehlt Karte: " + kartenName + " (Zug " + zug + ")");

        return true;
    }

    /**
     * Prüft, ob ein Spieler für einen Zug bereits gewählt hat.
     *
     * @param spielerId Die ID des Spielers
     * @param zug Der Zug
     * @return true, wenn der Spieler bereits gewählt hat
     */
    public boolean spielerHatGewaehlt(String spielerId, int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            return false;
        }
        return gewaehlteKarten.get(zug).containsKey(spielerId);
    }

    /**
     * Prüft, ob alle Spieler für einen Zug gewählt haben.
     *
     * @param zug Der Zug
     * @return true, wenn alle Spieler gewählt haben
     */
    public boolean alleSpielerHabenGewaehlt(int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            return false;
        }
        return gewaehlteKarten.get(zug).size() >= spieler.size();
    }

    /**
     * Gibt die Anzahl der Spieler zurück, die für einen Zug gewählt haben.
     *
     * @param zug Der Zug
     * @return Anzahl der Wahlen
     */
    public int getAnzahlGewaehlt(int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            return 0;
        }
        return gewaehlteKarten.get(zug).size();
    }

    /**
     * Gibt die Spieler zurück, die für einen Zug noch nicht gewählt haben.
     *
     * @param zug Der Zug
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
     * Gibt die gewählten Karten für einen Zug zurück.
     *
     * @param zug Der Zug
     * @return Map mit Spieler-ID und Kartennamen
     */
    public Map<String, String> getKartenFuerZug(int zug) {
        return gewaehlteKarten.getOrDefault(zug, new HashMap<>());
    }

    /**
     * Gibt die gewählten Karten für den aktuellen Zug mit Spielernamen zurück.
     *
     * @return Map mit Spielernamen und Kartennamen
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
     * Gibt alle ausgespielten Karten aller Spieler für den aktuellen Zug zurück.
     * Wird für die REVEAL-Phase verwendet.
     *
     * @return Map mit Spielernamen und Kartennamen
     */
    public Map<String, String> getAlleGewaehltenKartenMitNamen() {
        Map<String, String> result = new HashMap<>();
        int zug = aktuellerZug;
        Map<String, String> karten = gewaehlteKarten.get(zug);

        if (karten == null) {
            if (zug > 1) {
                karten = gewaehlteKarten.get(zug - 1);
            }
            if (karten == null && !gewaehlteKarten.isEmpty()) {
                int lastKey = gewaehlteKarten.keySet().stream().max(Integer::compareTo).orElse(0);
                karten = gewaehlteKarten.get(lastKey);
            }
        }

        if (karten != null) {
            for (Map.Entry<String, String> entry : karten.entrySet()) {
                Spieler spieler = this.spieler.get(entry.getKey());
                if (spieler != null) {
                    result.put(spieler.getBenutzername(), entry.getValue());
                }
            }
        }

        System.out.println("getAlleGewaehltenKartenMitNamen (zug " + zug + "): " + result);
        return result;
    }

    /**
     * Setzt die Wahlen für den aktuellen Zug zurück.
     */
    public void resetChoicesForCurrentTurn() {
        gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
        System.out.println("Auswahl fuer Zug " + aktuellerZug + " zurueckgesetzt");
    }

    /**
     * Löscht die Wahlen für einen bestimmten Zug.
     *
     * @param zug Der Zug
     */
    public void clearChoicesForTurn(int zug) {
        gewaehlteKarten.remove(zug);
        System.out.println("Wahlen fuer Zug " + zug + " geloescht");
    }

    // ============================================================
    // ENTHÜLLUNG
    // ============================================================

    /**
     * Speichert die Karten für die Enthüllungsphase.
     *
     * @param karten Map mit Spielernamen und Kartennamen
     */
    public void setGewaehlteKartenFuerEnthuellung(Map<String, String> karten) {
        this.kartenFuerEnthuellung = new HashMap<>(karten);
        System.out.println("Karten fuer Enthuellung gespeichert: " + karten.size() + " Karten");
    }

    /**
     * Gibt die Karten für die Enthüllungsphase zurück.
     *
     * @return Map mit Spielernamen und Kartennamen
     */
    public Map<String, String> getGewaehlteKartenFuerEnthuellung() {
        return kartenFuerEnthuellung != null ? new HashMap<>(kartenFuerEnthuellung) : Map.of();
    }

    /**
     * Löscht die gespeicherten Enthüllungskarten.
     */
    public void clearEnthuellung() {
        kartenFuerEnthuellung = new HashMap<>();
        System.out.println("Enthuellung geloescht");
    }

    // ============================================================
    // TIMER-VERWALTUNG (NEU - SYNCHRONISIERT)
    // ============================================================

    /**
     * Gibt die verbleibenden Timer-Sekunden zurück.
     *
     * @return Verbleibende Sekunden
     */
    public int getTimerSekunden() {
        return timerSekunden;
    }

    /**
     * Setzt den Timer auf einen bestimmten Wert.
     *
     * @param timerSekunden Die neuen Sekunden
     */
    public void setTimerSekunden(int timerSekunden) {
        this.timerSekunden = Math.max(0, Math.min(timerSekunden, MAX_TIMER_SEKUNDEN));
    }

    /**
     * Dekrementiert den Timer um 1 Sekunde.
     * Wird vom Timer-Thread jede Sekunde aufgerufen.
     */
    public void decrementTimer() {
        if (timerSekunden > 0) {
            timerSekunden--;
        }
    }

    /**
     * Setzt den Timer auf den Maximalwert zurück.
     */
    public void resetTimer() {
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        System.out.println(" Timer zurückgesetzt auf " + MAX_TIMER_SEKUNDEN + "s");
    }

    /**
     * Gibt die maximale Timer-Dauer zurück.
     *
     * @return Maximale Sekunden
     */
    public int getMaxTimerSekunden() {
        return MAX_TIMER_SEKUNDEN;
    }

    /**
     * Setzt den Timer-Thread für diese Session.
     *
     * @param timerThread Der Timer-Thread
     */
    public void setTimerThread(Thread timerThread) {
        this.timerThread = timerThread;
    }

    /**
     * Gibt den Timer-Thread zurück.
     *
     * @return Der Timer-Thread
     */
    public Thread getTimerThread() {
        return timerThread;
    }

    /**
     * Stoppt den Timer-Thread.
     */
    public void stopTimerThread() {
        if (timerThread != null && timerThread.isAlive()) {
            timerThread.interrupt();
            timerThread = null;
            System.out.println(" Timer-Thread gestoppt für Raum: " + raumName);
        }
    }

    // ============================================================
    // SESSION-STATUS
    // ============================================================

    /**
     * Prüft, ob die Session aktiv ist.
     *
     * @return true, wenn die Session aktiv ist
     */
    public boolean isAktiv() {
        return aktiv;
    }

    /**
     * Setzt den Aktivitätsstatus der Session.
     *
     * @param aktiv Der neue Status
     */
    public void setAktiv(boolean aktiv) {
        this.aktiv = aktiv;
        if (!aktiv) {
            stopTimerThread();
        }
    }

    // ============================================================
    // STEUERUNG DER RUNDEN UND ZÜGE
    // ============================================================

    /**
     * Geht zum nächsten Zug über.
     * Setzt den Timer zurück.
     */
    public void naechsterZug() {
        aktuellerZug++;
        resetTimer();
        System.out.println("Naechster Zug: " + aktuellerZug);
    }

    /**
     * Geht zur nächsten Runde über.
     * Setzt alle Wahlen zurück und den Timer.
     */
    public void naechsteRunde() {
        aktuelleRunde++;
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        kartenFuerEnthuellung = new HashMap<>();
        resetTimer();
        System.out.println("Naechste Runde: " + aktuelleRunde);
    }

    /**
     * Setzt die gesamte Session zurück.
     */
    public void reset() {
        aktuelleRunde = 1;
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        kartenFuerEnthuellung = new HashMap<>();
        resetTimer();
        System.out.println("Session wurde zurueckgesetzt");
    }

    /**
     * Prüft, ob die Runde beendet ist.
     *
     * @return true, wenn die Runde beendet ist
     */
    public boolean istRundeBeendet() {
        return aktuellerZug > maxZuegeProRunde;
    }

    /**
     * Gibt die verbleibenden Züge in der aktuellen Runde zurück.
     *
     * @return Anzahl verbleibender Züge
     */
    public int getVerbleibendeZuege() {
        return Math.max(0, maxZuegeProRunde - aktuellerZug + 1);
    }

    // ============================================================
    // GETTER UND SETTER
    // ============================================================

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
     * @return Der Rauname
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
        resetTimer();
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
        resetTimer();
    }

    /**
     * Gibt die maximale Anzahl Züge pro Runde zurück.
     *
     * @return Maximale Züge pro Runde
     */
    public int getMaxZuegeProRunde() {
        return maxZuegeProRunde;
    }

    /**
     * Setzt die maximale Anzahl Züge pro Runde.
     *
     * @param maxZuegeProRunde Die neue maximale Anzahl
     */
    public void setMaxZuegeProRunde(int maxZuegeProRunde) {
        this.maxZuegeProRunde = maxZuegeProRunde;
        System.out.println("Maximale Zuege pro Runde: " + maxZuegeProRunde);
    }

    /**
     * Gibt den aktuellen Spielstatus zurück.
     *
     * @return Der Spielstatus
     */
    public String getSpielStatus() {
        return spielStatus;
    }

    /**
     * Setzt den Spielstatus und passt den Timer entsprechend an.
     *
     * @param spielStatus Der neue Spielstatus
     */
    public void setSpielStatus(String spielStatus) {
        this.spielStatus = spielStatus;
        System.out.println("Spielstatus: " + spielStatus);

        // Timer anpassen basierend auf Status
        if ("REVEAL".equals(spielStatus) || "ROUND_END".equals(spielStatus) || "GAME_END".equals(spielStatus)) {
            setTimerSekunden(0);
        } else if ("WAITING".equals(spielStatus)) {
            resetTimer();
        }
    }

    /**
     * Prüft, ob die Session leer ist.
     *
     * @return true, wenn keine Spieler in der Session sind
     */
    public boolean isEmpty() {
        return spieler.isEmpty();
    }

    // ============================================================
    // TOSTRING
    // ============================================================

    @Override
    public String toString() {
        return "SpielSession{" +
                "raumId='" + raumId + '\'' +
                ", raumName='" + raumName + '\'' +
                ", spielerAnzahl=" + spieler.size() +
                ", aktuelleRunde=" + aktuelleRunde +
                ", aktuellerZug=" + aktuellerZug +
                ", spielStatus='" + spielStatus + '\'' +
                ", timerSekunden=" + timerSekunden +
                ", aktiv=" + aktiv +
                '}';
    }
}