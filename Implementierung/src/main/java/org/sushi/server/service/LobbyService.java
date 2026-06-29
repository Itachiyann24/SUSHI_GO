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
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class LobbyService {

    // ============================================================
    // FELDER
    // ============================================================

    private final SpielraumRepository spielraumRepository;
    private final SpielerRepository spielerRepository;
    private final SpielerRaumRepository spielerRaumRepository;
    private final SpielService spielService;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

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

    public Spielraum getSpielraum(String raumId) throws SQLException {
        Spielraum spielraum = spielraumRepository.findById(raumId);
        if (spielraum != null) {
            List<Spieler> spieler = getMemberOfTheRoom(spielraum.getRaumId());
            spielraum.setSpielerListe(spieler);
        }
        return spielraum;
    }

    public Spielraum getSpielraumByName(String name) throws SQLException {
        Spielraum spielraum = spielraumRepository.findByName(name);
        if (spielraum != null) {
            List<Spieler> spieler = getMemberOfTheRoom(spielraum.getRaumId());
            spielraum.setSpielerListe(spieler);
        }
        return spielraum;
    }

    public Spieler getSpielerByBenutzername(String benutzername) throws SQLException {
        return spielerRepository.findByUserName(benutzername);
    }

    public Spieler getSpielerById(String id) throws SQLException {
        return spielerRepository.findById(id);
    }

    public List<BestSpieler> getBestenliste() throws SQLException {
        return spielerRepository.getBestSpieler().stream()
                .map(Spieler::toBestSpieler)
                .toList();
    }

    // ============================================================
    // 2. METHODEN ZUM VERWALTEN VON SPIELRAeUMEN
    // ============================================================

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
     * Löscht einen Spielraum.
     * Si le jeu est en cours (LAUFEND), il est d'abord arrêté.
     *
     * @param raumName Der Name des zu loeschenden Raums
     * @param hostBenutzername Der Benutzername des Hosts (Autorisierung)
     * @return true, wenn der Raum erfolgreich geloescht wurde
     * @throws SQLException Bei Datenbankfehlern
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

        // ⬇️ SI LE JEU EST LAUFEND, LE TERMINER D'ABORD
        if (raum.getStatus() == StatusRaum.LAUFEND) {
            System.out.println("Spiel ist LAUFEND - Versuche es zu beenden...");

            // Forcer l'arrêt du jeu
            boolean stopped = spielService.forceStopGame(raumName);

            if (stopped) {
                System.out.println("Spiel erfolgreich gestoppt für Raum: " + raumName);
            } else {
                System.out.println("Aucun jeu actif trouvé pour la salle: " + raumName);
            }

            // Attendre un peu que la session soit nettoyée
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Recharger le statut de la salle depuis la base de données
            raum = spielraumRepository.findByName(raumName);
            if (raum == null) {
                throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
            }

            // Forcer le statut de la salle sur WARTEND
            System.out.println("Force le statut de la salle sur WARTEND");
            raum.setStatus(StatusRaum.WARTEND);
            spielraumRepository.update(raum);
        }

        // 4. Alle Spieler aus dem Raum entfernen
        spielerRaumRepository.deleteByRoom(raum.getRaumId());

        // 5. Raum aus der Datenbank löschen
        spielraumRepository.delete(raum);

        System.out.println("Raum " + raumName + " wurde geloescht");
        return true;
    }

    // ============================================================
    // 3. METHODEN ZUM STARTEN VON SPIELEN
    // ============================================================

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

        for (Spieler spieler : spielerImRaum) {
            session.addSpieler(spieler);
            System.out.println("  - Spieler hinzugefuegt: " + spieler.getBenutzername());
        }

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

    public boolean istBot(String spielerName) {
        return spielerName != null && spielerName.startsWith("Bot_");
    }

    public boolean istBot(Spieler spieler) {
        return spieler != null && spieler.getBenutzername() != null &&
                spieler.getBenutzername().startsWith("Bot_");
    }

    public String getBotTyp(Spieler spieler) {
        if (spieler == null || !istBot(spieler)) {
            return null;
        }
        return spieler.getNachName();
    }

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