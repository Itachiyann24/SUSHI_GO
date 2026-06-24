package org.sushi.server.service;

import org.sushi.shared.model.Spiel;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;
import org.sushi.shared.model.SpielSession;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service für die Spiel-Logik.
 * Verwaltet die Spielsessions und die Kartenauswahl.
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
        this.aktiveSpiele = new ConcurrentHashMap<>();
        this.aktiveSessions = new ConcurrentHashMap<>();
    }

    // ============================================================
    // 1. SESSION-VERWALTUNG
    // ============================================================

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
     * Prüft ob eine Session aktiv ist.
     *
     * @param raumName Der Raumname
     * @return true wenn aktiv
     */
    public boolean isSessionActive(String raumName) {
        return getSessionByName(raumName) != null;
    }

    /**
     * Beendet eine Spielsession.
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

    // ============================================================
    // 2. SPIEL-VERWALTUNG
    // ============================================================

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
        System.out.println("Spiel gestartet für Raum: " + raumId);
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
        beendeSession(getSession(raumId) != null ? getSession(raumId).getRaumName() : null);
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

    // ============================================================
    // 3. KARTENAUSWAHL (SIMULTAN)
    // ============================================================

    /**
     * Verarbeitet die Kartenwahl eines Spielers.
     * Alle Spieler wählen simultan - es gibt keine Zugreihenfolge.
     *
     * @param raumName Der Name des Raums
     * @param spielerName Der Name des Spielers
     * @param kartenName Der Name der gewählten Karte
     * @param runde Die aktuelle Runde
     * @param zug Der aktuelle Zug
     * @return true, wenn die Wahl erfolgreich war
     */
    public boolean waehleKarte(String raumName, String spielerName,
                               String kartenName, int runde, int zug) {
        // 1. Session finden
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden für Raum: " + raumName);
            return false;
        }

        // 2. Prüfen ob Runde und Zug korrekt sind
        if (session.getAktuelleRunde() != runde) {
            System.err.println("Runde stimmt nicht überein. Erwartet: " +
                    session.getAktuelleRunde() + ", Erhalten: " + runde);
            return false;
        }

        if (session.getAktuellerZug() != zug) {
            System.err.println("Zug stimmt nicht überein. Erwartet: " +
                    session.getAktuellerZug() + ", Erhalten: " + zug);
            return false;
        }

        // 3. Spieler-ID finden
        String spielerId = getSpielerIdByName(session, spielerName);
        if (spielerId == null) {
            System.err.println("Spieler nicht gefunden: " + spielerName);
            return false;
        }

        // 4. Prüfen ob der Spieler bereits gewählt hat
        if (session.spielerHatGewaehlt(spielerId, zug)) {
            System.err.println("Spieler " + spielerName + " hat bereits gewählt!");
            return false;
        }

        // 5. Karte speichern
        boolean success = session.karteWaehlen(spielerId, kartenName, zug);
        if (!success) {
            return false;
        }

        System.out.println("Spieler " + spielerName + " wählt: " + kartenName +
                " (" + session.getAnzahlGewaehlt(zug) + "/" + session.getSpielerAnzahl() + " Spieler)");

        // 6. Prüfen ob ALLE Spieler gewählt haben
        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("ALLE Spieler haben gewählt! (Zug " + zug + ")");
            session.setSpielStatus("REVEAL");

            // Karten für Enthüllung speichern
            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);

            return true;
        }

        return true;
    }

    /**
     * Prüft ob alle Spieler ihre Karte gewählt haben.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn alle gewählt haben
     */
    public boolean alleSpielerHabenGewaehlt(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return false;
        }
        return session.alleSpielerHabenGewaehlt(session.getAktuellerZug());
    }

    /**
     * Gibt die gewählten Karten für den aktuellen Zug zurück.
     *
     * @param raumName Der Name des Raums
     * @return Map von Spielername zu Kartenname
     */
    public Map<String, String> getGewaehlteKarten(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return Map.of();
        }
        return session.getAktuelleKartenMitNamen();
    }

    /**
     * Gibt die Spieler zurück, die noch nicht gewählt haben.
     *
     * @param raumName Der Name des Raums
     * @return Liste der Spielernamen
     */
    public List<String> getSpielerOhneWahl(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return new ArrayList<>();
        }

        List<String> result = new ArrayList<>();
        int zug = session.getAktuellerZug();
        List<String> ohneWahl = session.getSpielerOhneWahl(zug);

        for (String spielerId : ohneWahl) {
            Spieler s = session.getSpieler().get(spielerId);
            if (s != null) {
                result.add(s.getBenutzername());
            }
        }
        return result;
    }

    /**
     * Gibt die Karten für die Enthüllung zurück.
     *
     * @param raumName Der Name des Raums
     * @return Map von Spielername zu Kartenname
     */
    public Map<String, String> getKartenFuerEnthuellung(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return Map.of();
        }
        return session.getGewaehlteKartenFuerEnthuellung();
    }

    // ============================================================
    // 4. HILFSMETHODEN
    // ============================================================

    /**
     * Findet die Spieler-ID anhand des Benutzernamens.
     *
     * @param session Die Spielsession
     * @param spielerName Der Benutzername
     * @return Die Spieler-ID oder null
     */
    private String getSpielerIdByName(SpielSession session, String spielerName) {
        for (var entry : session.getSpieler().entrySet()) {
            if (entry.getValue().getBenutzername().equals(spielerName)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Gibt eine Liste aller aktiven Sessions zurück.
     *
     * @return Liste der aktiven Sessions
     */
    public List<SpielSession> getAktiveSessions() {
        return new ArrayList<>(aktiveSessions.values());
    }

    /**
     * Gibt eine Liste aller aktiven Spiele zurück.
     *
     * @return Liste der aktiven Spiele
     */
    public List<Spiel> getAktiveSpiele() {
        return new ArrayList<>(aktiveSpiele.values());
    }
}