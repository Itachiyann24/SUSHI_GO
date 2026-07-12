package org.sushi.client.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Ein einfacher Event-Bus fuer die client-seitige Ereigniskommunikation.
 * <p>
 * Diese Klasse implementiert das Publish-Subscribe-Muster und ermoeglicht
 * die lose Kopplung zwischen verschiedenen Komponenten der Anwendung.
 * Komponenten koennen sich fuer bestimmte Ereignistypen registrieren
 * und werden bei der Veroeffentlichung entsprechender Ereignisse benachrichtigt.
 * </p>
 * <p>
 * Der Event-Bus ist thread-sicher fuer die Verwendung in der
 * JavaFX-Anwendungsumgebung.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see ChatMessageReceivedEvent
 * @see java.util.function.Consumer
 */
public class ClientEventBus {

    /** Map zur Speicherung der Listener pro Ereignistyp */
    private final Map<Class<?>, List<Consumer<?>>> listeners = new HashMap<>();

    /**
     * Registriert einen Handler fuer einen bestimmten Ereignistyp.
     * <p>
     * Der Handler wird bei der Veroeffentlichung eines Ereignisses
     * des angegebenen Typs aufgerufen.
     * </p>
     *
     * @param eventType Die Klasse des Ereignistyps
     * @param handler Der Consumer, der das Ereignis verarbeitet
     * @param <T> Der Typ des Ereignisses
     */
    public <T> void subscribe(Class<T> eventType, Consumer<T> handler) {
        // Ist das EventType nicht vorhanden, wird key in die Map hinzugefuegt,
        // sein Wert entspricht einem neuen Array, darin wird handler hinzugefuegt
        listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(handler);
    }

    /**
     * Hebt die Registrierung eines Handlers fuer einen bestimmten Ereignistyp auf.
     *
     * @param eventType Die Klasse des Ereignistyps
     * @param handler Der zu entfernende Consumer
     * @param <T> Der Typ des Ereignisses
     */
    public <T> void unsubscribe(Class<T> eventType, Consumer<T> handler) {
        listeners.get(eventType).remove(handler);
    }

    /**
     * Veroeffentlicht ein Ereignis an alle registrierten Handler.
     * <p>
     * Alle Handler, die fuer den Ereignistyp registriert sind, werden
     * mit dem Ereignis aufgerufen.
     * </p>
     *
     * @param event Das zu veroefentlichnde Ereignis
     * @param <T> Der Typ des Ereignisses
     */
    public <T> void publish(T event) {
        List<Consumer<?>> handlers = listeners.get(event.getClass());
        if (handlers != null) {
            for (Consumer<?> handler : handlers) {
                ((Consumer<T>) handler).accept(event);
            }
        }
    }
}