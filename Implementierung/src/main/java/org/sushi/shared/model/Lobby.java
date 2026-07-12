package org.sushi.shared.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Repraesentiert die Lobby im Sushi Go!-System.
 * <p>
 * Die Lobby ist der zentrale Ort, an dem Spieler sich nach dem Login
 * aufhalten und Spielraeume erstellen oder beitreten koennen.
 * Sie enthaelt die Liste aller verfuegbaren Spielraeume.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *   <li>Verwaltung der Spielraeume in der Lobby</li>
 *   <li>Auflistung aller verfuegbaren Raeume</li>
 *   <li>Hinzufuegen und Entfernen von Raeumen</li>
 *   <li>Bereitstellung von Rauminformationen fuer die Client-Anzeige</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Spielraum
 * @see Spieler
 * @see org.sushi.server.service.LobbyService
 */
public class Lobby {

    private final List<Spielraum> spielraeume;

    /**
     * Standardkonstruktor fuer die Lobby.
     * <p>
     * Erstellt eine leere Lobby ohne Spielraeume.
     * </p>
     */
    public Lobby() {
        this.spielraeume = new ArrayList<>();
    }

    /**
     * Gibt alle Spielraeume in der Lobby zurueck.
     *
     * @return Eine Liste aller Spielraeume
     */
    public List<Spielraum> getSpielraeume() {
        return new ArrayList<>(spielraeume);
    }

    /**
     * Fuegt einen Spielraum zur Lobby hinzu.
     *
     * @param raum Der hinzuzufuegende Spielraum
     * @throws IllegalArgumentException wenn der Raum null ist
     */
    public void addSpielraum(Spielraum raum) {
        if (raum == null) {
            throw new IllegalArgumentException("Raum darf nicht null sein!");
        }
        spielraeume.add(raum);
    }

    /**
     * Entfernt einen Spielraum aus der Lobby.
     *
     * @param raum Der zu entfernende Spielraum
     * @return true, wenn der Raum erfolgreich entfernt wurde
     */
    public boolean removeSpielraum(Spielraum raum) {
        if (raum == null) {
            return false;
        }
        return spielraeume.remove(raum);
    }

    /**
     * Entfernt einen Spielraum anhand seines Namens aus der Lobby.
     *
     * @param raumName Der Name des zu entfernenden Raums
     * @return true, wenn der Raum erfolgreich entfernt wurde
     */
    public boolean removeSpielraumByName(String raumName) {
        if (raumName == null || raumName.isEmpty()) {
            return false;
        }
        for (int i = 0; i < spielraeume.size(); i++) {
            if (spielraeume.get(i).getName().equals(raumName)) {
                spielraeume.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Sucht einen Spielraum anhand seines Namens.
     *
     * @param raumName Der Name des gesuchten Raums
     * @return Der gefundene Spielraum oder null
     */
    public Spielraum findSpielraumByName(String raumName) {
        if (raumName == null || raumName.isEmpty()) {
            return null;
        }
        for (Spielraum raum : spielraeume) {
            if (raum.getName().equals(raumName)) {
                return raum;
            }
        }
        return null;
    }

    /**
     * Prueft, ob die Lobby leer ist.
     *
     * @return true, wenn keine Spielraeume vorhanden sind
     */
    public boolean isEmpty() {
        return spielraeume.isEmpty();
    }

    /**
     * Gibt die Anzahl der Spielraeume in der Lobby zurueck.
     *
     * @return Die Anzahl der Spielraeume
     */
    public int getAnzahlSpielraeume() {
        return spielraeume.size();
    }

    /**
     * Leert die Lobby.
     * <p>
     * Entfernt alle Spielraeume aus der Lobby.
     * </p>
     */
    public void clear() {
        spielraeume.clear();
    }

    /**
     * Gibt eine String-Repraesentation der Lobby zurueck.
     *
     * @return Die String-Repraesentation der Lobby
     */
    @Override
    public String toString() {
        return "Lobby{" +
                "anzahlSpielraeume=" + getAnzahlSpielraeume() +
                ", spielraeume=" + spielraeume +
                '}';
    }
}