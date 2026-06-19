package org.sushi.server.service;
import org.sushi.shared.model.Spiel;
import org.sushi.shared.model.SpielSession;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service für die Verwaltung von Spielen.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class SpielService {

    /** Aktive Spiele (raumId -> Spiel) */
    private final Map<String, Spiel> aktiveSpiele;

    /** Aktive Spielsessions (raumId -> SpielSession) */
    private final Map<String, SpielSession> aktiveSessions;

    public SpielService() {
        this.aktiveSpiele = new HashMap<>();
        this.aktiveSessions = new ConcurrentHashMap<>();
    }

    // ========== SPIEL-METHODEN ==========

    /**
     * Erstellt ein neues Spiel für einen Raum.
     *
     * @param raum Der Spielraum
     * @param spieler Liste der Spieler im Raum
     * @return Das neu erstellte Spiel
     */
    public Spiel erstelleSpiel(Spielraum raum, List<Spieler> spieler) {
        if (spieler.size() < 2) {
            throw new IllegalArgumentException("Mindestens 2 Spieler benötigt!");
        }

        Spiel spiel = new Spiel(spieler);
        aktiveSpiele.put(raum.getRaumId(), spiel);

        System.out.println("Neues Spiel erstellt für Raum: " + raum.getName());
        System.out.println("Spieler: " + spieler.size());

        return spiel;
    }

    /**
     * Startet ein Spiel in einem Raum.
     *
     * @param raumId Die ID des Raums
     * @return true wenn erfolgreich gestartet
     */
    public boolean starteSpiel(String raumId) {
        Spiel spiel = aktiveSpiele.get(raumId);
        if (spiel == null) {
            System.err.println("Kein Spiel gefunden für Raum: " + raumId);
            return false;
        }

        spiel.starteSpiel();
        return true;
    }

    /**
     * Holt das aktive Spiel für einen Raum.
     *
     * @param raumId Die ID des Raums
     * @return Das Spiel oder null
     */
    public Spiel getSpiel(String raumId) {
        return aktiveSpiele.get(raumId);
    }

    /**
     * Beendet ein Spiel und entfernt es.
     *
     * @param raumId Die ID des Raums
     */
    public void beendeSpiel(String raumId) {
        Spiel spiel = aktiveSpiele.remove(raumId);
        if (spiel != null) {
            System.out.println("Spiel beendet für Raum: " + raumId);
        }
    }

    /**
     * Prüft ob ein Spiel aktiv ist.
     *
     * @param raumId Die ID des Raums
     * @return true wenn Spiel aktiv
     */
    public boolean istSpielAktiv(String raumId) {
        return aktiveSpiele.containsKey(raumId);
    }

    // ========== SESSION-METHODEN ==========

    /**
     * Erstellt eine neue Spielsession für einen Raum.
     *
     * @param raum Der Spielraum
     * @return Die erstellte Spielsession
     */
    public SpielSession createSession(Spielraum raum) {
        SpielSession session = new SpielSession(raum.getRaumId(), raum.getName());
        aktiveSessions.put(raum.getRaumId(), session);
        System.out.println("Spielsession erstellt für Raum: " + raum.getName());
        return session;
    }

    /**
     * Holt die Spielsession für einen Raum.
     *
     * @param raumId Die Raum-ID
     * @return Die Spielsession oder null
     */
    public SpielSession getSession(String raumId) {
        return aktiveSessions.get(raumId);
    }

    /**
     * Holt die Spielsession anhand des Raumnamens.
     *
     * @param raumName Der Raumname
     * @return Die Spielsession oder null
     */
    public SpielSession getSessionByName(String raumName) {
        for (SpielSession session : aktiveSessions.values()) {
            if (session.getRaumName().equals(raumName)) {
                return session;
            }
        }
        return null;
    }

    /**
     * Fügt einen Spieler zur Session hinzu.
     *
     * @param raumName Der Raumname
     * @param spieler Der Spieler
     */
    public void addSpielerToSession(String raumName, Spieler spieler) {
        SpielSession session = getSessionByName(raumName);
        if (session != null) {
            session.addSpieler(spieler);
            System.out.println("Spieler " + spieler.getBenutzername() + " zur Session hinzugefügt");
        }
    }

    /**
     * Verarbeitet die Kartenwahl eines Spielers.
     *
     * @param raumName Der Raumname
     * @param spielerName Der Spielername
     * @param kartenName Der Name der gewählten Karte
     * @param runde Die aktuelle Runde
     * @param zug Der aktuelle Zug
     * @return true wenn erfolgreich, false wenn Fehler
     */
    public boolean waehleKarte(String raumName, String spielerName,
                               String kartenName, int runde, int zug) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden für Raum: " + raumName);
            return false;
        }

        // Prüfen ob Runde und Zug korrekt sind
        if (session.getAktuelleRunde() != runde || session.getAktuellerZug() != zug) {
            System.err.println("Runde/Zug stimmt nicht überein");
            return false;
        }

        // Spieler-ID finden
        String spielerId = null;
        for (var entry : session.getSpieler().entrySet()) {
            if (entry.getValue().getBenutzername().equals(spielerName)) {
                spielerId = entry.getKey();
                break;
            }
        }

        if (spielerId == null) {
            System.err.println("Spieler nicht gefunden: " + spielerName);
            return false;
        }

        session.karteWaehlen(spielerId, kartenName, zug);
        System.out.println("Spieler " + spielerName + " wählt: " + kartenName);

        return true;
    }

    /**
     * Prüft ob alle Spieler ihre Karte gewählt haben.
     *
     * @param raumName Der Raumname
     * @return true wenn alle gewählt haben
     */
    public boolean alleSpielerHabenGewaehlt(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) return false;
        return session.alleSpielerHabenGewaehlt(session.getAktuellerZug());
    }

    /**
     * Gibt die gewählten Karten für den aktuellen Zug zurück.
     *
     * @param raumName Der Raumname
     * @return Map von Spielername zu Kartenname
     */
    public Map<String, String> getGewaehlteKarten(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) return Map.of();
        return session.getAktuelleKartenMitNamen();
    }

    // ========== NEUE SYNCHRONISATIONS-METHODEN ==========

    /**
     * Prüft ob alle Spieler ihre Karte gewählt haben.
     * Wenn ja, werden die Karten enthüllt und der nächste Zug vorbereitet.
     *
     * @param raumName Der Raumname
     * @return true wenn alle gewählt haben und enthüllt wurde
     */
    public boolean synchronisiereZug(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden für Raum: " + raumName);
            return false;
        }

        int aktuellerZug = session.getAktuellerZug();
        int spielerAnzahl = session.getSpielerAnzahl();
        int gewaehlt = session.getAnzahlGewaehlt(aktuellerZug);

        System.out.println("Zug " + aktuellerZug + ": " + gewaehlt + "/" + spielerAnzahl + " Spieler haben gewählt");

        // Prüfen ob alle Spieler gewählt haben
        if (gewaehlt >= spielerAnzahl) {
            System.out.println("Alle Spieler haben gewählt! Enthülle Karten...");

            // Karten für Enthüllung speichern
            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);

            // Zum nächsten Zug wechseln
            session.naechsterZug();

            // Neue Auswahl für den nächsten Zug vorbereiten
            session.resetChoicesForCurrentTurn();

            return true;
        }

        return false;
    }

    /**
     * Holt die Karten für die Enthüllung.
     *
     * @param raumName Der Raumname
     * @return Map von Spielername zu Kartenname (für Enthüllung)
     */
    public Map<String, String> getKartenFuerEnthuellung(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) return Map.of();
        return session.getGewaehlteKartenFuerEnthuellung();
    }

    /**
     * Prüft ob das Spiel beendet ist (alle Züge gespielt).
     *
     * @param raumName Der Raumname
     * @param kartenProSpieler Anzahl der Karten pro Spieler
     * @return true wenn das Spiel beendet ist
     */
    public boolean istSpielBeendet(String raumName, int kartenProSpieler) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) return true;

        // Wenn der aktuelle Zug größer als die Anzahl der Karten ist
        return session.getAktuellerZug() > kartenProSpieler;
    }

    /**
     * Gibt die Anzahl der Karten pro Spieler zurück.
     *
     * @param spielerAnzahl Anzahl der Spieler
     * @return Anzahl der Karten pro Spieler
     */
    public int getKartenAnzahlProSpieler(int spielerAnzahl) {
        switch (spielerAnzahl) {
            case 2: return 10;
            case 3: return 9;
            case 4: return 8;
            case 5: return 7;
            default: return 8;
        }
    }

    /**
     * Geht zum nächsten Zug über.
     *
     * @param raumName Der Raumname
     */
    public void naechsterZug(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session != null) {
            session.naechsterZug();
            System.out.println("Nächster Zug in Raum: " + raumName);
        }
    }

    /**
     * Geht zur nächsten Runde über.
     *
     * @param raumName Der Raumname
     */
    public void naechsteRunde(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session != null) {
            session.naechsteRunde();
            System.out.println("Nächste Runde in Raum: " + raumName);
        }
    }

    /**
     * Beendet die Spielsession.
     *
     * @param raumName Der Raumname
     */
    public void beendeSession(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session != null) {
            aktiveSessions.remove(session.getRaumId());
            System.out.println("Spielsession beendet für Raum: " + raumName);
        }
    }

    /**
     * Prüft ob eine Session aktiv ist.
     *
     * @param raumName Der Raumname
     * @return true wenn aktiv
     */
    public boolean isSessionActive(String raumName) {
        return getSessionByName(raumName) != null;
    }
}