package org.sushi.shared.messages;
import org.sushi.util.Json;

/**
 * Repräsentiert eine Nachricht, die vom Client an den Server gesendet wird.
 * <p>
 * Eine {@code ServerNachricht} besteht aus einem Nachrichtentyp sowie optionalen
 * Daten, die der Client an den Server übermittelt. Diese Klasse wird typischerweise
 * vor dem Senden über {@link Json#stringify(Object)} in einen JSON-String umgewandelt.
 * </p>
 *
 * <h2>Struktur</h2>
 * <ul>
 *     <li><b>typ</b> – beschreibt die Art der Anfrage (z. B. "login", "karte_spielen")</li>
 *     <li><b>daten</b> – zusätzliche Nutzdaten, abhängig vom Nachrichtentyp</li>
 * </ul>
 *
 * <h2>Verwendung</h2>
 * <p>
 * Der Client erstellt eine {@code ServerNachricht}, serialisiert sie zu JSON und sendet
 * sie über die Netzwerkverbindung an den Server. Der Server interpretiert den Typ und
 * verarbeitet die enthaltenen Daten entsprechend.
 * </p>
 *
 * <h2>Beispiel</h2>
 * <pre>{@code
 * ServerNachricht msg = new ServerNachricht("login", new LoginDaten("user", "pw"));
 * String json = Json.stringify(msg);
 * clientVerbindung.senden(json);
 * }</pre>
 */
public class ServerNachricht {
    private ServerNachrichtTyp typ;
    private Object daten;

    public ServerNachricht(ServerNachrichtTyp typ, Object daten) {
        this.typ = typ;
        this.daten = daten;
    }
    public ServerNachrichtTyp getTyp() {
        return typ;
    }
    public Object getDaten() {
        return daten;
    }

}
