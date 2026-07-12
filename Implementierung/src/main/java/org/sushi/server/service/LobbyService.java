package org.sushi.server.service;

import org.sushi.server.repository.SpielerRaumRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.repository.SpielraumRepository;
import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Zentraler Service fuer alle Lobby-bezogenen Operationen.
 *
 * @author SEP Gruppe 06
 * @version 13.0 - Mit saveSpielerStats() für Statistiken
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
        //  SpielService mit LobbyService verbinden
        this.spielService.setLobbyService(this);
        System.out.println(" LobbyService initialisiert");
    }

    // ============================================================
    // GETTER
    // ============================================================

    public SpielService getSpielService() {
        return spielService;
    }

    // ============================================================
    // SPIELER-METHODEN
    // ============================================================

    public Spieler getSpielerByBenutzername(String benutzername) throws SQLException {
        return spielerRepository.findByUserName(benutzername);
    }

    public Spieler getSpielerById(String id) throws SQLException {
        return spielerRepository.findById(id);
    }

    public List<BestSpieler> getBestenliste() throws SQLException {
        return spielerRepository.getTop10Spieler();
    }

    // ============================================================
    // NEU: STATISTIKEN SPEICHERN
    // ============================================================

    public void saveSpielerStats(Spieler spieler) throws SQLException {
        spielerRepository.update(spieler);
        System.out.println(" Statistik für " + spieler.getBenutzername() + " gespeichert");
    }

    // ============================================================
    // SPIELRAUM-METHODEN
    // ============================================================

    public List<Spielraum> getAllSpielraeume() throws SQLException {
        List<Spielraum> raeume = spielraumRepository.getAllSpielraeume();
        for (Spielraum raum : raeume) {
            List<Spieler> spieler = getMemberOfTheRoom(raum.getRaumId());
            raum.setSpielerListe(spieler);
        }
        return raeume;
    }

    public Spielraum getSpielraumByName(String name) throws SQLException {
        Spielraum raum = spielraumRepository.findByName(name);
        if (raum != null) {
            List<Spieler> spieler = getMemberOfTheRoom(raum.getRaumId());
            raum.setSpielerListe(spieler);
        }
        return raum;
    }

    public Spielraum getSpielraumById(String raumId) throws SQLException {
        Spielraum raum = spielraumRepository.findById(raumId);
        if (raum != null) {
            List<Spieler> spieler = getMemberOfTheRoom(raum.getRaumId());
            raum.setSpielerListe(spieler);
        }
        return raum;
    }

    public List<Spieler> getMemberOfTheRoom(String raumId) throws SQLException {
        List<String> memberIds = spielerRaumRepository.getAllMembersId(raumId);
        List<Spieler> members = new ArrayList<>();
        for (String id : memberIds) {
            Spieler spieler = spielerRepository.findById(id);
            if (spieler != null) {
                members.add(spieler);
            }
        }
        return members;
    }

    // ============================================================
    // RAUM-VERWALTUNG
    // ============================================================

    public Spielraum erstelleSpielraum(String name, int maxSpieler, String passwort,
                                       Spieler host, int timerEinstellung) throws SQLException {
        System.out.println("=== [LobbyService] erstelleSpielraum ===");
        System.out.println(" Name: " + name);
        System.out.println(" MaxSpieler: " + maxSpieler);
        System.out.println(" Host: " + host.getBenutzername());

        Spielraum existing = spielraumRepository.findByName(name);
        if (existing != null) {
            throw new IllegalArgumentException("Raumname bereits vergeben: " + name);
        }

        String raumId = UUID.randomUUID().toString();
        boolean isPrivat = passwort != null && !passwort.isEmpty();

        Spielraum raum = new Spielraum(
                raumId,
                name,
                isPrivat ? passwort : null,
                maxSpieler,
                isPrivat,
                StatusRaum.WARTEND,
                timerEinstellung,
                host.getId()
        );

        spielraumRepository.save(raum);
        spielerRaumRepository.save(host.getId(), raumId);

        System.out.println(" Raum erstellt: " + name);
        return raum;
    }

    public boolean beitreten(String raumId, String spielerId, String passwort) throws SQLException {
        System.out.println("=== [LobbyService] beitreten ===");
        System.out.println("RaumId: " + raumId);
        System.out.println(" SpielerId: " + spielerId);

        Spielraum raum = getSpielraumById(raumId);
        if (raum == null) {
            System.out.println(" Raum nicht gefunden!");
            return false;
        }

        if (raum.getStatus() == StatusRaum.LAUFEND) {
            System.out.println(" Spiel läuft bereits!");
            return false;
        }

        List<Spieler> mitglieder = getMemberOfTheRoom(raumId);
        if (mitglieder.size() >= raum.getMaxSpieler()) {
            System.out.println(" Raum ist voll!");
            return false;
        }

        boolean alreadyInRoom = mitglieder.stream()
                .anyMatch(s -> s.getId().equals(spielerId));
        if (alreadyInRoom) {
            System.out.println(" Spieler bereits im Raum!");
            return true;
        }

        if (raum.isPrivat() && raum.getPassWort() != null) {
            if (!raum.getPassWort().equals(passwort)) {
                System.out.println("Falsches Passwort!");
                return false;
            }
        }

        spielerRaumRepository.save(spielerId, raumId);
        System.out.println(" Spieler " + spielerId + " hat Raum " + raumId + " beigetreten");
        return true;
    }

    public boolean loescheSpielraum(String raumName, String hostBenutzername) throws SQLException {
        System.out.println("=== [LobbyService] loescheSpielraum ===");
        System.out.println("RaumName: " + raumName);
        System.out.println(" Host: " + hostBenutzername);

        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        Spieler host = getSpielerByBenutzername(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host darf den Raum löschen!");
        }

        if (raum.getStatus() == StatusRaum.LAUFEND) {
            spielService.beendeSpiel(raumName);
            raum.setStatus(StatusRaum.WARTEND);
            spielraumRepository.update(raum);
        }

        spielerRaumRepository.deleteByRoom(raum.getRaumId());
        spielraumRepository.delete(raum);

        System.out.println("Raum " + raumName + " gelöscht");
        return true;
    }

    // ============================================================
    // SPIEL-START
    // ============================================================

    public boolean starteSpiel(String raumName, String hostBenutzername) throws SQLException {
        System.out.println("=== [LobbyService] starteSpiel ===");
        System.out.println(" RaumName: " + raumName);
        System.out.println(" Host: " + hostBenutzername);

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
            throw new IllegalArgumentException("Nicht genug Spieler! Mindestens 2 Spieler benötigt.");
        }

        spielService.erstelleSpiel(raum, spielerImRaum);
        boolean gestartet = spielService.starteSpiel(raumName);

        if (gestartet) {
            raum.setStatus(StatusRaum.LAUFEND);
            spielraumRepository.update(raum);

            for (Spieler s : spielerImRaum) {
                s.setStatus(SpielerStatus.IM_SPIEL);
            }
            System.out.println(" Spiel erfolgreich gestartet in Raum: " + raumName);
        }

        return gestartet;
    }

    // ============================================================
    // BOT-METHODEN
    // ============================================================

    public Spieler addBot(String raumName, String hostBenutzername, String botType) throws SQLException {
        System.out.println("=== [LobbyService] addBot ===");
        System.out.println("RaumName: " + raumName);
        System.out.println(" Host: " + hostBenutzername);
        System.out.println("BotType: " + botType);

        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        Spieler host = getSpielerByBenutzername(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host kann Bots hinzufügen!");
        }

        List<Spieler> spielerImRaum = getMemberOfTheRoom(raum.getRaumId());
        if (spielerImRaum.size() >= raum.getMaxSpieler()) {
            throw new IllegalArgumentException("Raum ist voll! Maximal " + raum.getMaxSpieler() + " Spieler erlaubt.");
        }

        String botName = findeEindeutigenBotNamen();
        System.out.println("Bot-Name: " + botName);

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

        System.out.println(" Bot " + botName + " (" + botTypName + ") hinzugefügt");
        return bot;
    }

    public boolean removeBot(String raumName, String hostBenutzername, String botName) throws SQLException {
        System.out.println("=== [LobbyService] removeBot ===");
        System.out.println("RaumName: " + raumName);
        System.out.println(" Host: " + hostBenutzername);
        System.out.println(" Bot: " + botName);

        Spielraum raum = getSpielraumByName(raumName);
        if (raum == null) {
            throw new IllegalArgumentException("Raum nicht gefunden: " + raumName);
        }

        Spieler host = getSpielerByBenutzername(hostBenutzername);
        if (host == null || !raum.getHostId().equals(host.getId())) {
            throw new IllegalArgumentException("Nur der Host kann Bots entfernen!");
        }

        Spieler bot = getSpielerByBenutzername(botName);
        if (bot == null || !bot.istBot()) {
            throw new IllegalArgumentException("Bot nicht gefunden: " + botName);
        }

        List<Spieler> spielerImRaum = getMemberOfTheRoom(raum.getRaumId());
        boolean botImRaum = spielerImRaum.stream().anyMatch(s -> s.getId().equals(bot.getId()));
        if (!botImRaum) {
            throw new IllegalArgumentException("Bot " + botName + " ist nicht im Raum!");
        }

        spielerRaumRepository.deleteUser(bot.getId());
        System.out.println("Bot " + botName + " entfernt");
        return true;
    }

    // ============================================================
    // HILFSMETHODEN
    // ============================================================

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

        return "Bot_" + (maxNummer + 1);
    }
}