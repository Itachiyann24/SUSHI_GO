package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;

/**
 * Temporäre Karten-Klasse für Testzwecke.
 * Wird verwendet, wenn der Server noch keine echten Karten sendet.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class DummyKarte extends Karte {

    /**
     * Konstruktor für DummyKarte mit String-Typ.
     *
     * @param name Der Name der Karte
     * @param typName Der Typ der Karte als String
     */
    public DummyKarte(String name, String typName) {
        super(getTypFromString(typName), name);
        this.wert = getWertFromName(name);
    }

    /**
     * Konstruktor für DummyKarte mit KartenTyp.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp
     */
    public DummyKarte(String name, KartenTyp typ) {
        super(typ, name);
        this.wert = getWertFromName(name);
    }

    /**
     * Konstruktor mit vollem Namen, Typ und Wert.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp
     * @param wert Der Punktwert
     */
    public DummyKarte(String name, KartenTyp typ, int wert) {
        super(typ, name, wert);
        this.wert = wert;
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        return wert;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DummyKarte that = (DummyKarte) obj;
        return name != null ? name.equals(that.name) : that.name == null;
    }

    @Override
    public int hashCode() {
        return name != null ? name.hashCode() : 0;
    }

    /**
     * Bestimmt den KartenTyp aus einem String.
     *
     * @param typName Der Typ als String
     * @return Der KartenTyp als Enum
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
     * Bestimmt den Punktwert aus dem Kartennamen.
     *
     * @param name Der Name der Karte
     * @return Der Punktwert
     */
    private static int getWertFromName(String name) {
        String n = name.toLowerCase();
        if (n.contains("lachs")) return 2;
        if (n.contains("thunfisch")) return 3;
        if (n.contains("ei")) return 1;
        return 0;
    }
}