package org.sushi.shared.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Erzeugt die Karten fuer ein Spiel Sushi Go!.
 *
 * Diese Klasse stellt die Karten fuer eine Partie Sushi Go! bereit.
 * Die Karten werden entsprechend der offiziellen Regeln erzeugt.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class KartenDeck {

    /**
     * Erzeugt die Karten fuer ein Spiel Sushi Go!.
     *
     * @return Liste der Kartennamen
     */
    public static List<String> erzeugeKartenNamen() {
        List<String> karten = new ArrayList<>();

        // ---- MAKI ----
        karten.add("Maki (1 Rollen)");
        karten.add("Maki (1 Rollen)");
        karten.add("Maki (1 Rollen)");
        karten.add("Maki (1 Rollen)");
        karten.add("Maki (1 Rollen)");
        karten.add("Maki (1 Rollen)");

        karten.add("Maki (2 Rollen)");
        karten.add("Maki (2 Rollen)");
        karten.add("Maki (2 Rollen)");
        karten.add("Maki (2 Rollen)");

        karten.add("Maki (3 Rollen)");
        karten.add("Maki (3 Rollen)");
        karten.add("Maki (3 Rollen)");

        // ---- TEMPURA ----
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");
        karten.add("Tempura");

        // ---- SASHIMI ----
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");
        karten.add("Sashimi");

        // ---- NIGIRI ----
        // Lachs (2 Punkte)
        karten.add("Nigiri (LACHS)");
        karten.add("Nigiri (LACHS)");
        karten.add("Nigiri (LACHS)");
        karten.add("Nigiri (LACHS)");
        karten.add("Nigiri (LACHS)");
        karten.add("Nigiri (LACHS)");
        karten.add("Nigiri (LACHS)");
        karten.add("Nigiri (LACHS)");
        karten.add("Nigiri (LACHS)");
        karten.add("Nigiri (LACHS)");

        // Thunfisch (3 Punkte)
        karten.add("Nigiri (THUNFISCH)");
        karten.add("Nigiri (THUNFISCH)");
        karten.add("Nigiri (THUNFISCH)");
        karten.add("Nigiri (THUNFISCH)");
        karten.add("Nigiri (THUNFISCH)");

        // Ei (1 Punkt)
        karten.add("Nigiri (EI)");
        karten.add("Nigiri (EI)");
        karten.add("Nigiri (EI)");
        karten.add("Nigiri (EI)");
        karten.add("Nigiri (EI)");

        // ---- WASABI ----
        karten.add("Wasabi");
        karten.add("Wasabi");
        karten.add("Wasabi");
        karten.add("Wasabi");
        karten.add("Wasabi");
        karten.add("Wasabi");

        // ---- PUDDING ----
        karten.add("Pudding");
        karten.add("Pudding");
        karten.add("Pudding");
        karten.add("Pudding");
        karten.add("Pudding");
        karten.add("Pudding");
        karten.add("Pudding");
        karten.add("Pudding");
        karten.add("Pudding");
        karten.add("Pudding");

        // ---- STAEBCHEN ----
        karten.add("Stäbchen");
        karten.add("Stäbchen");
        karten.add("Stäbchen");
        karten.add("Stäbchen");

        // ---- TEIGTASCHE ----
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");
        karten.add("Teigtasche");

        return karten;
    }

    /**
     * Erzeugt die Karten als Karte-Objekte.
     *
     * @return Liste der Karte-Objekte
     */
    public static List<Karte> erzeugeKarten() {
        List<Karte> karten = new ArrayList<>();
        List<String> namen = erzeugeKartenNamen();

        for (String name : namen) {
            String typ = getKartenTyp(name);
            karten.add(new DummyKarte(name, typ));
        }

        return karten;
    }

    /**
     * Bestimmt den Kartentyp aus dem Namen.
     *
     * @param kartenName Der Name der Karte
     * @return Der Kartentyp
     */
    private static String getKartenTyp(String kartenName) {
        String name = kartenName.toLowerCase();
        if (name.contains("maki")) return "maki";
        if (name.contains("tempura")) return "tempura";
        if (name.contains("sashimi")) return "sashimi";
        if (name.contains("nigiri")) return "nigiri";
        if (name.contains("wasabi")) return "wasabi";
        if (name.contains("pudding")) return "pudding";
        if (name.contains("staebchen") || name.contains("stäbchen")) return "staebchen";
        if (name.contains("teigtasche") || name.contains("dumpling")) return "teigtasche";
        return "karte";
    }
}