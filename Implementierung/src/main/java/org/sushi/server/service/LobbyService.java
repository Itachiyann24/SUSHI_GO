package org.sushi.server.service;

import org.sushi.server.exeption.RoomException;
import org.sushi.shared.model.SpielSession;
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
 * Zentraler Service fuer alle Lobby-bezogenen Operationen.
 *
 * Diese Klasse buendelt die Geschaeftslogik fuer:
 * - Erstellung von Spielraeumen
 * - Beitreten zu Spielraeumen
 * - Abrufen aller Spielraeume
 * - Abrufen der Bestenliste
 * - Verwalten von Spieler-Raum-Zuordnungen
 * - Starten von Spielen
 * - Verwalten der Spielsession
 * - Hinzufuegen und Entfernen von Bots
 *
 * Der LobbyService dient als zentrale Anlaufstelle fuer die Handler
 * und reduziert die direkte Abhaengigkeit von den einzelnen Repositories.
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class LobbyService {

    /** Repository fuer Spielraum-Datenbankzugriffe */
    private final SpielraumRepository spielraumRepository;

    /** Repository fuer Spieler-Datenbankzugriffe */
    private final SpielerRepository spielerRepository;

    /** Repository fuer die Zuordnung von Spielern zu Raeumen */
    private final SpielerRaumRepository spielerRaumRepository;

    /** Service fuer die Spiel-Logik (Verwaltung von Spielen und Sessions) */
    private final SpielService spielService;

    /**
     * Konstruktor fuer den LobbyService.
     * Initialisiert alle Repositories und den SpielService.
     *
     * @param spielraumRepository Repository fuer Spielraeume
     * @param spielerRepository Repository fuer Spieler
     * @param spielerRaumRepository Repository fuer Spieler-Raum-Zuordnungen
     */
    public LobbyService(SpielraumRepository spielraumRepository,
                        SpielerRepository spielerRepository,
                        SpielerRaumRepository spielerRaumRepository) {
        this.spielraumRepository = spielraumRepository;
        this.spielerRepository = spielerRepository;
        this.spielerRaumRepository = spielerRaumRepository;
        this.spielService = new SpielService();
    }

    // ============================================================
    // 1. METHODEN ZUM ABRUFEN VON SPIELERN UND RAeUMEN
    // ============================================================

    /**
     * Gibt alle Mitglieder eines bestimmten Spielraums zurueck.
     * Die Spieler werden in der Reihenfolge ihres Beitritts zurueckgegeben.
     *
     * @param raumId Die eindeutige ID des Spielraums
     * @return Liste der Spieler in diesem Raum (in Beitrittsreihenfolge)
     * @throws SQLException Bei Datenbankfehlern
     * @throws RoomException Wenn die Mitglieder nicht geladen werden koennen
     */
    public List<Spieler> getMemberOfTheRoom(String raumId) throws SQLException {
        System.out.println("=== getMemberOfTheRoom ===");
        System.out.println("RaumId: " + raumId);

        // Alle Spieler-IDs aus der Relationstabelle abrufen
        List<String> memberIds = spielerRaumRepository.getAllMembersId(raumId);
        System.out.println("Mitglieder IDs gefunden: " + memberIds.size());

        // Fuer jede ID den vollstaendigen Spieler aus der Datenbank laden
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

        System.out.println("Zurueckgegebene Spieler: " + members.size());
        return members;
    }

    /**
     * Gibt alle verfuegbaren Spielraeume zurueck.
     * Fuer jeden Raum werden automatisch die Mitglieder geladen.
     * Die Raeume werden mit ihren aktuellen Spielerlisten zurueckgegeben.
     *
     * @return Liste aller Spielraeume mit ihren Mitgliedern
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<Spielraum> getAllSpielraeume() throws SQLException {
        // Alle Raeume aus der Datenbank abrufen
        List<Spielraum> raeume = spielraumRepository.getAllSpielraeume();
        System.out.println("Anzahl Raeume vom Repository: " + (raeume != null ? raeume.size() : "null"));

        // Fuer jeden Raum die Mitglieder laden und setzen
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
     * Gibt einen bestimmten Spielraum mit seinen Mitgliedern zurueck.
     *
     * @param raumId Die ID des gewuenschten Spielraums
     * @return Der Spielraum mit seinen Mitgliedern oder null, wenn nicht gefunden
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
     * Der Name ist eindeutig in der Datenbank.
     *
     * @param name Der Name des Spielraums
     * @return Der Spielraum mit seinen Mitgliedern oder null, falls nicht gefunden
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
     * Der Benutzername ist eindeutig in der Datenbank.
     *
     * @param benutzername Der Benutzername des Spielers
     * @return Der Spieler oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler getSpielerByBenutzername(String benutzername) throws SQLException {
        return spielerRepository.findByUserName(benutzername);
    }

    /**
     * Findet einen Spieler anhand seiner eindeutigen ID.
     *
     * @param id Die ID des Spielers (UUID)
     * @return Der Spieler oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler getSpielerById(String id) throws SQLException {
        return spielerRepository.findById(id);
    }

    /**
     * Gibt die Bestenliste (Top 10 Spieler nach Siegen) zurueck.
     * Die Liste ist absteigend nach der Anzahl der gewonnenen Spiele sortiert.
     *
     * @return Liste der besten Spieler als DTOs (maximal 10 Eintraege)
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<BestSpieler> getBestenliste() throws SQLException {
        return spielerRepository.getBestSpieler().stream()
                .map(Spieler::toBestSpieler)
                .toList();
    }

    // ============================================================
    // 2. METHODEN ZUM VERWALTEN VON SPIELRAeUMEN
    // ============================================================

    /**
     * Erstellt einen neuen Spielraum.
     * Der Host wird automatisch als erster Spieler dem Raum hinzugefuegt.
     * Die Raum-ID wird automatisch als UUID generiert.
     *
     * @param name Der Name des neuen Spielraums (muss eindeutig sein)
     * @param max Die maximale Anzahl der Spieler (2-5)
     * @param passwort Optionales Passwort (null oder leer = oeffentlicher Raum)
     * @param host Der Host (Ersteller) des Raums
     * @param timer Die Timer-Einstellung in Sekunden (Standard 30)
     * @return Der neu erstellte Spielraum mit generierter ID
     * @throws SQLException Bei Datenbankfehlern
     * @throws IllegalArgumentException Wenn der Raumname bereits vergeben ist
     */
    public Spielraum erstelleSpielraum(String name, int max, String passwort,
                                       Spieler host, int timer) throws SQLException {
        System.out.println("=== erstelleSpielraum ===");
        System.out.println("Name: " + name);
        System.out.println("Max: " + max);
        System.out.println("Host ID: " + host.getId());
        System.out.println("Timer: " + timer);

        // Pruefen ob der Raumname bereits existiert
        Spielraum existing = spielraumRepository.findByName(name);
        if (existing != null) {
            throw new IllegalArgumentException("Raumname bereits vergeben: " + name);
        }

        // Neuen Spielraum erstellen (UUID wird automatisch generiert)
        Spielraum spielraum = new Spielraum(
                name,
                passwort,
                max,
                timer,
                host.getId()
        );

        // Raum in der Datenbank speichern
        spielraumRepository.save(spielraum);

        // Host als Mitglied des Raums speichern
        spielerRaumRepository.save(host.getId(), spielraum.getRaumId());

        System.out.println("Raum erstellt mit ID: " + spielraum.getRaumId());
        return spielraum;
    }

    /**
     * Laesst einen Spieler einem Spielraum beitreten.
     * Der Beitritt wird nur erlaubt, wenn:
     * - Der Raum existiert
     * - Der Raum nicht voll ist
     * - Der Spieler nicht bereits im Raum ist
     * - Das Passwort korrekt ist (bei privaten Raeumen)
     *
     * @param raumId Die ID des Spielraums
     * @param spielerId Die ID des Spielers
     * @param passwort Das eingegebene Passwort (fuer private Raeume)
     * @return true, wenn der Beitritt erfolgreich war, sonst false
     * @throws SQLException Bei Datenbankfehlern
     */
    public boolean beitreten(String raumId, String spielerId, String passwort) throws SQLException {
        System.out.println("=== beitreten ===");
        System.out.println("Raum ID: " + raumId);
        System.out.println("Spieler ID: " + spielerId);

        // 1. Raum mit Mitgliedern laden
        Spielraum raum = getSpielraum(raumId);
        if (raum == null) {
            System.out.println("Raum nicht gefunden!");
            return false;
        }

        System.out.println("Spieler im Raum aktuell: " + raum.getSpielerListe().size());

        // 2. Pruefen, ob der Raum voll ist
        if (raum.getSpielerListe().size() >= raum.getMaxSpieler()) {
            System.out.println("Raum ist voll!");
            return false;
        }

        // 3. Pruefen ob der Spieler bereits im Raum ist
        boolean alreadyInRoom = raum.getSpielerListe().stream()
                .anyMatch(s -> s.getId().equals(spielerId));
        if (alreadyInRoom) {
            System.out.println("Spieler ist bereits im Raum!");
            return true;
        }

        // 4. Passwort pruefen (falls privat)
        if (raum.getPassWort() != null && !raum.getPassWort().isEmpty()) {
            if (!raum.getPassWort().equals(passwort)) {
                System.out.println("Falsches Passwort!");
                return false;
            }
        }

        // 5. Spieler-Raum-Zuordnung in der Datenbank speichern
        spielerRaumRepository.save(spielerId, raumId);
        System.out.println("Spieler " + spielerId + " hat Raum " + raumId + " beigetreten");

        return true;
    }

    /**
     * Loescht einen Spielraum.
     * Nur der Host darf den Raum loeschen.
     * Alle Spieler-Zuordnungen werden automatisch geloescht (CASCADE).
     *
     * @param raumName Der Name des zu loeschenden Raums
     * @param hostBenutzername Der Benutzername des Hosts (Autorisierung)
     * @return true, wenn der Raum erfolgreich geloescht wurde
     * @throws SQLException Bei Datenbankfehlern
     * @throws IllegalArgumentException Wenn der Raum nicht existiert oder
     *          der Benutzer nicht der Host ist
     */
    public boolean loescheSpielraum(String raumName, String hostBenutzername) throws SQLException {
        System.out.println("=== loescheSpielraum ===");
        System.out.println("RaumName: " + raumName);
        System.out.println("Host: " + hostBenutzername);

        // 1. Raum anhand des Namens finden
        Spielraum raum = spielraumRepository.findByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        // 2. Pruefen ob der Benutzer der Host ist (Autorisierung)
        Spieler host = spielerRepository.findByUserName(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host darf den Raum loeschen!");
        }

        // 3. Pruefen ob das Spiel bereits laeuft
        if (raum.getStatus() == StatusRaum.LAUFEND) {
            throw new IllegalArgumentException("Ein laufendes Spiel kann nicht geloescht werden!");
        }

        // 4. Alle Spieler aus dem Raum entfernen (Zuordnungen loeschen)
        spielerRaumRepository.deleteByRoom(raum.getRaumId());

        // 5. Raum aus der Datenbank loeschen
        spielraumRepository.delete(raum);

        System.out.println("Raum " + raumName + " wurde geloescht");
        return true;
    }

    // ============================================================
    // 3. METHODEN ZUM STARTEN VON SPIELEN
    // ============================================================

    /**
     * Startet das Spiel in einem Raum.
     * Nur der Host darf das Spiel starten.
     * Es muessen mindestens 2 Spieler im Raum sein.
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

        // 1. Raum anhand des Namens finden
        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        // 2. Pruefen ob der Benutzer der Host ist (Autorisierung)
        Spieler host = getSpielerByBenutzername(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host kann das Spiel starten!");
        }

        // 3. Pruefen ob genug Spieler im Raum sind (mindestens 2)
        List<Spieler> spielerImRaum = getMemberOfTheRoom(raum.getRaumId());
        if (spielerImRaum.size() < 2) {
            throw new IllegalArgumentException("Nicht genug Spieler! Mindestens 2 Spieler benoetigt.");
        }

        // 4. Pruefen ob das Spiel bereits laeuft
        if (raum.getStatus() == StatusRaum.LAUFEND) {
            System.out.println("Raum-Status war LAUFEND, setze auf WARTEND zurueck");
            raum.setStatus(StatusRaum.WARTEND);
            spielraumRepository.update(raum);
        }

        // 5. Raumstatus auf LAUFEND setzen
        raum.setStatus(StatusRaum.LAUFEND);
        spielraumRepository.update(raum);

        // 6. Spielsession erstellen
        System.out.println("Erstelle Spielsession fuer Raum: " + raumName);
        SpielSession session = spielService.createSession(raum);
        System.out.println("Session erstellt mit ID: " + session.getRaumId());

        // 7. Spieler zur Session hinzufuegen
        for (Spieler spieler : spielerImRaum) {
            session.addSpieler(spieler);
            System.out.println("  - Spieler hinzugefuegt: " + spieler.getBenutzername());
        }

        // 8. Spiel erstellen und starten
        spielService.erstelleSpiel(raum, spielerImRaum);
        boolean gestartet = spielService.starteSpiel(raum.getRaumId());

        if (gestartet) {
            System.out.println("Spiel erfolgreich gestartet in Raum: " + raum.getName());
            for (Spieler s : spielerImRaum) {
                s.setStatus(SpielerStatus.IM_SPIEL);
            }
        }

        return gestartet;
    }

    // ============================================================
    // 4. HILFSMETHODEN
    // ============================================================

    public SpielService getSpielService() {
        return spielService;
    }

    public boolean istHost(String raumName, String spielerName) throws SQLException {
        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) return false;
        Spieler spieler = getSpielerByBenutzername(spielerName);
        if (spieler == null) return false;
        return raum.getHostId().equals(spieler.getId());
    }

    public int getSpielerAnzahlInRaum(String raumId) throws SQLException {
        List<Spieler> spieler = getMemberOfTheRoom(raumId);
        return spieler != null ? spieler.size() : 0;
    }

    public boolean istRaumVoll(String raumId) throws SQLException {
        Spielraum raum = getSpielraum(raumId);
        if (raum == null) return true;
        return getSpielerAnzahlInRaum(raumId) >= raum.getMaxSpieler();
    }

    public StatusRaum getRaumStatus(String raumName) throws SQLException {
        Spielraum raum = getSpielraumByName(raumName);
        return raum != null ? raum.getStatus() : null;
    }

    public void setRaumStatus(String raumName, StatusRaum status) throws SQLException {
        Spielraum raum = getSpielraumByName(raumName);
        if (raum != null) {
            raum.setStatus(status);
            spielraumRepository.update(raum);
        }
    }

    public void entferneSpielerAusRaum(String raumId, String spielerId) throws SQLException {
        System.out.println("=== entferneSpielerAusRaum ===");
        Spielraum raum = getSpielraum(raumId);
        if (raum == null) return;

        boolean inRoom = raum.getSpielerListe().stream().anyMatch(s -> s.getId().equals(spielerId));
        if (!inRoom) return;

        spielerRaumRepository.deleteUser(spielerId);
        List<Spieler> verbleibendeSpieler = getMemberOfTheRoom(raumId);
        if (verbleibendeSpieler.isEmpty()) {
            spielraumRepository.delete(raum);
        }
    }

    public boolean kannSpielGestartetWerden(String raumName, String hostBenutzername) throws SQLException {
        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null || raum.getStatus() != StatusRaum.WARTEND) return false;
        int spielerAnzahl = getSpielerAnzahlInRaum(raum.getRaumId());
        return spielerAnzahl >= 2 && istHost(raumName, hostBenutzername);
    }

    // ============================================================
    // 5. BOT-METHODEN
    // ============================================================

    /**
     * Fuegt einen Bot zu einem Raum hinzu.
     * Nur der Host darf Bots hinzufuegen.
     *
     * @param raumName Der Name des Raums
     * @param hostBenutzername Der Benutzername des Hosts
     * @param botType Der Typ des Bots ("Einfach" oder "Komplex")
     * @return Der erstellte Bot-Spieler
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler addBot(String raumName, String hostBenutzername, String botType) throws SQLException {
        System.out.println("=== addBot ===");
        System.out.println("RaumName: " + raumName);
        System.out.println("Host: " + hostBenutzername);
        System.out.println("BotType: " + botType);

        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        Spieler host = getSpielerByBenutzername(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host kann Bots hinzufuegen!");
        }

        List<Spieler> spielerImRaum = getMemberOfTheRoom(raum.getRaumId());
        if (spielerImRaum.size() >= raum.getMaxSpieler()) {
            throw new IllegalArgumentException("Raum ist voll! Maximal " + raum.getMaxSpieler() + " Spieler erlaubt.");
        }

        int botNummer = spielerImRaum.size() + 1;
        String botName = "Bot_" + botNummer;

        Spieler bot = new Spieler(
            botName,
            "Bot",
            botType,
            "bot_hash",
            botName + "@bot.sushi"
        );
        bot.setStatus(SpielerStatus.ONLINE);
        bot.setAvatarPath("/images/Avatars/bot.png");

        spielerRepository.save(bot);
        spielerRaumRepository.save(bot.getId(), raum.getRaumId());

        System.out.println("Bot " + botName + " (" + botType + ") wurde hinzugefuegt");
        return bot;
    }

    /**
     * Prueft ob ein Spieler ein Bot ist.
     *
     * @param spielerName Der Name des Spielers
     * @return true wenn der Spieler ein Bot ist
     */
    public boolean istBot(String spielerName) {
        return spielerName != null && spielerName.startsWith("Bot_");
    }

    /**
     * Prueft ob ein Spieler ein Bot ist.
     *
     * @param spieler Der Spieler
     * @return true wenn der Spieler ein Bot ist
     */
    public boolean istBot(Spieler spieler) {
        return spieler != null && spieler.getBenutzername() != null &&
               spieler.getBenutzername().startsWith("Bot_");
    }

    /**
     * Gibt den Bot-Typ eines Spielers zurueck.
     *
     * @param spieler Der Bot-Spieler
     * @return Der Bot-Typ ("Einfach" oder "Komplex") oder null
     */
    public String getBotTyp(Spieler spieler) {
        if (spieler == null || !istBot(spieler)) {
            return null;
        }
        return spieler.getNachName();
    }

    /**
     * Entfernt einen Bot aus einem Raum.
     * Nur der Host darf Bots entfernen.
     *
     * @param raumName Der Name des Raums
     * @param hostBenutzername Der Benutzername des Hosts
     * @param botName Der Name des zu entfernenden Bots
     * @return true wenn der Bot erfolgreich entfernt wurde
     * @throws SQLException Bei Datenbankfehlern
     */
    public boolean removeBot(String raumName, String hostBenutzername, String botName) throws SQLException {
        System.out.println("=== removeBot ===");
        System.out.println("RaumName: " + raumName);
        System.out.println("Host: " + hostBenutzername);
        System.out.println("Bot: " + botName);

        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        Spieler host = getSpielerByBenutzername(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host kann Bots entfernen!");
        }

        Spieler bot = getSpielerByBenutzername(botName);
        if (bot == null || !istBot(bot)) {
            throw new IllegalArgumentException("Bot nicht gefunden: " + botName);
        }

        List<Spieler> spielerImRaum = getMemberOfTheRoom(raum.getRaumId());
        boolean botImRaum = spielerImRaum.stream().anyMatch(s -> s.getId().equals(bot.getId()));
        if (!botImRaum) {
            throw new IllegalArgumentException("Bot " + botName + " ist nicht im Raum!");
        }

        spielerRaumRepository.deleteUser(bot.getId());
        spielerRepository.delete(bot);

        System.out.println("Bot " + botName + " wurde entfernt");
        return true;
    }
}
