package org.sushi.shared.model;

/**
 * Repraesentiert einen Timer fuer das Sushi Go!-Spiel.
 * <p>
 * Diese Klasse verwaltet die Zeitbegrenzung fuer Spielzuege.
 * Sie wird verwendet, um sicherzustellen, dass Spieler ihre Zuege
 * innerhalb einer bestimmten Zeit abschliessen.
 * </p>
 * <p>
 * Typische Verwendungszwecke sind:
 * <ul>
 *   <li>Begrenzung der Zeit fuer einen Spielzug</li>
 *   <li>Automatische Kartenwahl bei Zeitueberschreitung</li>
 *   <li>Anzeige der verbleibenden Zeit im Client</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.SpielService
 * @see org.sushi.shared.model.SpielSession
 */
public class Timer {

    private int maxSekunden;
    private int aktuelleSekunden;
    private boolean laeuft;

    /**
     * Standardkonstruktor fuer einen Timer.
     * <p>
     * Erstellt einen Timer mit Standardwerten:
     * <ul>
     *   <li>Maximale Sekunden: 30</li>
     *   <li>Aktuelle Sekunden: 30</li>
     *   <li>Status: nicht laufend</li>
     * </ul>
     * </p>
     */
    public Timer() {
        this.maxSekunden = 30;
        this.aktuelleSekunden = 30;
        this.laeuft = false;
    }

    /**
     * Konstruktor fuer einen Timer mit benutzerdefinierten Sekunden.
     *
     * @param maxSekunden Die maximale Anzahl der Sekunden
     */
    public Timer(int maxSekunden) {
        this.maxSekunden = maxSekunden;
        this.aktuelleSekunden = maxSekunden;
        this.laeuft = false;
    }

    /**
     * Gibt die maximale Anzahl der Sekunden zurueck.
     *
     * @return Die maximalen Sekunden
     */
    public int getMaxSekunden() {
        return maxSekunden;
    }

    /**
     * Setzt die maximale Anzahl der Sekunden.
     *
     * @param maxSekunden Die neuen maximalen Sekunden
     */
    public void setMaxSekunden(int maxSekunden) {
        this.maxSekunden = maxSekunden;
    }

    /**
     * Gibt die aktuell verbleibenden Sekunden zurueck.
     *
     * @return Die aktuellen Sekunden
     */
    public int getAktuelleSekunden() {
        return aktuelleSekunden;
    }

    /**
     * Setzt die aktuellen Sekunden.
     *
     * @param aktuelleSekunden Die neuen aktuellen Sekunden
     */
    public void setAktuelleSekunden(int aktuelleSekunden) {
        this.aktuelleSekunden = Math.max(0, Math.min(aktuelleSekunden, maxSekunden));
    }

    /**
     * Prueft, ob der Timer laeuft.
     *
     * @return true, wenn der Timer laeuft
     */
    public boolean isLaeuft() {
        return laeuft;
    }

    /**
     * Setzt den Lauf-Status des Timers.
     *
     * @param laeuft true, wenn der Timer laufen soll
     */
    public void setLaeuft(boolean laeuft) {
        this.laeuft = laeuft;
    }

    /**
     * Startet den Timer.
     * <p>
     * Setzt den Timer auf den maximalen Wert zurueck und startet ihn.
     * </p>
     */
    public void start() {
        this.aktuelleSekunden = maxSekunden;
        this.laeuft = true;
    }

    /**
     * Stoppt den Timer.
     */
    public void stop() {
        this.laeuft = false;
    }

    /**
     * Setzt den Timer auf den maximalen Wert zurueck.
     */
    public void reset() {
        this.aktuelleSekunden = maxSekunden;
        this.laeuft = false;
    }

    /**
     * Dekrementiert den Timer um 1 Sekunde.
     * <p>
     * Wenn die aktuelle Sekundenanzahl 0 erreicht, wird der Timer
     * automatisch gestoppt.
     * </p>
     *
     * @return true, wenn der Timer nach dem Dekrementieren abgelaufen ist
     */
    public boolean tick() {
        if (!laeuft) {
            return false;
        }

        if (aktuelleSekunden > 0) {
            aktuelleSekunden--;
        }

        if (aktuelleSekunden <= 0) {
            laeuft = false;
            return true;
        }

        return false;
    }

    /**
     * Prueft, ob der Timer abgelaufen ist.
     *
     * @return true, wenn der Timer abgelaufen ist
     */
    public boolean istAbgelaufen() {
        return aktuelleSekunden <= 0;
    }

    /**
     * Gibt eine String-Repraesentation des Timers zurueck.
     *
     * @return Die String-Repraesentation des Timers
     */
    @Override
    public String toString() {
        return "Timer{" +
                "maxSekunden=" + maxSekunden +
                ", aktuelleSekunden=" + aktuelleSekunden +
                ", laeuft=" + laeuft +
                '}';
    }
}