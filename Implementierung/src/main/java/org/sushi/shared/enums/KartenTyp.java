package org.sushi.shared.enums;

/**
 * Enumeration der verschiedenen Kartentypen im Sushi Go!-Spiel.
 * <p>
 * Diese Enumeration definiert alle verfuegbaren Kartentypen,
 * die im Spiel verwendet werden. Jeder Kartentyp hat spezifische
 * Regeln fuer die Punkteberechnung und strategische Bedeutung.
 * </p>
 * <p>
 * Die Kartentypen entsprechen den Original-Karten aus dem
 * Sushi Go!-Brettspiel.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.shared.model.Karte
 * @see org.sushi.server.logic.PunkteBerechnung
 */
public enum KartenTyp {

    /**
     * Maki-Rollen: Punkte fuer die meisten und zweitmeisten Rollen.
     * <p>
     * 6 Punkte fuer die meisten Rollen, 3 Punkte fuer die zweitmeisten.
     * </p>
     */
    MAKI,

    /**
     * Sashimi: 10 Punkte fuer jedes Set von 3 Karten.
     */
    SASHIMI,

    /**
     * Tempura: 5 Punkte fuer jedes Paar.
     */
    TEMPURA,

    /**
     * Wasabi: Verdreifacht den Wert des naechsten Nigiri.
     */
    WASABI,

    /**
     * Nigiri: 1-3 Punkte je nach Sorte (Ei, Lachs, Thunfisch).
     */
    NIGIRI,

    /**
     * Pudding: Bonus am Spielende (+6 fuer die meisten, -6 fuer die wenigsten).
     */
    PUDDING,

    /**
     * Teigtasche: Progressiver Wert (1,3,6,10,15).
     */
    TEIGTASCHE,

    /**
     * Muschel: Wertet andere Karten auf.
     */
    MUSCHEL,

    /**
     * Staebchen: Erlaubt 2 Karten in einem Zug.
     */
    STAEBCHE
}