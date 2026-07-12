package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;

/**
 * Temporaere Karten-Klasse fuer Testzwecke.
 * <p>
 * Diese Klasse dient als einfache Implementierung der abstrakten {@link Karte}-Klasse
 * fuer Test- und Entwicklungszwecke. Sie erlaubt die einfache Erstellung
 * von Karten ohne zusaetzliche Logik.
 * </p>
 * <p>
 * Verwendungszwecke:
 * <ul>
 *   <li>Testen der Spiel-Logik ohne vollstaendige Karten-Implementierung</li>
 *   <li>Entwicklung und Debugging des Karten-Systems</li>
 *   <li>Erstellung von Beispiel-Karten fuer Demozwecke</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 11.0
 * @see Karte
 * @see KartenTyp
 */
public class DummyKarte extends Karte {

    /**
     * Konstruktor mit Kartennamen und Typ als String.
     *
     * @param name Der Name der Karte
     * @param typName Der Kartentyp als String (wird in KartenTyp konvertiert)
     */
    public DummyKarte(String name, String typName) {
        super(getTypFromString(typName), name);
        this.wert = getWertFromName(name);
    }

    /**
     * Konstruktor mit Kartennamen und Kartentyp.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp
     */
    public DummyKarte(String name, KartenTyp typ) {
        super(typ, name);
        this.wert = getWertFromName(name);
    }

    /**
     * Konstruktor mit Kartennamen, Kartentyp und Wert.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp
     * @param wert Der Kartenwert
     */
    public DummyKarte(String name, KartenTyp typ, int wert) {
        super(typ, name, wert);
        this.wert = wert;
    }

    /**
     * Berechnet die Punkte fuer diese Karte.
     * <p>
     * Bei DummyKarten wird einfach der gespeicherte Wert zurueckgegeben.
     * </p>
     *
     * @param spieler Der Spieler, der die Karte gespielt hat
     * @return Der Kartenwert
     */
    @Override
    public int berechnePunkte(Spieler spieler) {
        return wert;
    }

    /**
     * Gibt eine String-Repraesentation der Karte zurueck.
     *
     * @return Der Name der Karte
     */
    @Override
    public String toString() {
        return name;
    }

    /**
     * Prueft, ob diese Karte gleich einer anderen ist.
     * <p>
     * Zwei DummyKarten sind gleich, wenn sie denselben Namen haben.
     * </p>
     *
     * @param obj Das zu vergleichende Objekt
     * @return true, wenn die Karten gleich sind
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DummyKarte that = (DummyKarte) obj;
        return name != null ? name.equals(that.name) : that.name == null;
    }

    /**
     * Gibt den Hash-Code der Karte zurueck.
     *
     * @return Der Hash-Code basierend auf dem Kartennamen
     */
    @Override
    public int hashCode() {
        return name != null ? name.hashCode() : 0;
    }

    /**
     * Konvertiert einen String in einen KartenTyp.
     *
     * @param typName Der Kartentyp als String
     * @return Der entsprechende KartenTyp
     */
    private static KartenTyp getTypFromString(String typName) {
        String n = typName.toLowerCase();
        if (n.contains("maki")) return KartenTyp.MAKI;
        if (n.contains("tempura")) return KartenTyp.TEMPURA;
        if (n.contains("sashimi")) return KartenTyp.SASHIMI;
        if (n.contains("nigiri")) return KartenTyp.NIGIRI;
        if (n.contains("wasabi")) return KartenTyp.WASABI;
        if (n.contains("pudding")) return KartenTyp.PUDDING;
        if (n.contains("staebchen") || n.contains("stäbchen")) return KartenTyp.STAEBCHE;
        if (n.contains("teigtasche") || n.contains("dumpling")) return KartenTyp.TEIGTASCHE;
        return KartenTyp.MAKI;
    }

    /**
     * Bestimmt den Kartenwert basierend auf dem Namen.
     *
     * @param name Der Name der Karte
     * @return Der Kartenwert
     */
    private static int getWertFromName(String name) {
        String n = name.toLowerCase();
        if (n.contains("lachs")) return 2;
        if (n.contains("thunfisch")) return 3;
        if (n.contains("ei")) return 1;
        return 0;
    }
}