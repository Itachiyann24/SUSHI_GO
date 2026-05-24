package org.sushi.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.sushi.shared.exeption.SerialisierungsException;
import org.sushi.shared.exeption.UngueltigeNachrichtException;

/**
 * Dienstklasse zur Serialisierung und Deserialisierung von Objekten im JSON-Format.
 * <p>
 * Diese Klasse kapselt einen statischen {@link ObjectMapper} von Jackson und stellt zwei
 * Hilfsmethoden bereit:
 * </p>
 *
 * <ul>
 *     <li>{@link #stringify(Object)} – wandelt ein Java-Objekt in einen JSON-String um</li>
 *     <li>{@link #parse(String, Class)} – wandelt einen JSON-String in ein Java-Objekt um</li>
 * </ul>
 *
 * <p>
 * Beide Methoden werfen im Fehlerfall eine {@link RuntimeException}, um die Verwendung
 * zu vereinfachen und checked Exceptions zu vermeiden.
 * </p>
 *
 * <h2>Beispiel: Objekt → JSON</h2>
 * <pre>{@code
 * ServerNachricht msg = new ServerNachricht("chat", "Hallo!");
 * String json = Json.stringify(msg);
 * }</pre>
 *
 * <h2>Beispiel: JSON → Objekt</h2>
 * <pre>{@code
 * String json = "{\"typ\":\"chat\",\"daten\":\"Hallo!\"}";
 * ClientNachricht msg = Json.parse(json, ClientNachricht.class);
 * }</pre>
 *
 * <p>
 * Diese Klasse ist als Utility-Klasse gedacht und sollte nicht instanziert werden.
 * </p>
 */
public class Json {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Serialisiert ein beliebiges Java-Objekt in einen JSON-String.
     *
     * @param obj das zu serialisierende Objekt
     * @return JSON-Darstellung des Objekts
     * @throws SerialisierungsException wenn die Serialisierung fehlschlägt
     */
    public static String stringify(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new SerialisierungsException("Fehler beim Serialisieren des Objekts", e);
        }
    }
    /**
     * Deserialisiert einen JSON-String in ein Objekt des angegebenen Typs.
     *
     * @param json  der JSON-String
     * @param clazz die Zielklasse, in die deserialisiert werden soll
     * @param <T>   generischer Typ des Rückgabewerts
     * @return ein Objekt des Typs {@code T}, erzeugt aus dem JSON-String
     * @throws UngueltigeNachrichtException wenn die Deserialisierung fehlschlägt
     */
    public static <T> T parse(String json, Class<T> clazz) {
        try {
            return mapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new UngueltigeNachrichtException("Nachricht konnte nicht geparst werden");
        }
    }
}
