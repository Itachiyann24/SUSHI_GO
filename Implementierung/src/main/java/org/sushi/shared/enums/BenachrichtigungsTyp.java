package org.sushi.shared.enums;

/**
 * Enumeration der verschiedenen Benachrichtigungstypen im System.
 * <p>
 * Diese Enumeration definiert alle moeglichen Typen von Benachrichtigungen,
 * die im Sushi Go!-System versendet werden koennen. Jeder Typ entspricht
 * einem bestimmten Ereignistyp im Spielablauf.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.BenachrichtigungService
 */
public enum BenachrichtigungsTyp {

    /**
     * Benachrichtigung beim Start eines Spiels.
     */
    SPIEL_START,

    /**
     * Benachrichtigung beim Beginn einer neuen Runde.
     */
    RUNDE_START,

    /**
     * Benachrichtigung beim Ende einer Runde.
     */
    RUNDE_ENDE,

    /**
     * Benachrichtigung beim Ende eines Spiels.
     */
    SPIEL_ENDE,

    /**
     * Benachrichtigung ueber eine Kartenwahl.
     */
    KARTENWAHL,

    /**
     * Benachrichtigung ueber eine Punkteaenderung.
     */
    PUNKTE_AENDERUNG,

    /**
     * Benachrichtigung ueber den Spielstatus.
     */
    SPIEL_STATUS,

    /**
     * Benachrichtigung ueber ein Raum-Ereignis.
     */
    RAUM_EREIGNIS,

    /**
     * Benachrichtigung ueber einen System-Ereignis.
     */
    SYSTEM,

    /**
     * Allgemeine Informations-Benachrichtigung.
     */
    INFO,

    /**
     * Warn-Benachrichtigung.
     */
    WARNUNG,

    /**
     * Fehler-Benachrichtigung.
     */
    FEHLER
}