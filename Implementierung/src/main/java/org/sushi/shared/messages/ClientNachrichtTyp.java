package org.sushi.shared.messages;

/**
 *Diese Enumeration stellt die unterschiedlichen ClientNachrichtentypen dar.
 */
public enum ClientNachrichtTyp {
    LOGIN_ERFOLGREICH,
    LOGIN_FEHLER,
    LOBBY_UPDATE,
    RAUM_BEIGETRETEN,
    RAUM_UPDATE,
    SPIEL_GESTARTET,
    NEUE_HAND,
    ZUG_UPDATE,
    RUNDE_BEENDET,
    SPIEL_BEENDET,
    CHAT_NACHRICHT,
    FEHLER
}
