package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;

/**
 * Temporäre Karten-Klasse für Testzwecke.
 *
 * @author SEP Gruppe 06
 * @version 11.0
 */
public class DummyKarte extends Karte {

    public DummyKarte(String name, String typName) {
        super(getTypFromString(typName), name);
        this.wert = getWertFromName(name);
    }

    public DummyKarte(String name, KartenTyp typ) {
        super(typ, name);
        this.wert = getWertFromName(name);
    }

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

    private static int getWertFromName(String name) {
        String n = name.toLowerCase();
        if (n.contains("lachs")) return 2;
        if (n.contains("thunfisch")) return 3;
        if (n.contains("ei")) return 1;
        return 0;
    }
}