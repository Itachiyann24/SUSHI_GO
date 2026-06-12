package org.sushi.server.service;

import org.sushi.shared.model.Spiel;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service für die Verwaltung von Spielen.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class SpielService {

    /** Aktive Spiele (raumId -> Spiel) */
    private final Map<String, Spiel> aktiveSpiele;

    public SpielService() {
        this.aktiveSpiele = new HashMap<>();
    }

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
}