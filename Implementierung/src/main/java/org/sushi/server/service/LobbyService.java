package org.sushi.server.service;

import org.sushi.server.exeption.RoomException;
import  org.sushi.shared.model.SpielSession;
import org.sushi.server.repository.SpielerRaumRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.repository.SpielraumRepository;
import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.model.Spiel;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;

import java.sql.SQLException;
import java.util.ArrayList;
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
 * @version 2.0
 */
public class LobbyService {

    /** Repository für Spielraum-Datenbankzugriffe */
    private final SpielraumRepository spielraumRepository;

    /** Repository für Spieler-Datenbankzugriffe */
    private final SpielerRepository spielerRepository;

    /** Repository für die Zuordnung von Spielern zu Räumen */
    private final SpielerRaumRepository spielerRaumRepository;

    /** Service für die Spiel-Logik */
    private final SpielService spielService;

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
        this.spielService = new SpielService();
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
        System.out.println("=== getMemberOfTheRoom ===");
        System.out.println("RaumId: " + raumId);

        List<String> memberIds = spielerRaumRepository.getAllMembersId(raumId);
        System.out.println("Mitglieder IDs gefunden: " + memberIds.size());

        List<Spieler> members = new ArrayList<>();
        for (String id : memberIds) {
            Spieler spieler = spielerRepository.findById(id);
            if (spieler != null) {
                members.add(spieler);
                System.out.println("  - Spieler gefunden: " + spieler.getBenutzername());
            } else {
                System.out.println("  - Spieler mit ID " + id + " nicht gefunden!");
            }
        }

        System.out.println("Zurückgegebene Spieler: " + members.size());
        return members;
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
        System.out.println("Anzahl Räume vom Repository: " + (raeume != null ? raeume.size() : "null"));

        if (raeume != null) {
            for (Spielraum spielraum : raeume) {
                List<Spieler> spieler = getMemberOfTheRoom(spielraum.getRaumId());
                spielraum.setSpielerListe(spieler);
                System.out.println("Raum " + spielraum.getName() + " hat " + spieler.size() + " Spieler");
            }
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
        if (spielraum != null) {
            List<Spieler> spieler = getMemberOfTheRoom(spielraum.getRaumId());
            spielraum.setSpielerListe(spieler);
        }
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
        if (spielraum != null) {
            List<Spieler> spieler = getMemberOfTheRoom(spielraum.getRaumId());
            spielraum.setSpielerListe(spieler);
        }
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
        System.out.println("=== erstelleSpielraum ===");
        System.out.println("Name: " + name);
        System.out.println("Max: " + max);
        System.out.println("Host ID: " + host.getId());
        System.out.println("Timer: " + timer);

        Spielraum spielraum = new Spielraum(
                name,
                passwort,
                max,
                timer,
                host.getId()
        );
        spielraumRepository.save(spielraum);
        spielerRaumRepository.save(host.getId(), spielraum.getRaumId());

        System.out.println("Raum erstellt mit ID: " + spielraum.getRaumId());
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
        System.out.println("=== beitreten ===");
        System.out.println("Raum ID: " + raumId);
        System.out.println("Spieler ID: " + spielerId);

        Spielraum raum = getSpielraum(raumId);
        if (raum == null) {
            System.out.println("Raum nicht gefunden!");
            return false;
        }

        System.out.println("Spieler im Raum aktuell: " + raum.getSpielerListe().size());

        // Prüfen, ob der Raum voll ist
        if (raum.getSpielerListe().size() >= raum.getMaxSpieler()) {
            System.out.println("Raum ist voll!");
            return false;
        }

        // Prüfen ob der Spieler bereits im Raum ist
        boolean alreadyInRoom = raum.getSpielerListe().stream()
                .anyMatch(s -> s.getId().equals(spielerId));
        if (alreadyInRoom) {
            System.out.println("Spieler ist bereits im Raum!");
            return true;
        }

        // Passwort prüfen (falls privat)
        if (raum.getPassWort() != null && !raum.getPassWort().isEmpty()) {
            if (!raum.getPassWort().equals(passwort)) {
                System.out.println("Falsches Passwort!");
                return false;
            }
        }

        // Spieler-Raum-Zuordnung speichern
        spielerRaumRepository.save(spielerId, raumId);
        System.out.println("Spieler " + spielerId + " hat Raum " + raumId + " beigetreten");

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
        System.out.println("=== loescheSpielraum ===");
        System.out.println("RaumName: " + raumName);
        System.out.println("Host: " + hostBenutzername);

        // 1. Raum finden
        Spielraum raum = spielraumRepository.findByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        // 2. Prüfen ob der Benutzer der Host ist
        Spieler host = spielerRepository.findByUserName(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host darf den Raum löschen!");
        }

        // 3. Alle Spieler aus dem Raum entfernen (Zuordnungen löschen)
        spielerRaumRepository.deleteByRoom(raum.getRaumId());

        // 4. Raum löschen
        spielraumRepository.delete(raum);

        System.out.println("Raum " + raumName + " wurde gelöscht");
        return true;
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
        System.out.println("=== starteSpiel ===");
        System.out.println("RaumName: " + raumName);
        System.out.println("Host: " + hostBenutzername);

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
        // Status auf LAUFEND setzen
        spielraumRepository.setStatusOfLaufend(raum.getRaumId());
        if (spielerImRaum.size() < 2) {
            throw new IllegalArgumentException("Nicht genug Spieler! Mindestens 2 Spieler benötigt.");
        }

        // 4. Prüfen ob das Spiel bereits läuft - mit automatischer Korrektur
        if (raum.getStatus() == StatusRaum.LAUFEND) {
            System.out.println("Raum-Status war LAUFEND, setze auf WARTEND zurück");
            raum.setStatus(StatusRaum.WARTEND);
            spielraumRepository.update(raum);
        }

        // 5. Raumstatus auf LAUFEND setzen
        raum.setStatus(StatusRaum.LAUFEND);
        spielraumRepository.update(raum);

        // 6. Spielsession erstellen
        System.out.println("Erstelle Spielsession für Raum: " + raumName);
        SpielSession session = spielService.createSession(raum);
        System.out.println("Session erstellt mit ID: " + session.getRaumId());

        // 7. Spieler zur Session hinzufügen
        for (Spieler spieler : spielerImRaum) {
            session.addSpieler(spieler);
            System.out.println("  - Spieler hinzugefügt: " + spieler.getBenutzername());
        }
        System.out.println("Session hat jetzt " + session.getSpielerAnzahl() + " Spieler");

        // 8. Spiel erstellen und starten
        Spiel spiel = spielService.erstelleSpiel(raum, spielerImRaum);
        boolean gestartet = spielService.starteSpiel(raum.getRaumId());

        if (gestartet) {
            System.out.println("Spiel erfolgreich gestartet in Raum: " + raum.getName());
            System.out.println("Spieler: " + spielerImRaum.size());

            // Für jeden Spieler den Status auf IM_SPIEL setzen
            for (Spieler s : spielerImRaum) {
                s.setStatus(SpielerStatus.IM_SPIEL);
                System.out.println("  - " + s.getBenutzername() + " Status: IM_SPIEL");
            }
        }

        return gestartet;
    }

    /**
     * Gibt den SpielService zurück.
     *
     * @return Der SpielService
     */
    public SpielService getSpielService() {
        return spielService;
    }
}