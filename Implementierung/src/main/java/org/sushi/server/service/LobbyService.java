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
 * Diese Klasse ist verantwortlich fuer:
 * - Verwaltung von Spielraeumen (Erstellen, Loeschen, Beitreten)
 * - Verwaltung von Spielern in Raeumen
 * - Hinzufuegen und Entfernen von Bots
 * - Starten von Spielen
 * - Abfragen der Bestenliste
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class LobbyService {

    // ============================================================
    // FELDER
    // ============================================================

    /** Repository fuer Spielraum-Datenbankzugriffe */
    private final SpielraumRepository spielraumRepository;

    /** Repository fuer Spieler-Datenbankzugriffe */
    private final SpielerRepository spielerRepository;

    /** Repository fuer die Verknuepfung von Spielern und Raeumen */
    private final SpielerRaumRepository spielerRaumRepository;

    /** Service fuer die Spiel-Logik */
    private final SpielService spielService;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    /**
     * Konstruktor fuer den LobbyService.
     *
     * @param spielraumRepository Repository fuer Spielraeume
     * @param spielerRepository Repository fuer Spieler
     * @param spielerRaumRepository Repository fuer Spieler-Raum-Verknuepfungen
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
     * Gibt alle Mitglieder eines Raums zurueck.
     *
     * @param raumId Die ID des Raums
     * @return Liste der Spieler im Raum
     * @throws SQLException Bei Datenbankfehlern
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

        System.out.println("Zurueckgegebene Spieler: " + members.size());
        return members;
    }

    /**
     * Gibt alle Spielraeume zurueck.
     *
     * @return Liste aller Spielraeume
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<Spielraum> getAllSpielraeume() throws SQLException {
        List<Spielraum> raeume = spielraumRepository.getAllSpielraeume();
        System.out.println("Anzahl Raeume vom Repository: " + (raeume != null ? raeume.size() : "null"));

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
     * Gibt einen Spielraum anhand seiner ID zurueck.
     *
     * @param raumId Die ID des Raums
     * @return Der Spielraum oder null, falls nicht gefunden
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
     * Gibt einen Spielraum anhand seines Namens zurueck.
     *
     * @param name Der Name des Raums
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
     * Gibt einen Spieler anhand seines Benutzernamens zurueck.
     *
     * @param benutzername Der Benutzername des Spielers
     * @return Der Spieler oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler getSpielerByBenutzername(String benutzername) throws SQLException {
        return spielerRepository.findByUserName(benutzername);
    }

    /**
     * Gibt einen Spieler anhand seiner ID zurueck.
     *
     * @param id Die ID des Spielers
     * @return Der Spieler oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler getSpielerById(String id) throws SQLException {
        return spielerRepository.findById(id);
    }

    /**
     * Gibt die Bestenliste (Top 10) zurueck.
     *
     * @return Liste der besten Spieler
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
     *
     * @param name Der Name des Raums
     * @param max Die maximale Anzahl der Spieler (2-5)
     * @param passwort Das Passwort des Raums (null oder leer fuer oeffentliche Raeume)
     * @param host Der Host (Ersteller) des Raums
     * @param timer Die Timer-Einstellung in Sekunden
     * @return Der erstellte Spielraum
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

        Spielraum existing = spielraumRepository.findByName(name);
        if (existing != null) {
            throw new IllegalArgumentException("Raumname bereits vergeben: " + name);
        }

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
     * Laesst einen Spieler einem Raum beitreten.
     *
     * @param raumId Die ID des Raums
     * @param spielerId Die ID des Spielers
     * @param passwort Das Passwort des Raums (falls privat)
     * @return true, wenn der Beitritt erfolgreich war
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

        if (raum.getSpielerListe().size() >= raum.getMaxSpieler()) {
            System.out.println("Raum ist voll!");
            return false;
        }

        boolean alreadyInRoom = raum.getSpielerListe().stream()
                .anyMatch(s -> s.getId().equals(spielerId));
        if (alreadyInRoom) {
            System.out.println("Spieler ist bereits im Raum!");
            return true;
        }

        if (raum.getPassWort() != null && !raum.getPassWort().isEmpty()) {
            if (!raum.getPassWort().equals(passwort)) {
                System.out.println("Falsches Passwort!");
                return false;
            }
        }

        spielerRaumRepository.save(spielerId, raumId);
        System.out.println("Spieler " + spielerId + " hat Raum " + raumId + " beigetreten");

        return true;
    }

    /**
     * Loescht einen Spielraum.
     * Wenn das Spiel laeuft (LAUFEND), wird es zuerst beendet.
     *
     * @param raumName Der Name des zu loeschenden Raums
     * @param hostBenutzername Der Benutzername des Hosts (Autorisierung)
     * @return true, wenn der Raum erfolgreich geloescht wurde
     * @throws SQLException Bei Datenbankfehlern
     * @throws IllegalArgumentException Wenn der Raum nicht gefunden wird oder der Host nicht berechtigt ist
     */
    public boolean loescheSpielraum(String raumName, String hostBenutzername) throws SQLException {
        System.out.println("=== loescheSpielraum ===");
        System.out.println("RaumName: " + raumName);
        System.out.println("Host: " + hostBenutzername);

        Spielraum raum = spielraumRepository.findByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        Spieler host = spielerRepository.findByUserName(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host darf den Raum loeschen!");
        }

        // Wenn das Spiel laeuft, es zuerst beenden
        if (raum.getStatus() == StatusRaum.LAUFEND) {
            System.out.println("Spiel ist LAUFEND - Versuche es zu beenden...");

            boolean stopped = spielService.forceStopGame(raumName);

            if (stopped) {
                System.out.println("Spiel erfolgreich gestoppt fuer Raum: " + raumName);
            } else {
                System.out.println("Kein aktives Spiel gefunden fuer Raum: " + raumName);
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            raum = spielraumRepository.findByName(raumName);
            if (raum == null) {
                throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
            }

            System.out.println("Setze Status der Raums auf WARTEND");
            raum.setStatus(StatusRaum.WARTEND);
            spielraumRepository.update(raum);
        }

        // Alle Spieler aus dem Raum entfernen
        spielerRaumRepository.deleteByRoom(raum.getRaumId());

        // Raum aus der Datenbank loeschen
        spielraumRepository.delete(raum);

        System.out.println("Raum " + raumName + " wurde geloescht");
        return true;
    }

    // ============================================================
    // 3. METHODEN ZUM STARTEN VON SPIELEN
    // ============================================================

    /**
     * Startet ein Spiel in einem Raum.
     * Nur der Host darf das Spiel starten.
     *
     * @param raumName Der Name des Raums
     * @param hostBenutzername Der Benutzername des Hosts
     * @return true, wenn das Spiel erfolgreich gestartet wurde
     * @throws SQLException Bei Datenbankfehlern
     * @throws IllegalArgumentException Wenn der Raum nicht gefunden wird, der Host nicht berechtigt ist,
     *         oder nicht genug Spieler im Raum sind
     */
    public boolean starteSpiel(String raumName, String hostBenutzername) throws SQLException {
        System.out.println("=== starteSpiel ===");
        System.out.println("RaumName: " + raumName);
        System.out.println("Host: " + hostBenutzername);

        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        Spieler host = getSpielerByBenutzername(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host kann das Spiel starten!");
        }

        List<Spieler> spielerImRaum = getMemberOfTheRoom(raum.getRaumId());
        if (spielerImRaum.size() < 2) {
            throw new IllegalArgumentException("Nicht genug Spieler! Mindestens 2 Spieler benoetigt.");
        }

        if (raum.getStatus() == StatusRaum.LAUFEND) {
            System.out.println("Raum-Status war LAUFEND, setze auf WARTEND zurueck");
            raum.setStatus(StatusRaum.WARTEND);
            spielraumRepository.update(raum);
        }

        raum.setStatus(StatusRaum.LAUFEND);
        spielraumRepository.update(raum);

        System.out.println("Erstelle Spielsession fuer Raum: " + raumName);
        SpielSession session = spielService.createSession(raum);
        System.out.println("Session erstellt mit ID: " + session.getRaumId());

        // NEU: Debug-Ausgabe fuer alle Spieler
        System.out.println("Spieler im Raum vor Session-Add:");
        for (Spieler spieler : spielerImRaum) {
            System.out.println("  - " + spieler.getBenutzername() + " (Bot? " + istBot(spieler) + ")");
        }

        for (Spieler spieler : spielerImRaum) {
            session.addSpieler(spieler);
            System.out.println("  - Spieler hinzugefuegt: " + spieler.getBenutzername() + " (Bot? " + istBot(spieler) + ")");
        }

        // NEU: Pruefen ob alle Spieler in der Session sind
        System.out.println("Spieler in Session nach Add: " + session.getSpieler().size());

        spielService.erstelleSpiel(raum, spielerImRaum);
        boolean gestartet = spielService.starteSpiel(raum.getRaumId());

        if (gestartet) {
            System.out.println("Spiel erfolgreich gestartet in Raum: " + raum.getName());
            for (Spieler s : spielerImRaum) {
                s.setStatus(SpielerStatus.IM_SPIEL);
            }
        } else {
            System.out.println("Spiel konnte nicht gestartet werden!");
        }

        return gestartet;
    }

    // ============================================================
    // 4. HILFSMETHODEN
    // ============================================================

    /**
     * Gibt den SpielService zurueck.
     *
     * @return Der SpielService
     */
    public SpielService getSpielService() {
        return spielService;
    }

    /**
     * Prueft, ob ein Spieler der Host eines Raums ist.
     *
     * @param raumName Der Name des Raums
     * @param spielerName Der Benutzername des Spielers
     * @return true, wenn der Spieler der Host ist
     * @throws SQLException Bei Datenbankfehlern
     */
    public boolean istHost(String raumName, String spielerName) throws SQLException {
        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) return false;
        Spieler spieler = getSpielerByBenutzername(spielerName);
        if (spieler == null) return false;
        return raum.getHostId().equals(spieler.getId());
    }

    /**
     * Gibt die Anzahl der Spieler in einem Raum zurueck.
     *
     * @param raumId Die ID des Raums
     * @return Die Anzahl der Spieler im Raum
     * @throws SQLException Bei Datenbankfehlern
     */
    public int getSpielerAnzahlInRaum(String raumId) throws SQLException {
        List<Spieler> spieler = getMemberOfTheRoom(raumId);
        return spieler != null ? spieler.size() : 0;
    }

    /**
     * Prueft, ob ein Raum voll ist.
     *
     * @param raumId Die ID des Raums
     * @return true, wenn der Raum voll ist
     * @throws SQLException Bei Datenbankfehlern
     */
    public boolean istRaumVoll(String raumId) throws SQLException {
        Spielraum raum = getSpielraum(raumId);
        if (raum == null) return true;
        return getSpielerAnzahlInRaum(raumId) >= raum.getMaxSpieler();
    }

    /**
     * Gibt den Status eines Raums zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Der Status des Raums oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public StatusRaum getRaumStatus(String raumName) throws SQLException {
        Spielraum raum = getSpielraumByName(raumName);
        return raum != null ? raum.getStatus() : null;
    }

    /**
     * Setzt den Status eines Raums.
     *
     * @param raumName Der Name des Raums
     * @param status Der neue Status
     * @throws SQLException Bei Datenbankfehlern
     */
    public void setRaumStatus(String raumName, StatusRaum status) throws SQLException {
        Spielraum raum = getSpielraumByName(raumName);
        if (raum != null) {
            raum.setStatus(status);
            spielraumRepository.update(raum);
        }
    }

    /**
     * Entfernt einen Spieler aus einem Raum.
     * Wenn der Raum danach leer ist, wird er geloescht.
     *
     * @param raumId Die ID des Raums
     * @param spielerId Die ID des Spielers
     * @throws SQLException Bei Datenbankfehlern
     */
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

    /**
     * Prueft, ob ein Spiel gestartet werden kann.
     *
     * @param raumName Der Name des Raums
     * @param hostBenutzername Der Benutzername des Hosts
     * @return true, wenn das Spiel gestartet werden kann
     * @throws SQLException Bei Datenbankfehlern
     */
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
     * @throws IllegalArgumentException Wenn der Raum nicht gefunden wird, der Host nicht berechtigt ist,
     *         oder der Raum voll ist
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

        String botName = findeEindeutigenBotNamen();
        System.out.println("Eindeutiger Bot-Name: " + botName);

        // Bot-Typ korrekt setzen (Einfach oder Komplex)
        String botTypName = "Einfach";
        if (botType != null && (botType.equalsIgnoreCase("Komplex") || botType.equalsIgnoreCase("Complex"))) {
            botTypName = "Komplex";
        }

        Spieler bot = new Spieler(
                botName,
                "Bot",
                botTypName,
                "bot_hash_" + System.currentTimeMillis(),
                botName + "@bot.sushi"
        );
        bot.setStatus(SpielerStatus.ONLINE);
        bot.setAvatarPath("/images/Avatars/bot.png");

        spielerRepository.save(bot);
        spielerRaumRepository.save(bot.getId(), raum.getRaumId());

        System.out.println("Bot " + botName + " (" + botTypName + ") wurde hinzugefuegt");
        return bot;
    }

    /**
     * Findet einen eindeutigen Bot-Namen.
     * Sucht die hoechste vorhandene Bot_Nummer und erhoeht sie um 1.
     *
     * @return Ein eindeutiger Bot-Name (z.B. Bot_5)
     * @throws SQLException Bei Datenbankfehlern
     */
    private String findeEindeutigenBotNamen() throws SQLException {
        List<Spieler> alleSpieler = spielerRepository.getBestSpieler();

        int maxNummer = 0;
        for (Spieler s : alleSpieler) {
            String name = s.getBenutzername();
            if (name != null && name.startsWith("Bot_")) {
                try {
                    String nummerStr = name.replace("Bot_", "");
                    int nummer = Integer.parseInt(nummerStr);
                    if (nummer > maxNummer) {
                        maxNummer = nummer;
                    }
                } catch (NumberFormatException e) {
                    // Ignorieren
                }
            }
        }

        int naechsteNummer = maxNummer + 1;
        return "Bot_" + naechsteNummer;
    }

    /**
     * Prueft, ob ein Spielername ein Bot ist.
     *
     * @param spielerName Der Name des Spielers
     * @return true, wenn es sich um einen Bot handelt
     */
    public boolean istBot(String spielerName) {
        return spielerName != null && spielerName.startsWith("Bot_");
    }

    /**
     * Prueft, ob ein Spieler ein Bot ist.
     *
     * @param spieler Der Spieler
     * @return true, wenn es sich um einen Bot handelt
     */
    public boolean istBot(Spieler spieler) {
        return spieler != null && spieler.getBenutzername() != null &&
                spieler.getBenutzername().startsWith("Bot_");
    }

    /**
     * Gibt den Typ eines Bots zurueck.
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
     * @return true, wenn der Bot erfolgreich entfernt wurde
     * @throws SQLException Bei Datenbankfehlern
     * @throws IllegalArgumentException Wenn der Raum nicht gefunden wird, der Host nicht berechtigt ist,
     *         oder der Bot nicht im Raum ist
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

        System.out.println("Bot " + botName + " wurde aus dem Raum entfernt");
        return true;
    }
}