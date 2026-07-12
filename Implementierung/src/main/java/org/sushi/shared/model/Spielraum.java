package org.sushi.shared.model;

import org.sushi.shared.enums.StatusRaum;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Repraesentiert einen Spielraum im Sushi Go!-System.
 * <p>
 * Ein Spielraum ist ein Raum, in dem Spieler zusammenkommen, um ein Spiel
 * zu spielen. Er enthaelt Informationen wie Name, maximale Spielerzahl,
 * Passwort (fuer private Raeume), Host und den aktuellen Status.
 * </p>
 * <p>
 * Ein Spielraum kann die folgenden Status haben:
 * <ul>
 *   <li>WARTEND - Warten auf Spieler</li>
 *   <li>LAUFEND - Spiel laeuft</li>
 *   <li>BEENDET - Spiel beendet</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see StatusRaum
 * @see Spieler
 * @see Spiel
 */
public class Spielraum {

    private String raumId;
    private String name;
    private int maxSpieler;
    private boolean isPrivat;
    private String passwort;
    private int timerEinstellung;
    private String hostId;
    private ArrayList<Spieler> spielerListe;
    private StatusRaum status;
    private Spiel spiel;

    /**
     * Konstruktor fuer einen neuen Spielraum.
     *
     * @param name Der Name des Spielraums
     * @param passwort Das Passwort des Spielraums (leer = oeffentlich)
     * @param maxSpieler Die maximale Anzahl der Spieler (2-5)
     * @param timerEinstellung Die Timer-Einstellung in Sekunden
     * @param hostId Die ID des Hosts
     */
    public Spielraum(
            String name,
            String passwort,
            int maxSpieler,
            int timerEinstellung,
            String hostId
    ) {
        this.raumId = UUID.randomUUID().toString();
        this.name = name;
        this.passwort = passwort;
        this.maxSpieler = maxSpieler;
        this.timerEinstellung = timerEinstellung;
        this.hostId = hostId;
        this.spielerListe = new ArrayList<>();
        this.spiel = null;  // Spiel wird spaeter mit Spielern initialisiert
        this.isPrivat = (passwort != null && !passwort.isEmpty());
        this.status = StatusRaum.WARTEND;
    }

    /**
     * Vollstaendiger Konstruktor fuer einen Spielraum mit allen Daten.
     *
     * @param raumId Die eindeutige Raum-ID
     * @param name Der Name des Spielraums
     * @param passwort Das Passwort des Spielraums
     * @param maxSpieler Die maximale Anzahl der Spieler
     * @param isPrivat Ob der Raum privat ist
     * @param status Der Status des Raums
     * @param timerEinstellung Die Timer-Einstellung
     * @param host Die ID des Hosts
     */
    public Spielraum(String raumId,
                     String name,
                     String passwort,
                     int maxSpieler,
                     boolean isPrivat,
                     StatusRaum status,
                     int timerEinstellung,
                     String host) {
        this.raumId = raumId;
        this.name = name;
        this.passwort = passwort;
        this.maxSpieler = maxSpieler;
        this.isPrivat = isPrivat;
        this.status = status;
        this.timerEinstellung = timerEinstellung;
        this.hostId = host;
        this.spielerListe = new ArrayList<>();
        this.spiel = null;  // Spiel wird spaeter mit Spielern initialisiert
    }

    // ============================================================
    // GETTER
    // ============================================================

    /**
     * Gibt die ID des Spielraums zurueck.
     *
     * @return Die Raum-ID
     */
    public String getRaumId() {
        return this.raumId;
    }

    /**
     * Gibt den Namen des Spielraums zurueck.
     *
     * @return Der Raumname
     */
    public String getName() {
        return this.name;
    }

    /**
     * Gibt die maximale Anzahl der Spieler zurueck.
     *
     * @return Die maximale Spieleranzahl
     */
    public int getMaxSpieler() {
        return this.maxSpieler;
    }

    /**
     * Prueft, ob der Raum privat ist.
     *
     * @return true, wenn der Raum passwortgeschuetzt ist
     */
    public boolean isPrivat() {
        return this.isPrivat;
    }

    /**
     * Gibt das Passwort des Spielraums zurueck.
     *
     * @return Das Raum-Passwort oder null
     */
    public String getPassWort() {
        return this.passwort;
    }

    /**
     * Gibt die Timer-Einstellung zurueck.
     *
     * @return Die Timer-Einstellung in Sekunden
     */
    public int getTimerEinstellung() {
        return this.timerEinstellung;
    }

    /**
     * Gibt die ID des Hosts zurueck.
     *
     * @return Die Host-ID
     */
    public String getHostId() {
        return this.hostId;
    }

    /**
     * Gibt die Liste der Spieler im Raum zurueck.
     *
     * @return Eine nicht modifizierbare Liste der Spieler
     */
    public List<Spieler> getSpielerListe() {
        return Collections.unmodifiableList(this.spielerListe);
    }

    /**
     * Gibt den Status des Spielraums zurueck.
     *
     * @return Der Status des Raums
     */
    public StatusRaum getStatus() {
        return this.status;
    }

    /**
     * Gibt das Spiel zurueck.
     *
     * @return Das Spiel-Objekt oder null
     */
    public Spiel getSpiel() {
        return spiel;
    }

    // ============================================================
    // SETTER
    // ============================================================

    /**
     * Setzt die Spielerliste des Raums.
     *
     * @param spielerListe Die neue Spielerliste
     */
    public void setSpielerListe(List<Spieler> spielerListe) {
        this.spielerListe = new ArrayList<>(spielerListe);
    }

    /**
     * Setzt den Status des Spielraums.
     *
     * @param status Neuer Status des Raums (WARTEND, LAUFEND, BEENDET)
     */
    public void setStatus(StatusRaum status) {
        this.status = status;
    }

    /**
     * Setzt das Spiel fuer diesen Raum.
     *
     * @param spiel Das Spiel-Objekt
     */
    public void setSpiel(Spiel spiel) {
        this.spiel = spiel;
    }

    // ============================================================
    // ZUSAETZLICHE METHODEN
    // ============================================================

    /**
     * Prueft, ob der Raum voll ist.
     *
     * @return true, wenn die maximale Spieleranzahl erreicht ist
     */
    public boolean istVoll() {
        return spielerListe.size() >= maxSpieler;
    }

    /**
     * Prueft, ob ein Spieler im Raum ist.
     *
     * @param spielerId Die ID des Spielers
     * @return true, wenn der Spieler im Raum ist
     */
    public boolean enthaeltSpieler(String spielerId) {
        for (Spieler s : spielerListe) {
            if (s.getId().equals(spielerId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gibt eine String-Repraesentation des Spielraums zurueck.
     *
     * @return Die String-Repraesentation des Raums
     */
    @Override
    public String toString() {
        return "Spielraum{" +
                "raumId='" + raumId + '\'' +
                ", name='" + name + '\'' +
                ", maxSpieler=" + maxSpieler +
                ", isPrivat=" + isPrivat +
                ", status=" + status +
                ", spieler=" + spielerListe.size() +
                '}';
    }
}