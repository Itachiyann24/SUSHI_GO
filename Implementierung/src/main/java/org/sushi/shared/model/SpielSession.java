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
 * @version 3.1 - Korrigierte Version mit besserer Timer-Steuerung und Zug-Initialisierung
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

        // Initialisiere die Map für den ersten Zug
        this.gewaehlteKarten.put(1, new ConcurrentHashMap<>());

        System.out.println("SpielSession erstellt fuer Raum: " + raumName + " (ID: " + raumId + ")");
    }

    // ============================================================
    // VERWALTUNG DER SPIELER
    // ============================================================

    /**
     * Fuegt einen Spieler zur Session hinzu.
     *
     * @param spieler Der hinzuzufuegende Spieler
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
     * Gibt alle Spieler in Beitrittsreihenfolge zurueck.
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
     * Gibt die Spieler-Map zurueck.
     * ACHTUNG: Gibt die originale Map zurueck, keine Kopie!
     * Dies ist wichtig, damit Aenderungen in der Map
     * in der Session gespeichert werden.
     *
     * @return Map mit Spieler-ID und Spieler (original)
     */
    public Map<String, Spieler> getSpieler() {
        // WICHTIG: Originale Map zurueckgeben, keine Kopie!
        return spieler;
    }

    /**
     * Gibt die Anzahl der Spieler in der Session zurueck.
     *
     * @return Anzahl der Spieler
     */
    public int getSpielerAnzahl() {
        return spieler.size();
    }

    /**
     * Gibt alle Spieler-IDs zurueck.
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
     * Registriert die Kartenwahl eines Spielers fuer den aktuellen Zug.
     *
     * @param spielerId Die ID des Spielers
     * @param kartenName Der Name der gewaehlten Karte
     * @param zug Der aktuelle Zug
     * @return true, wenn die Wahl erfolgreich war
     */
    public boolean karteWaehlen(String spielerId, String kartenName, int zug) {
        System.out.println("=== karteWaehlen (SpielSession) ===");
        System.out.println("spielerId: " + spielerId);
        System.out.println("kartenName: " + kartenName);
        System.out.println("zug: " + zug);
        System.out.println("Spieler in Session: " + spieler.keySet());
        System.out.println("gewaehlteKarten before: " + gewaehlteKarten);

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
            System.out.println("Neue Map fuer Zug " + zug + " erstellt");
        }

        gewaehlteKarten.get(zug).put(spielerId, kartenName);
        System.out.println("Karte gespeichert! " + spielerId + " -> " + kartenName);
        System.out.println("gewaehlteKarten after: " + gewaehlteKarten);
        System.out.println("Aktuelle Anzahl Wahlen fuer Zug " + zug + ": " + gewaehlteKarten.get(zug).size());
        System.out.println("Spieleranzahl: " + spieler.size());
        System.out.println("Alle gewaehlt? " + (gewaehlteKarten.get(zug).size() >= spieler.size()));

        return true;
    }

    /**
     * Prueft, ob ein Spieler fuer einen Zug bereits gewaehlt hat.
     *
     * @param spielerId Die ID des Spielers
     * @param zug Der Zug
     * @return true, wenn der Spieler bereits gewaehlt hat
     */
    public boolean spielerHatGewaehlt(String spielerId, int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            return false;
        }
        return gewaehlteKarten.get(zug).containsKey(spielerId);
    }

    /**
     * Prueft, ob alle Spieler fuer einen Zug gewaehlt haben.
     *
     * @param zug Der Zug
     * @return true, wenn alle Spieler gewaehlt haben
     */
    public boolean alleSpielerHabenGewaehlt(int zug) {
        System.out.println("=== alleSpielerHabenGewaehlt ===");
        System.out.println("zug: " + zug);
        System.out.println("gewaehlteKarten contains zug? " + gewaehlteKarten.containsKey(zug));

        if (!gewaehlteKarten.containsKey(zug)) {
            System.out.println("Keine Eintraege fuer Zug " + zug);
            return false;
        }

        int anzahlGewaehlt = gewaehlteKarten.get(zug).size();
        int spielerAnzahl = spieler.size();

        System.out.println("Anzahl gewaehlt: " + anzahlGewaehlt);
        System.out.println("Spieleranzahl: " + spielerAnzahl);
        System.out.println("Alle gewaehlt? " + (anzahlGewaehlt >= spielerAnzahl));

        return anzahlGewaehlt >= spielerAnzahl;
    }

    /**
     * Gibt die Anzahl der Spieler zurueck, die fuer einen Zug gewaehlt haben.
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
     * Gibt die Spieler zurueck, die fuer einen Zug noch nicht gewaehlt haben.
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
     * Gibt die gewaehlten Karten fuer einen Zug zurueck.
     *
     * @param zug Der Zug
     * @return Map mit Spieler-ID und Kartennamen
     */
    public Map<String, String> getKartenFuerZug(int zug) {
        return gewaehlteKarten.getOrDefault(zug, new HashMap<>());
    }

    /**
     * Gibt die gewaehlten Karten fuer den aktuellen Zug mit Spielernamen zurueck.
     *
     * @return Map mit Spielernamen und Kartennamen
     */
    public Map<String, String> getAktuelleKartenMitNamen() {
        System.out.println("=== getAktuelleKartenMitNamen ===");
        System.out.println("aktuellerZug: " + aktuellerZug);
        System.out.println("gewaehlteKarten contains zug? " + gewaehlteKarten.containsKey(aktuellerZug));

        Map<String, String> result = new HashMap<>();
        Map<String, String> karten = gewaehlteKarten.get(aktuellerZug);

        if (karten != null) {
            System.out.println("Karten fuer Zug " + aktuellerZug + ": " + karten);
            for (Map.Entry<String, String> entry : karten.entrySet()) {
                Spieler spieler = this.spieler.get(entry.getKey());
                if (spieler != null) {
                    result.put(spieler.getBenutzername(), entry.getValue());
                    System.out.println("  " + spieler.getBenutzername() + " -> " + entry.getValue());
                }
            }
        } else {
            System.out.println("Keine Karten fuer Zug " + aktuellerZug);
        }

        System.out.println("Result: " + result);
        return result;
    }

    /**
     * Gibt alle ausgespielten Karten aller Spieler fuer den aktuellen Zug zurueck.
     * Wird fuer die REVEAL-Phase verwendet.
     *
     * @return Map mit Spielernamen und Kartennamen
     */
    public Map<String, String> getAlleGewaehltenKartenMitNamen() {
        System.out.println("=== getAlleGewaehltenKartenMitNamen ===");
        Map<String, String> result = new HashMap<>();
        int zug = aktuellerZug;
        Map<String, String> karten = gewaehlteKarten.get(zug);

        if (karten == null) {
            System.out.println("Keine Karten fuer Zug " + zug);
            if (zug > 1) {
                karten = gewaehlteKarten.get(zug - 1);
                if (karten != null) {
                    System.out.println("Verwende Zug " + (zug - 1) + " als Fallback");
                }
            }
            if (karten == null && !gewaehlteKarten.isEmpty()) {
                int lastKey = gewaehlteKarten.keySet().stream().max(Integer::compareTo).orElse(0);
                karten = gewaehlteKarten.get(lastKey);
                if (karten != null) {
                    System.out.println("Verwende letzten Zug " + lastKey + " als Fallback");
                }
            }
        }

        if (karten != null) {
            System.out.println("Karten gefunden: " + karten);
            for (Map.Entry<String, String> entry : karten.entrySet()) {
                Spieler spieler = this.spieler.get(entry.getKey());
                if (spieler != null) {
                    result.put(spieler.getBenutzername(), entry.getValue());
                    System.out.println("  " + spieler.getBenutzername() + " -> " + entry.getValue());
                }
            }
        } else {
            System.out.println("Keine Karten gefunden");
        }

        System.out.println("Result: " + result);
        return result;
    }

    /**
     * Initialisiert die Wahlen fuer den aktuellen Zug.
     * Erstellt eine neue leere Map fuer den aktuellen Zug.
     * WICHTIG: Wird nach einem neuen Zug aufgerufen, um sicherzustellen,
     * dass gewaehlteKarten einen Eintrag fuer den neuen Zug hat.
     */
    public void resetChoicesForCurrentTurn() {
        // Stelle sicher, dass eine Map fuer den aktuellen Zug existiert
        gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
        System.out.println("📝 Choices initialized for turn " + aktuellerZug);
    }

    /**
     * Prueft, ob der aktuelle Zug bereits eine Map in gewaehlteKarten hat.
     *
     * @return true, wenn eine Map fuer den aktuellen Zug existiert
     */
    public boolean hasChoicesForCurrentTurn() {
        return gewaehlteKarten.containsKey(aktuellerZug);
    }

    /**
     * Setzt die Wahlen fuer den aktuellen Zug zurueck.
     */
    public void resetChoicesForCurrentTurnIfEmpty() {
        if (!gewaehlteKarten.containsKey(aktuellerZug)) {
            gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
            System.out.println("Choices initialized for turn " + aktuellerZug + " (was empty)");
        }
    }

    /**
     * Loescht die Wahlen fuer einen bestimmten Zug.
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
     * Speichert die Karten fuer die Enthuellungsphase.
     *
     * @param karten Map mit Spielernamen und Kartennamen
     */
    public void setGewaehlteKartenFuerEnthuellung(Map<String, String> karten) {
        this.kartenFuerEnthuellung = new HashMap<>(karten);
        System.out.println("Karten fuer Enthuellung gespeichert: " + karten.size() + " Karten");
        System.out.println("Karten: " + karten);
    }

    /**
     * Gibt die Karten fuer die Enthuellungsphase zurueck.
     *
     * @return Map mit Spielernamen und Kartennamen
     */
    public Map<String, String> getGewaehlteKartenFuerEnthuellung() {
        System.out.println("=== getGewaehlteKartenFuerEnthuellung ===");
        System.out.println("kartenFuerEnthuellung: " + kartenFuerEnthuellung);
        return kartenFuerEnthuellung != null ? new HashMap<>(kartenFuerEnthuellung) : Map.of();
    }

    /**
     * Loescht die gespeicherten Enthuellungskarten.
     */
    public void clearEnthuellung() {
        kartenFuerEnthuellung = new HashMap<>();
        System.out.println("Enthuellung geloescht");
    }

    // ============================================================
    // TIMER-VERWALTUNG
    // ============================================================

    /**
     * Gibt die verbleibenden Timer-Sekunden zurueck.
     *
     * @return Verbleibende Sekunden
     */
    public int getTimerSekunden() {
        return timerSekunden;
    }

    /**
     * Setzt den Timer auf einen bestimmten Wert.
     * OHNE den Timer automatisch zurückzusetzen.
     *
     * @param timerSekunden Die neuen Sekunden
     */
    public void setTimerSekunden(int timerSekunden) {
        this.timerSekunden = Math.max(0, Math.min(timerSekunden, MAX_TIMER_SEKUNDEN));
        System.out.println("Timer auf " + this.timerSekunden + "s gesetzt (ohne Reset)");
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
     * Setzt den Timer auf den Maximalwert zurueck.
     * Wird verwendet, wenn ein neuer Zug beginnt.
     */
    public void resetTimer() {
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        System.out.println("Timer zurueckgesetzt auf " + MAX_TIMER_SEKUNDEN + "s");
    }

    /**
     * Gibt die maximale Timer-Dauer zurueck.
     *
     * @return Maximale Sekunden
     */
    public int getMaxTimerSekunden() {
        return MAX_TIMER_SEKUNDEN;
    }

    /**
     * Setzt den Timer-Thread fuer diese Session.
     *
     * @param timerThread Der Timer-Thread
     */
    public void setTimerThread(Thread timerThread) {
        this.timerThread = timerThread;
    }

    /**
     * Gibt den Timer-Thread zurueck.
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
            System.out.println("Timer-Thread gestoppt fuer Raum: " + raumName);
        }
    }

    // ============================================================
    // SESSION-STATUS
    // ============================================================

    /**
     * Prueft, ob die Session aktiv ist.
     *
     * @return true, wenn die Session aktiv ist
     */
    public boolean isAktiv() {
        return aktiv;
    }

    /**
     * Setzt den Aktivitaetsstatus der Session.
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
     * Geht zum naechsten Zug ueber.
     * Setzt den Timer zurueck und initialisiert die Map fuer den neuen Zug.
     */
    public void naechsterZug() {
        aktuellerZug++;
        resetTimer();
        // ✅ WICHTIG: Initialisiere die Map fuer den neuen Zug
        gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
        System.out.println("Naechster Zug: " + aktuellerZug + " - Timer: " + timerSekunden + "s");
        System.out.println("📝 gewaehlteKarten initialisiert fuer Zug " + aktuellerZug);
    }

    /**
     * Geht zur naechsten Runde ueber.
     * Setzt alle Wahlen zurueck und den Timer.
     */
    public void naechsteRunde() {
        aktuelleRunde++;
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        // Initialisiere die Map fuer den ersten Zug der neuen Runde
        gewaehlteKarten.put(1, new ConcurrentHashMap<>());
        kartenFuerEnthuellung = new HashMap<>();
        resetTimer();
        System.out.println("Naechste Runde: " + aktuelleRunde + " - Timer: " + timerSekunden + "s");
    }

    /**
     * Setzt die gesamte Session zurueck.
     */
    public void reset() {
        aktuelleRunde = 1;
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        gewaehlteKarten.put(1, new ConcurrentHashMap<>());
        kartenFuerEnthuellung = new HashMap<>();
        resetTimer();
        System.out.println("Session wurde zurueckgesetzt");
    }

    /**
     * Prueft, ob die Runde beendet ist.
     *
     * @return true, wenn die Runde beendet ist
     */
    public boolean istRundeBeendet() {
        return aktuellerZug > maxZuegeProRunde;
    }

    /**
     * Gibt die verbleibenden Zuege in der aktuellen Runde zurueck.
     *
     * @return Anzahl verbleibender Zuege
     */
    public int getVerbleibendeZuege() {
        return Math.max(0, maxZuegeProRunde - aktuellerZug + 1);
    }

    // ============================================================
    // GETTER UND SETTER
    // ============================================================

    /**
     * Gibt die Raum-ID zurueck.
     *
     * @return Die Raum-ID
     */
    public String getRaumId() {
        return raumId;
    }

    /**
     * Gibt den Raumnamen zurueck.
     *
     * @return Der Rauname
     */
    public String getRaumName() {
        return raumName;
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
     * Setzt die aktuelle Runde.
     * OHNE den Timer automatisch zurückzusetzen.
     *
     * @param aktuelleRunde Die neue Runde
     */
    public void setAktuelleRunde(int aktuelleRunde) {
        this.aktuelleRunde = aktuelleRunde;
        System.out.println("Runde auf " + aktuelleRunde + " gesetzt (Timer bleibt unveraendert)");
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
     * Setzt den aktuellen Zug.
     *
     * ✅ KORREKTUR: Diese Methode setzt NICHT mehr automatisch den Timer zurück!
     * Der Timer wird nur von naechsterZug(), naechsteRunde() und resetTimer() zurückgesetzt.
     *
     * WICHTIG: Wenn der Zug geändert wird, wird auch geprüft ob eine Map existiert.
     * Falls nicht, wird eine neue Map initialisiert.
     *
     * @param aktuellerZug Der neue Zug
     */
    public void setAktuellerZug(int aktuellerZug) {
        System.out.println("🔄 SpielSession.setAktuellerZug: " + this.aktuellerZug + " → " + aktuellerZug + " (Timer bleibt: " + timerSekunden + "s)");
        this.aktuellerZug = aktuellerZug;

        // ✅ WICHTIG: Stelle sicher, dass eine Map für den neuen Zug existiert
        if (!gewaehlteKarten.containsKey(aktuellerZug)) {
            gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
            System.out.println("📝 Map fuer Zug " + aktuellerZug + " initialisiert (war leer)");
        }

        // Timer wird NICHT zurückgesetzt!
    }

    /**
     * Gibt die maximale Anzahl Zuege pro Runde zurueck.
     *
     * @return Maximale Zuege pro Runde
     */
    public int getMaxZuegeProRunde() {
        return maxZuegeProRunde;
    }

    /**
     * Setzt die maximale Anzahl Zuege pro Runde.
     *
     * @param maxZuegeProRunde Die neue maximale Anzahl
     */
    public void setMaxZuegeProRunde(int maxZuegeProRunde) {
        this.maxZuegeProRunde = maxZuegeProRunde;
        System.out.println("Maximale Zuege pro Runde: " + maxZuegeProRunde);
    }

    /**
     * Gibt den aktuellen Spielstatus zurueck.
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
            // Timer wird NICHT automatisch zurückgesetzt!
            // Nur wenn der Timer bereits bei 0 ist, wird er zurückgesetzt
            if (timerSekunden <= 0) {
                resetTimer();
            }
            System.out.println("WAITING Status: Timer bleibt bei " + timerSekunden + "s");
        }
    }

    /**
     * Prueft, ob die Session leer ist.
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