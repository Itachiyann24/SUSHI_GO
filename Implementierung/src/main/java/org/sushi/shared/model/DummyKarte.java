package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;

/**
 * Temporäre Karten-Klasse für Testzwecke.
 * Wird verwendet, wenn der Server noch keine echten Karten sendet.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class DummyKarte extends Karte {

    private final String name;
    private final KartenTyp typ;
    private final int wert;

    /**
     * Konstruktor für DummyKarte.
     *
     * @param name Der Name der Karte
     * @param typName Der Typ der Karte als String
     */
    public DummyKarte(String name, String typName) {
        super(getTypFromString(typName), name);
        this.name = name;
        this.typ = getTypFromString(typName);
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
        this.name = name;
        this.typ = typ;
        this.wert = getWertFromName(name);
    }

    @Override
    public KartenTyp getTyp() { return typ; }

    @Override
    public String getName() { return name; }

    @Override
    public int getWert() { return wert; }

    @Override
    public int berechnePunkte(Spieler spieler) { return wert; }

    /**
     * Bestimmt den KartenTyp aus einem String.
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
     */
    private static int getWertFromName(String name) {
        String n = name.toLowerCase();
        if (n.contains("lachs")) return 2;
        if (n.contains("thunfisch")) return 3;
        if (n.contains("ei")) return 1;
        return 0;
    }
}