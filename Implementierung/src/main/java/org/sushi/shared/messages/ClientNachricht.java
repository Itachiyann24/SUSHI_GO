package org.sushi.shared.messages;
import org.sushi.util.Json;

/**
 * Repräsentiert eine Nachricht, die vom Server an den Client gesendet wird.
 * <p>
 * Eine {@code ClientNachricht} besteht aus einem Nachrichtentyp sowie optionalen
 * Daten, die je nach Nachrichtentyp unterschiedliche Strukturen besitzen können.
 * Diese Klasse wird typischerweise durch den JSON-Parser in {@link Json#parse(String, Class)}
 * aus einer eingehenden JSON-Zeile erzeugt.
 * </p>
 *
 * <h2>Struktur</h2>
 * <ul>
 *     <li><b>typ</b> – beschreibt die Art der Nachricht (z. B. "chat", "lobby_update")</li>
 *     <li><b>daten</b> – zusätzliche Nutzdaten, deren Struktur vom Nachrichtentyp abhängt</li>
 * </ul>
 *
 * <h2>Verwendung</h2>
 * <p>
 * Instanzen dieser Klasse werden im {@code ClientListener} erzeugt und anschließend über
 * den {@code ClientEventBus} an alle registrierten Listener verteilt.
 * Controller können auf bestimmte Nachrichtentypen reagieren, indem sie sich beim
 * EventBus registrieren.
 * </p>
 *
 * <h2>Beispiel</h2>
 * <pre>{@code
 * ClientNachricht msg = Json.parse(jsonString, ClientNachricht.class);
 * if ("chat".equals(msg.getTyp())) {
 *     System.out.println("Chat: " + msg.getDaten());
 * }
 * }</pre>
 */
public class ClientNachricht {
    private ClientNachrichtTyp typ;
    private Object daten;

    public ClientNachricht(ClientNachrichtTyp typ, Object daten) {
        this.typ = typ;
        this.daten = daten;
    }
    public ClientNachrichtTyp getTyp() {
        return typ;
    }
    public Object getDaten() {
        return daten;
    }
}
