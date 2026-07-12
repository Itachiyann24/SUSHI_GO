package org.sushi.shared.enums;

/**
 * Enumeration der verschiedenen Bot-Typen im System.
 * <p>
 * Diese Enumeration definiert die verfuegbaren Schwierigkeitsgrade
 * fuer Bot-Spieler im Sushi Go!-Spiel. Jeder Typ bestimmt das
 * Entscheidungsverhalten des Bots.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.BotService
 * @see org.sushi.server.logic.BotEntscheidungsLogik
 */
public enum BotTyp {

    /**
     * Einfacher Bot: Waehlt Karten zufaellig aus.
     * <p>
     * Dieser Bot trifft keine strategischen Entscheidungen und
     * ist fuer Einsteiger oder zum Fuellen von Spielen gedacht.
     * </p>
     */
    EINFACH,

    /**
     * Komplexer Bot: Trifft strategische Entscheidungen.
     * <p>
     * Dieser Bot analysiert die aktuelle Spielsituation und
     * waehlt Karten basierend auf einer Prioritaetenliste aus.
     * Er ist fuer erfahrene Spieler als Herausforderung gedacht.
     * </p>
     */
    KOMPLEX,

    /**
     * Standard-Bot: Mittlerer Schwierigkeitsgrad.
     * <p>
     * Dieser Bot ist eine Mischung aus einfachen und komplexen
     * Entscheidungen und bietet ein ausgewogenes Spielerlebnis.
     * </p>
     */
    STANDARD
}