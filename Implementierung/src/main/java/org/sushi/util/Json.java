package org.sushi.util;

import com.google.gson.Gson;

/**
 * Dienstklasse zur Serialisierung und Deserialisierung von Objekten im JSON‑Format.
 * <p>
 * Diese Klasse kapselt eine einzige, wiederverwendbare {@link Gson}-Instanz und stellt
 * statische Hilfsmethoden bereit, um beliebige Java‑Objekte in JSON umzuwandeln
 * sowie JSON‑Strings wieder in Java‑Objekte zu konvertieren.
 * </p>
 *
 * <p><strong>Funktionen dieser Klasse:</strong></p>
 * <ul>
 *     <li>Objekte in gültige JSON‑Darstellungen umwandeln</li>
 *     <li>JSON‑Strings in Instanzen einer angegebenen Klasse zurückverwandeln</li>
 *     <li>Verwendung einer einzigen Gson‑Instanz zur Verbesserung der Performance</li>
 * </ul>
 *
 * <p>
 * Diese Klasse ist als Utility‑Klasse konzipiert und kann nicht instanziiert werden.
 * Alle Methoden sind statisch.
 * </p>
 */
public class Json {

    /**
     * Gemeinsame Gson‑Instanz zur Wiederverwendung.
     * <p>
     * Durch die Verwendung einer einzigen Instanz wird unnötige Objekterzeugung vermieden
     * und die Performance verbessert.
     * </p>
     */
    private static final Gson gson = new Gson();

    /**
     * Wandelt einen JSON‑String in ein Objekt des angegebenen Typs um.
     *
     * @param json  der JSON‑String, der deserialisiert werden soll
     * @param clazz die Zielklasse, in die der JSON‑String umgewandelt werden soll
     * @param <T>   der Typ des zurückgegebenen Objekts
     * @return eine Instanz von {@code T}, deren Felder aus dem JSON‑String befüllt wurden
     *
     * @throws com.google.gson.JsonSyntaxException
     *         wenn der JSON‑String nicht dem erwarteten Format entspricht
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }

    /**
     * Serialisiert ein beliebiges Java‑Objekt in einen JSON‑String.
     *
     * @param obj das zu serialisierende Objekt
     * @return eine JSON‑Darstellung des Objekts als String
     */
    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }
}
