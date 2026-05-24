package org.sushi.client.event;

import org.sushi.shared.messages.ClientNachricht;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
/**
 * Ein einfacher EventBus zur Verteilung von Nachrichten, die vom Server empfangen wurden,
 * an alle interessierten Komponenten des Clients.
 *
 * <p>
 * Diese Klasse implementiert ein Publish/Subscribe-Muster (Pub-Sub). Verschiedene Teile
 * der Anwendung – typischerweise JavaFX-Controller – können sich über
 * {@link #subscribe(Consumer)} registrieren, um automatisch benachrichtigt zu werden,
 * sobald eine {@link ClientNachricht} über {@link #dispatch(ClientNachricht)} verteilt wird.
 * </p>
 *
 * <h2>Funktionsweise</h2>
 * <ul>
 *     <li>Controller oder andere Komponenten melden sich mit {@code subscribe(...)} an.</li>
 *     <li>Jeder Listener ist eine Lambda-Funktion vom Typ {@code Consumer<ClientNachricht>}.</li>
 *     <li>Wenn der Netzwerk-Listener (ClientListener) eine Nachricht vom Server erhält,
 *         ruft er {@code dispatch(...)} auf.</li>
 *     <li>{@code dispatch} ruft anschließend {@code accept(...)} auf jedem registrierten Listener auf.</li>
 * </ul>
 *
 * <p>
 * Dadurch wird die Netzwerkschicht vollständig von der UI-Schicht entkoppelt:
 * Der EventBus kennt keine Controller, und Controller kennen keine Sockets.
 * Jeder Controller reagiert nur auf die Nachrichten, die für ihn relevant sind.
 * </p>
 *
 * <h2>Beispiel: Verwendung in einem JavaFX-Controller</h2>
 *
 * <pre>{@code
 * public void initialize() {
 *     ClientEventBus.subscribe(msg -> {
 *         if ("lobby_update".equals(msg.getTyp())) {
 *             List<String> spieler = (List<String>) msg.getDaten();
 *             playersList.getItems().setAll(spieler);
 *         }
 *     });
 * }
 * }</pre>
 *
 * <p>
 * In diesem Beispiel reagiert der Lobby-Controller auf Nachrichten des Typs
 * <code>"lobby_update"</code> und aktualisiert die Spieleranzeige.
 * </p>
 */
public class ClientEventBus {

    private static final List<Consumer<ClientNachricht>> listeners = new ArrayList<>();
    /**
     * Registriert einen neuen Listener, der bei jeder verteilten Nachricht aufgerufen wird.
     *
     * @param listener eine Funktion, die eine {@link ClientNachricht} verarbeitet
     */
    public static void subscribe(Consumer<ClientNachricht> listener) {
        listeners.add(listener);
    }
    /**
     * Verteilt eine eingehende Nachricht an alle registrierten Listener.
     *
     * @param nachricht die vom Server empfangene Nachricht
     */
    public static void dispatch(ClientNachricht nachricht) {
        for (Consumer<ClientNachricht> l : listeners) {
            l.accept(nachricht);
        }
    }
}
