package org.sushi.client.session;

import jdk.jshell.Snippet;
import org.sushi.shared.enums.SpielerStatus;

/**
 * Client-Session fuer die Verwaltung der Benutzersitzung.
 * <p>
 * Diese Klasse speichert die Sitzungsinformationen des aktuell
 * eingeloggten Benutzers, einschliesslich Benutzername, Raum-ID
 * und Spielerstatus. Sie wird verwendet, um den Zustand des
 * Benutzers waehrend der gesamten Anwendungssitzung zu verwalten.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielerStatus
 */
public class ClientSession {

    String benutzername;
    String raumId;
    SpielerStatus spielerStatus;

    /**
     * Konstruktor fuer die ClientSession.
     *
     * @param benutzername Der Benutzername des eingeloggten Spielers
     */
    public ClientSession(String benutzername) {
        this.benutzername = benutzername;
    }

    /**
     * Gibt den Benutzername des Spielers zurueck.
     *
     * @return Der Benutzername als String
     */
    public String getBenutzername() {
        return benutzername;
    }

    /**
     * Gibt die ID des Raums zurueck, in dem sich der Spieler befindet.
     *
     * @return Die Raum-ID als String oder null, wenn der Spieler in keinem Raum ist
     */
    public String getRaumId() {
        return this.raumId;
    }

    /**
     * Setzt die ID des Raums, in dem sich der Spieler befindet.
     *
     * @param raumId Die Raum-ID als String
     */
    public void setRaumId(String raumId) {
        this.raumId = raumId;
    }

    /**
     * Gibt den aktuellen Status des Spielers zurueck.
     *
     * @return Der Spielerstatus als {@link SpielerStatus}
     */
    public SpielerStatus getSpielerStatus() {
        return spielerStatus;
    }

    /**
     * Setzt den Status des Spielers.
     *
     * @param spielerStatus Der neue Spielerstatus
     */
    public void setSpielerStatus(SpielerStatus spielerStatus) {
        this.spielerStatus = spielerStatus;
    }
}