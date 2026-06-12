package org.sushi.server.service;

import org.sushi.server.exeption.RoomException;
import org.sushi.server.repository.SpielerRaumRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.repository.SpielraumRepository;
import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;

import java.sql.SQLException;
import java.util.List;

/**
 * Zentraler Service für alle Lobby-bezogenen Operationen.
 *
 * Diese Klasse bündelt die Geschäftslogik für:
 * - Erstellung von Spielräumen
 * - Beitreten zu Spielräumen
 * - Abrufen aller Spielräume
 * - Abrufen der Bestenliste
 * - Verwalten von Spieler-Raum-Zuordnungen
 *
 * Der LobbyService dient als zentrale Anlaufstelle für die Handler
 * und reduziert die direkte Abhängigkeit von den einzelnen Repositories.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class LobbyService {

    /** Repository für Spielraum-Datenbankzugriffe */
    private final SpielraumRepository spielraumRepository;

    /** Repository für Spieler-Datenbankzugriffe */
    private final SpielerRepository spielerRepository;

    /** Repository für die Zuordnung von Spielern zu Räumen */
    private final SpielerRaumRepository spielerRaumRepository;

    /**
     * Konstruktor für den LobbyService.
     *
     * @param spielraumRepository Repository für Spielräume
     * @param spielerRepository Repository für Spieler
     * @param spielerRaumRepository Repository für Spieler-Raum-Zuordnungen
     */
    public LobbyService(SpielraumRepository spielraumRepository,
                        SpielerRepository spielerRepository,
                        SpielerRaumRepository spielerRaumRepository) {
        this.spielraumRepository = spielraumRepository;
        this.spielerRepository = spielerRepository;
        this.spielerRaumRepository = spielerRaumRepository;
    }

    /**
     * Gibt alle Mitglieder eines bestimmten Spielraums zurück.
     *
     * @param raumId Die eindeutige ID des Spielraums
     * @return Liste der Spieler in diesem Raum
     * @throws SQLException Bei Datenbankfehlern
     * @throws RoomException Wenn die Mitglieder nicht geladen werden können
     */
    public List<Spieler> getMemberOfTheRoom(String raumId) throws SQLException {
        return spielerRaumRepository.getAllMembersId(raumId).stream()
                .map(s -> {
                    try {
                        return spielerRepository.findById(s);
                    } catch (SQLException e) {
                        throw new RoomException("Problem beim Holen der Raum-Mitglieder (LobbyService)");
                    }
                })
                .toList();
    }

    /**
     * Gibt alle verfügbaren Spielräume zurück.
     * Für jeden Raum werden automatisch die Mitglieder geladen.
     *
     * @return Liste aller Spielräume mit ihren Mitgliedern
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<Spielraum> getAllSpielraeume() throws SQLException {
        List<Spielraum> raeume = spielraumRepository.getAllSpielraeume();
        for (Spielraum spielraum : raeume) {
            spielraum.setSpielerListe(
                    getMemberOfTheRoom(spielraum.getRaumId())
            );
        }
        return raeume;
    }

    /**
     * Gibt die Bestenliste (Top 10 Spieler nach Siegen) zurück.
     *
     * @return Liste der besten Spieler als DTOs
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<BestSpieler> getBestenliste() throws SQLException {
        return spielerRepository.getBestSpieler().stream()
                .map(Spieler::toBestSpieler)
                .toList();
    }

    /**
     * Gibt einen bestimmten Spielraum mit seinen Mitgliedern zurück.
     *
     * @param raumId Die ID des gewünschten Spielraums
     * @return Der Spielraum mit seinen Mitgliedern
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spielraum getSpielraum(String raumId) throws SQLException {
        Spielraum spielraum = spielraumRepository.findById(raumId);
        List<Spieler> spieler = getMemberOfTheRoom(spielraum.getRaumId());
        spielraum.setSpielerListe(spieler);
        return spielraum;
    }

    /**
     * Findet einen Spielraum anhand seines Namens.
     *
     * @param name Der Name des Spielraums
     * @return Der Spielraum oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spielraum getSpielraumByName(String name) throws SQLException {
        Spielraum spielraum = spielraumRepository.findByName(name);
        List<Spieler> spieler = getMemberOfTheRoom(spielraum.getRaumId());
        spielraum.setSpielerListe(spieler);
        return spielraum;
    }

    /**
     * Findet einen Spieler anhand seines Benutzernamens.
     *
     * @param benutzername Der Benutzername des Spielers
     * @return Der Spieler oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler getSpielerByBenutzername(String benutzername) throws SQLException {
        return spielerRepository.findByUserName(benutzername);
    }

    /**
     * Erstellt einen neuen Spielraum.
     *
     * @param name Der Name des neuen Spielraums
     * @param max Die maximale Anzahl der Spieler (2-5)
     * @param passwort Optionales Passwort (null oder leer = öffentlicher Raum)
     * @param host Der Host (Ersteller) des Raums
     * @param timer Die Timer-Einstellung in Sekunden (Standard 30)
     * @return Der neu erstellte Spielraum
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spielraum erstelleSpielraum(String name, int max, String passwort,
                                       Spieler host, int timer) throws SQLException {
        Spielraum spielraum = new Spielraum(
                name,
                passwort,
                max,
                timer,
                host.getId()
        );
        spielraumRepository.save(spielraum);
        spielerRaumRepository.save(host.getId(), spielraum.getRaumId());
        return spielraum;
    }

    /**
     * Lässt einen Spieler einem Spielraum beitreten.
     *
     * @param raumId Die ID des Spielraums
     * @param spielerId Die ID des Spielers
     * @param passwort Das eingegebene Passwort (für private Räume)
     * @return true, wenn der Beitritt erfolgreich war, sonst false
     * @throws SQLException Bei Datenbankfehlern
     */
    public boolean beitreten(String raumId, String spielerId, String passwort) throws SQLException {
        Spielraum raum = getSpielraum(raumId);

        // Prüfen, ob der Raum voll ist
        if (raum.getSpielerListe().size() >= raum.getMaxSpieler()) {
            return false;
        }

        // Passwort prüfen (falls privat)
        if (raum.getPassWort() != null && !raum.getPassWort().isEmpty()) {
            if (!raum.getPassWort().equals(passwort)) {
                return false;
            }
        }

        spielerRaumRepository.save(spielerId, raumId);
        return true;
    }

    /**
     * Löscht einen Spielraum.
     * Nur der Host darf den Raum löschen.
     *
     * @param raumName Der Name des zu löschenden Raums
     * @param hostBenutzername Der Benutzername des Hosts (Autorisierung)
     * @return true, wenn der Raum erfolgreich gelöscht wurde
     * @throws SQLException Bei Datenbankfehlern
     * @throws IllegalArgumentException Wenn der Raum nicht existiert oder der Benutzer nicht der Host ist
     */
    public boolean loescheSpielraum(String raumName, String hostBenutzername) throws SQLException {
        // 1. Raum finden
        Spielraum raum = spielraumRepository.findByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        // 2. Prüfen ob der Benutzer der Host ist
        if (!raum.getHostId().equals(hostBenutzername)) {
            // HostId ist die Spieler-ID, aber wir haben den Benutzernamen
            // Alternative: Host über Spieler-ID prüfen
            Spieler host = spielerRepository.findByUserName(hostBenutzername);
            if (host == null || !raum.getHostId().equals(host.getId())) {
                throw new IllegalArgumentException("Nur der Host darf den Raum löschen!");
            }
        }

        // 3. Alle Spieler aus dem Raum entfernen (Zuordnungen löschen)
        spielerRaumRepository.deleteByRoom(raum.getRaumId());

        // 4. Raum löschen
        spielraumRepository.delete(raum);

        return true;
    }
    /**
     * Findet einen Spieler anhand seiner ID.
     *
     * @param id Die ID des Spielers
     * @return Der Spieler oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler getSpielerById(String id) throws SQLException {
        return spielerRepository.findById(id);
    }
    /**
     * Startet das Spiel in einem Raum.
     * Nur der Host darf das Spiel starten.
     * Es müssen mindestens 2 Spieler im Raum sein.
     *
     * @param raumName Der Name des Raums
     * @param hostBenutzername Der Benutzername des Hosts
     * @return true, wenn das Spiel erfolgreich gestartet wurde
     * @throws SQLException Bei Datenbankfehlern
     * @throws IllegalArgumentException Wenn der Raum nicht existiert,
     *          der Benutzer nicht der Host ist oder nicht genug Spieler da sind
     */
    public boolean starteSpiel(String raumName, String hostBenutzername) throws SQLException {
        // 1. Raum finden
        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        // 2. Prüfen ob der Benutzer der Host ist
        Spieler host = getSpielerByBenutzername(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host kann das Spiel starten!");
        }

        // 3. Prüfen ob genug Spieler im Raum sind (mindestens 2)
        List<Spieler> spielerImRaum = getMemberOfTheRoom(raum.getRaumId());
        if (spielerImRaum.size() < 2) {
            throw new IllegalArgumentException("Nicht genug Spieler! Mindestens 2 Spieler benötigt.");
        }

        // 4. Prüfen ob das Spiel bereits läuft
        if (raum.getStatus() == StatusRaum.LAUFEND) {
            throw new IllegalArgumentException("Das Spiel läuft bereits!");
        }

        // 5. Raumstatus auf LAUFEND setzen
        raum.setStatus(StatusRaum.LAUFEND);
        spielraumRepository.update(raum);

        // 6. Spiel initialisieren (Karten verteilen, etc.)
        spielInitialisieren(raum, spielerImRaum);

        return true;
    }

    /**
     * Initialisiert ein neues Spiel.
     * Verteil die Karten an die Spieler.
     *
     * @param raum Der Spielraum
     * @param spieler Liste der Spieler im Raum
     */
    private void spielInitialisieren(Spielraum raum, List<Spieler> spieler) {
        // TODO: Karten mischen und verteilen
        System.out.println("Spiel wird initialisiert für Raum: " + raum.getName());
        System.out.println("Spieler: " + spieler.size());

        // Für jeden Spieler den Status auf IM_SPIEL setzen
        for (Spieler s : spieler) {
            s.setStatus(SpielerStatus.IM_SPIEL);
        }
    }

}