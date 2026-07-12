package org.sushi.client.event;

/**
 * Ereignis, das ausgeloest wird, wenn ein Spiel gestartet wurde.
 * <p>
 * Dieses Ereignis wird ueber den {@link ClientEventBus} verteilt, um
 * Komponenten der Anwendung darueber zu informieren, dass ein Spiel
 * in einem bestimmten Raum gestartet wurde. Es enthaelt Informationen
 * ueber den Raum und den Host des Spiels.
 * </p>
 * <p>
 * Typische Empfaenger sind Controller-Klassen, die auf den Spielstart
 * reagieren und entsprechende UI-Aktualisierungen vornehmen.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see ClientEventBus
 * @see org.sushi.client.controller.WarteraumController
 * @see org.sushi.client.controller.SpielController
 */
public class GameStartedEvent {

    private final String raumName;
    private final String host;

    /**
     * Konstruktor fuer ein GameStartedEvent.
     *
     * @param raumName Der Name des Raums, in dem das Spiel gestartet wurde
     * @param host Der Benutzername des Hosts, der das Spiel gestartet hat
     */
    public GameStartedEvent(String raumName, String host) {
        this.raumName = raumName;
        this.host = host;
    }

    /**
     * Gibt den Namen des Raums zurueck, in dem das Spiel gestartet wurde.
     *
     * @return Der Raumname als String
     */
    public String getRaumName() {
        return raumName;
    }

    /**
     * Gibt den Benutzername des Hosts zurueck, der das Spiel gestartet hat.
     *
     * @return Der Host-Benutzername als String
     */
    public String getHost() {
        return host;
    }
}