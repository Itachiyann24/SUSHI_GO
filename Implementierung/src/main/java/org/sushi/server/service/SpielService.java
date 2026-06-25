package org.sushi.server.service;

import org.sushi.server.logic.BotEntscheidungsLogik;
import org.sushi.server.logic.Kartenweitergabe;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spiel;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;
import org.sushi.shared.model.SpielSession;
import org.sushi.shared.dto.SpielStatusDTO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SpielService {

    private final Map<String, Spiel> aktiveSpiele;
    private final Map<String, SpielSession> aktiveSessions;
    private final BotEntscheidungsLogik botLogik;
    private final Kartenweitergabe kartenweitergabe;

    public SpielService() {
        this.aktiveSpiele = new ConcurrentHashMap<>();
        this.aktiveSessions = new ConcurrentHashMap<>();
        this.botLogik = new BotEntscheidungsLogik();
        this.kartenweitergabe = new Kartenweitergabe();
    }

    // ============================================================
    // 1. SESSION-VERWALTUNG
    // ============================================================

    public SpielSession createSession(Spielraum raum) {
        SpielSession session = new SpielSession(raum.getRaumId(), raum.getName());
        aktiveSessions.put(raum.getRaumId(), session);
        System.out.println("Spielsession erstellt fuer Raum: " + raum.getName());
        return session;
    }

    public SpielSession getSession(String raumId) {
        return aktiveSessions.get(raumId);
    }

    public SpielSession getSessionByName(String raumName) {
        for (SpielSession session : aktiveSessions.values()) {
            if (session.getRaumName().equals(raumName)) {
                return session;
            }
        }
        return null;
    }

    public boolean isSessionActive(String raumName) {
        return getSessionByName(raumName) != null;
    }

    public void beendeSession(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session != null) {
            aktiveSessions.remove(session.getRaumId());
            System.out.println("Spielsession beendet fuer Raum: " + raumName);
        }
    }

    // ============================================================
    // 2. SPIEL-VERWALTUNG
    // ============================================================

    public Spiel erstelleSpiel(Spielraum raum, List<Spieler> spieler) {
        if (spieler.size() < 2) {
            throw new IllegalArgumentException("Mindestens 2 Spieler benoetigt!");
        }

        Spiel spiel = new Spiel(spieler);
        aktiveSpiele.put(raum.getRaumId(), spiel);

        // Session mit Spiel verbinden
        SpielSession session = getSession(raum.getRaumId());
        if (session != null) {
            spiel.setSession(session);
        }

        System.out.println("Neues Spiel erstellt fuer Raum: " + raum.getName());
        System.out.println("Spieler: " + spieler.size());

        return spiel;
    }

    public boolean starteSpiel(String raumId) {
        Spiel spiel = aktiveSpiele.get(raumId);
        if (spiel == null) {
            System.err.println("Kein Spiel gefunden fuer Raum: " + raumId);
            return false;
        }

        spiel.starteSpiel();

        SpielSession session = getSession(raumId);
        if (session != null) {
            spiel.updateSessionStatus(session);
            // Karten fuer Enthuellung synchronisieren
            spiel.syncRevealCardsToSession(session);
        }

        System.out.println("Spiel gestartet fuer Raum: " + raumId);
        return true;
    }

    public Spiel getSpiel(String raumId) {
        return aktiveSpiele.get(raumId);
    }

    public void beendeSpiel(String raumId) {
        Spiel spiel = aktiveSpiele.remove(raumId);
        if (spiel != null) {
            System.out.println("Spiel beendet fuer Raum: " + raumId);
        }
        SpielSession session = getSession(raumId);
        beendeSession(session != null ? session.getRaumName() : null);
    }

    public boolean istSpielAktiv(String raumId) {
        return aktiveSpiele.containsKey(raumId);
    }

    // ============================================================
    // 3. KARTENAUSWAHL (SIMULTAN)
    // ============================================================

    public boolean waehleKarte(String raumName, String spielerName,
                               String kartenName, int runde, int zug) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden fuer Raum: " + raumName);
            return false;
        }

        if (session.getAktuelleRunde() != runde) {
            System.err.println("Runde stimmt nicht ueberein. Erwartet: " +
                    session.getAktuelleRunde() + ", Erhalten: " + runde);
            return false;
        }

        if (session.getAktuellerZug() != zug) {
            System.err.println("Zug stimmt nicht ueberein. Erwartet: " +
                    session.getAktuellerZug() + ", Erhalten: " + zug);
            return false;
        }

        String spielerId = getSpielerIdByName(session, spielerName);
        if (spielerId == null) {
            System.err.println("Spieler nicht gefunden: " + spielerName);
            return false;
        }

        if (session.spielerHatGewaehlt(spielerId, zug)) {
            System.err.println("Spieler " + spielerName + " hat bereits gewaehlt!");
            return false;
        }

        boolean success = session.karteWaehlen(spielerId, kartenName, zug);
        if (!success) {
            return false;
        }

        System.out.println("Spieler " + spielerName + " waehlt: " + kartenName +
                " (" + session.getAnzahlGewaehlt(zug) + "/" + session.getSpielerAnzahl() + " Spieler)");

        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("ALLE Spieler haben gewaehlt! (Zug " + zug + ")");
            session.setSpielStatus("REVEAL");
            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);
            System.out.println("Karten fuer Enthuellung gespeichert: " + karten);
        }

        return true;
    }

    public boolean alleSpielerHabenGewaehlt(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return false;
        }
        return session.alleSpielerHabenGewaehlt(session.getAktuellerZug());
    }

    public Map<String, String> getGewaehlteKarten(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return Map.of();
        }
        return session.getAktuelleKartenMitNamen();
    }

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

    private String getSpielerIdByName(SpielSession session, String spielerName) {
        for (var entry : session.getSpieler().entrySet()) {
            if (entry.getValue().getBenutzername().equals(spielerName)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public List<SpielSession> getAktiveSessions() {
        return new ArrayList<>(aktiveSessions.values());
    }

    public List<Spiel> getAktiveSpiele() {
        return new ArrayList<>(aktiveSpiele.values());
    }

    // ============================================================
    // 5. BOT-INTEGRATION
    // ============================================================

    public boolean fuehreZugAus(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Keine Session gefunden fuer Raum: " + raumName);
            return false;
        }

        Map<String, Spieler> spielerMap = session.getSpieler();
        int aktuellerZug = session.getAktuellerZug();
        int aktuelleRunde = session.getAktuelleRunde();

        System.out.println("Fuehre Zug " + aktuellerZug + " in Runde " + aktuelleRunde + " aus");

        for (Spieler spieler : spielerMap.values()) {
            String spielerId = spieler.getId();

            if (session.spielerHatGewaehlt(spielerId, aktuellerZug)) {
                continue;
            }

            if (istBot(spieler)) {
                Karte gewaehlteKarte = botLogik.entscheide(
                    spieler,
                    session.getSpielerInReihenfolge(),
                    aktuelleRunde,
                    aktuellerZug,
                    istKomplexerBot(spieler)
                );

                if (gewaehlteKarte != null) {
                    spieler.getHand().karteEntfernen(gewaehlteKarte);
                    session.karteWaehlen(spielerId, gewaehlteKarte.getName(), aktuellerZug);
                    System.out.println("Bot " + spieler.getBenutzername() + " waehlt: " + gewaehlteKarte.getName());
                } else {
                    System.out.println("Bot " + spieler.getBenutzername() + " hat keine Karten mehr!");
                }
            }
        }

        boolean alleGewaehlt = session.alleSpielerHabenGewaehlt(aktuellerZug);

        if (alleGewaehlt) {
            System.out.println("Alle Spieler haben gewaehlt! (Zug " + aktuellerZug + ")");
            session.setSpielStatus("REVEAL");
            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);
            System.out.println("Karten fuer Enthuellung (Bot): " + karten);
        }

        return alleGewaehlt;
    }

    private boolean istBot(Spieler spieler) {
        return spieler != null && spieler.getBenutzername() != null &&
               spieler.getBenutzername().contains("_Bot_");
    }

    private boolean istKomplexerBot(Spieler spieler) {
        if (!istBot(spieler)) {
            return false;
        }
        return spieler.getNachName() != null && spieler.getNachName().equals("Komplex");
    }

    public SpielStatusDTO getSpielStatus(String raumName, String spielerName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return new SpielStatusDTO("NO_GAME", 0, 0, 0, Map.of(), null);
        }

        // Punkte des Spielers
        int punkte = 0;
        Spieler spieler = null;
        for (Spieler s : session.getSpieler().values()) {
            if (s.getBenutzername().equals(spielerName)) {
                spieler = s;
                punkte = s.getPunkte();
                break;
            }
        }

        String status = session.getSpielStatus();
        int runde = session.getAktuelleRunde();
        int zug = session.getAktuellerZug();

        Map<String, String> alleKarten = new HashMap<>();
        if ("REVEAL".equals(status)) {
            // 1. Versuche aus gespeicherter Enthuellung
            alleKarten = session.getGewaehlteKartenFuerEnthuellung();
            
            // 2. Falls leer, versuche aktuelle Karten
            if (alleKarten == null || alleKarten.isEmpty()) {
                alleKarten = session.getAktuelleKartenMitNamen();
                if (!alleKarten.isEmpty()) {
                    session.setGewaehlteKartenFuerEnthuellung(alleKarten);
                }
            }
            
            // 3. Falls immer noch leer, versuche alle gewaehlten Karten
            if (alleKarten == null || alleKarten.isEmpty()) {
                alleKarten = session.getAlleGewaehltenKartenMitNamen();
                if (!alleKarten.isEmpty()) {
                    session.setGewaehlteKartenFuerEnthuellung(alleKarten);
                }
            }
            
            System.out.println("REVEAL Karten (final): " + alleKarten);
        }

        // Handkarten des Spielers
        List<String> handKarten = new ArrayList<>();
        if (spieler != null) {
            for (Karte k : spieler.getHand().getKarten()) {
                handKarten.add(k.getName());
            }
        }

        return new SpielStatusDTO(
            status,
            runde,
            zug,
            punkte,
            alleKarten != null ? alleKarten : Map.of(),
            null,
            handKarten
        );
    }

    public List<Spieler> getBotsInSession(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return new ArrayList<>();
        }

        List<Spieler> bots = new ArrayList<>();
        for (Spieler spieler : session.getSpieler().values()) {
            if (istBot(spieler)) {
                bots.add(spieler);
            }
        }
        return bots;
    }

    public int fuehreBotZuegeAus(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return 0;
        }

        int botZuege = 0;
        int aktuellerZug = session.getAktuellerZug();

        for (Spieler bot : getBotsInSession(raumName)) {
            String spielerId = bot.getId();

            if (session.spielerHatGewaehlt(spielerId, aktuellerZug)) {
                continue;
            }

            Karte gewaehlteKarte = botLogik.entscheide(
                bot,
                session.getSpielerInReihenfolge(),
                session.getAktuelleRunde(),
                aktuellerZug,
                istKomplexerBot(bot)
            );

            if (gewaehlteKarte != null) {
                bot.getHand().karteEntfernen(gewaehlteKarte);
                session.karteWaehlen(spielerId, gewaehlteKarte.getName(), aktuellerZug);
                botZuege++;
                System.out.println("Bot " + bot.getBenutzername() + " spielt: " + gewaehlteKarte.getName());
            }
        }

        return botZuege;
    }

    // ============================================================
    // 6. KARTENWEITERGABE
    // ============================================================

    public boolean gebeKartenWeiter(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden fuer Raum: " + raumName);
            return false;
        }

        List<Spieler> spieler = session.getSpielerInReihenfolge();
        if (spieler.size() < 2) {
            System.err.println("Nicht genug Spieler fuer Kartenweitergabe!");
            return false;
        }

        boolean hasCards = false;
        for (Spieler s : spieler) {
            if (!s.getHand().isEmpty()) {
                hasCards = true;
                break;
            }
        }

        if (!hasCards) {
            System.out.println("Keine Karten mehr zum Weitergeben - Runde beendet");
            session.setSpielStatus("ROUND_END");
            return true;
        }

        System.out.println("Fuehre Kartenweitergabe aus fuer Raum: " + raumName);
        kartenweitergabe.gebeKartenWeiter(spieler);

        session.setSpielStatus("WAITING");
        session.naechsterZug();

        return true;
    }

    public boolean kannKartenWeitergegebenWerden(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return false;
        }

        if (!session.alleSpielerHabenGewaehlt(session.getAktuellerZug())) {
            return false;
        }

        for (Spieler spieler : session.getSpielerInReihenfolge()) {
            if (!spieler.getHand().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    // ============================================================
    // 7. SYNCHRONISATION
    // ============================================================

    public void synchronisiereStatus(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) return;

        Spiel spiel = getSpiel(session.getRaumId());
        if (spiel == null) {
            session.setSpielStatus("WAITING");
            return;
        }

        spiel.updateSessionStatus(session);
        // Karten fuer Enthuellung synchronisieren
        spiel.syncRevealCardsToSession(session);
        debugSessionState(raumName);
    }

    // ============================================================
    // 8. DEBUG
    // ============================================================

    public void debugSessionState(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.out.println("DEBUG: Session null fuer " + raumName);
            return;
        }
        System.out.println("=== DEBUG SESSION ===");
        System.out.println("Raum: " + raumName);
        System.out.println("Runde: " + session.getAktuelleRunde());
        System.out.println("Zug: " + session.getAktuellerZug());
        System.out.println("Status: " + session.getSpielStatus());
        System.out.println("Spieler: " + session.getSpielerAnzahl());
        System.out.println("Gewaehlte Karten: " + session.getAnzahlGewaehlt(session.getAktuellerZug()) + "/" + session.getSpielerAnzahl());
        Map<String, String> reveal = session.getGewaehlteKartenFuerEnthuellung();
        System.out.println("Karten fuer Enthuellung: " + (reveal != null ? reveal : "null"));
        System.out.println("====================");
    }
}
