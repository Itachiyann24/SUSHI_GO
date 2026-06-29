package org.sushi.server.service;

import org.sushi.server.logic.BotEntscheidungsLogik;
import org.sushi.server.logic.Kartenweitergabe;
import org.sushi.server.logic.PunkteBerechnung;
import org.sushi.shared.model.*;
import org.sushi.shared.dto.SpielStatusDTO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Zentrale Service-Klasse fuer die Verwaltung von Spielen.
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class SpielService {

    // ============================================================
    // FELDER
    // ============================================================

    private final Map<String, Spiel> aktiveSpiele;
    private final Map<String, SpielSession> aktiveSessions;
    private final BotEntscheidungsLogik botLogik;
    private final Kartenweitergabe kartenweitergabe;
    private final PunkteBerechnung punkteBerechnung;
    private final ScheduledExecutorService timerExecutor;
    private final Map<String, TimerTaskEntry> timerTasks;
    private static final int MAX_TIMER_SEKUNDEN = 30;

    private static class TimerTaskEntry {
        private final ScheduledExecutorService executor;
        private boolean running;

        public TimerTaskEntry(ScheduledExecutorService executor) {
            this.executor = executor;
            this.running = true;
        }

        public void stop() {
            this.running = false;
            this.executor.shutdownNow();
        }

        public boolean isRunning() {
            return running;
        }
    }

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    public SpielService() {
        this.aktiveSpiele = new ConcurrentHashMap<>();
        this.aktiveSessions = new ConcurrentHashMap<>();
        this.botLogik = new BotEntscheidungsLogik();
        this.kartenweitergabe = new Kartenweitergabe();
        this.punkteBerechnung = new PunkteBerechnung();
        this.timerExecutor = Executors.newScheduledThreadPool(10);
        this.timerTasks = new ConcurrentHashMap<>();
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
        stopTimerTask(raumName);
        SpielSession session = getSessionByName(raumName);
        if (session != null) {
            session.setAktiv(false);
            aktiveSessions.remove(session.getRaumId());
            System.out.println("Spielsession beendet fuer Raum: " + raumName);
        }
    }

    /**
     * Force l'arrêt d'un jeu dans une salle.
     * Cette méthode met fin à la session et au timer.
     *
     * @param raumName Le nom de la salle
     * @return true si la session a été arrêtée
     */
    public boolean forceStopGame(String raumName) {
        System.out.println("=== forceStopGame ===");
        System.out.println("RaumName: " + raumName);

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.out.println("Aucune session active pour cette salle");
            return false;
        }

        // Marquer la session comme terminée
        session.setAktiv(false);
        session.setSpielStatus("GAME_END");

        // Arrêter le timer
        stopTimerTask(raumName);

        // Supprimer la session
        aktiveSessions.remove(session.getRaumId());

        // Supprimer le jeu associé
        aktiveSpiele.remove(session.getRaumId());

        System.out.println("Jeu forcé à se terminer pour la salle: " + raumName);
        return true;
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

        SpielSession session = getSession(raum.getRaumId());
        if (session != null) {
            spiel.setSession(session);
            session.resetTimer();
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
            spiel.syncRevealCardsToSession(session);
            startTimerTask(session.getRaumName());
            session.setSpielStatus("WAITING");
            session.resetTimer();
            synchronisiereStatus(raumId);
        }

        System.out.println("Spiel gestartet fuer Raum: " + raumId);
        return true;
    }

    public Spiel getSpiel(String raumId) {
        return aktiveSpiele.get(raumId);
    }

    public void beendeSpielSitzung(String raumId) {
        SpielSession session = getSession(raumId);
        if (session != null) {
            stopTimerTask(session.getRaumName());
        }

        Spiel spiel = aktiveSpiele.remove(raumId);
        if (spiel != null) {
            System.out.println("Spiel beendet fuer Raum: " + raumId);
        }
        beendeSession(session != null ? session.getRaumName() : null);
    }

    public boolean istSpielAktiv(String raumId) {
        return aktiveSpiele.containsKey(raumId);
    }

    // ============================================================
    // 3. TIMER-VERWALTUNG
    // ============================================================

    private void startTimerTask(String raumName) {
        stopTimerTask(raumName);

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden fuer Timer-Task: " + raumName);
            return;
        }

        session.resetTimer();

        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        TimerTaskEntry entry = new TimerTaskEntry(executor);
        timerTasks.put(raumName, entry);

        executor.scheduleAtFixedRate(() -> {
            try {
                if (!entry.isRunning() || !session.isAktiv()) {
                    return;
                }

                if ("WAITING".equals(session.getSpielStatus())) {
                    session.decrementTimer();
                    int timerSekunden = session.getTimerSekunden();

                    System.out.println("Timer " + raumName + ": " + timerSekunden + "s");

                    if (timerSekunden <= 0) {
                        System.out.println("Timer abgelaufen in Raum: " + raumName);
                        handleTimerExpired(raumName);
                    }
                } else if ("REVEAL".equals(session.getSpielStatus())) {
                    session.setTimerSekunden(0);
                }

            } catch (Exception e) {
                System.err.println("Timer-Task Fehler fuer " + raumName + ": " + e.getMessage());
            }
        }, 0, 1, TimeUnit.SECONDS);

        System.out.println("Timer-Task gestartet fuer Raum: " + raumName);
    }

    private void stopTimerTask(String raumName) {
        TimerTaskEntry entry = timerTasks.remove(raumName);
        if (entry != null) {
            entry.stop();
            System.out.println("Timer-Task gestoppt fuer Raum: " + raumName);
        }
    }

    private void handleTimerExpired(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) return;

        int zug = session.getAktuellerZug();
        List<String> spielerOhneWahl = session.getSpielerOhneWahl(zug);

        if (spielerOhneWahl.isEmpty()) {
            if (session.alleSpielerHabenGewaehlt(zug)) {
                session.setSpielStatus("REVEAL");
                Map<String, String> karten = session.getAktuelleKartenMitNamen();
                session.setGewaehlteKartenFuerEnthuellung(karten);
                System.out.println("REVEAL: Alle haben gewaehlt - Karten: " + karten);
                continueSpiel(raumName);
            }
            return;
        }

        System.out.println("Automatische Wahl fuer " + spielerOhneWahl.size() + " Spieler");

        for (String spielerId : spielerOhneWahl) {
            Spieler spieler = session.getSpieler().get(spielerId);
            if (spieler == null) continue;

            Karte gewaehlteKarte = null;

            if (istBot(spieler)) {
                gewaehlteKarte = botLogik.entscheide(
                        spieler,
                        session.getSpielerInReihenfolge(),
                        session.getAktuelleRunde(),
                        zug,
                        istKomplexerBot(spieler)
                );
            } else {
                if (!spieler.getHand().isEmpty()) {
                    gewaehlteKarte = botLogik.automatischeWahl(spieler);
                }
            }

            if (gewaehlteKarte != null) {
                spieler.getHand().karteEntfernen(gewaehlteKarte);
                session.karteWaehlen(spielerId, gewaehlteKarte.getName(), zug);
                System.out.println("Automatische Wahl fuer " + spieler.getBenutzername() +
                        ": " + gewaehlteKarte.getName());
            }
        }

        if (session.alleSpielerHabenGewaehlt(zug)) {
            session.setSpielStatus("REVEAL");
            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);
            System.out.println("REVEAL: Alle haben gewaehlt - Karten: " + karten);
            continueSpiel(raumName);
        }

        session.resetTimer();
    }

    public void resetTimer(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session != null) {
            session.resetTimer();
            System.out.println("Timer zurueckgesetzt fuer Raum: " + raumName);
        }
    }

    public int getTimerSekunden(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return MAX_TIMER_SEKUNDEN;
        }
        return session.getTimerSekunden();
    }

    // ============================================================
    // 4. KARTENAUSWAHL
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
            session.resetTimer();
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
    // 5. HILFSMETHODEN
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
    // 6. BOT-INTEGRATION
    // ============================================================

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
            session.resetTimer();
            continueSpiel(raumName);
        }

        return alleGewaehlt;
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
    // 7. KARTENWEITERGABE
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
    // 8. CONTINUE SPIEL
    // ============================================================

    public boolean continueSpiel(String raumName) {
        System.out.println("=== continueSpiel ===");
        System.out.println("RaumName: " + raumName);

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden fuer Raum: " + raumName);
            return false;
        }

        System.out.println("Aktueller Status: " + session.getSpielStatus());
        System.out.println("Aktuelle Runde: " + session.getAktuelleRunde());
        System.out.println("Aktueller Zug: " + session.getAktuellerZug());

        int zug = session.getAktuellerZug();
        boolean alleGewaehlt = session.alleSpielerHabenGewaehlt(zug);
        System.out.println("Alle Spieler haben gewaehlt (Zug " + zug + ")? " + alleGewaehlt);

        if (!alleGewaehlt) {
            System.err.println("Nicht alle Spieler haben gewaehlt!");
            List<String> ohneWahl = session.getSpielerOhneWahl(zug);
            System.err.println("Spieler ohne Wahl: " + ohneWahl);
            return false;
        }

        if ("WAITING".equals(session.getSpielStatus()) || "NEW_ROUND".equals(session.getSpielStatus())) {
            System.out.println("Status ist bereits " + session.getSpielStatus() + ", nichts zu tun");
            return true;
        }

        if (!"REVEAL".equals(session.getSpielStatus())) {
            System.out.println("Status ist nicht REVEAL! Aktuell: " + session.getSpielStatus());
            session.setSpielStatus("REVEAL");
        }

        Map<String, String> karten = session.getAktuelleKartenMitNamen();
        session.setGewaehlteKartenFuerEnthuellung(karten);
        System.out.println("Karten fuer Enthuellung gespeichert: " + karten);

        boolean weitergegeben = gebeKartenWeiter(raumName);

        if (weitergegeben) {
            session.clearChoicesForTurn(zug);

            boolean hasCards = false;
            for (Spieler spieler : session.getSpielerInReihenfolge()) {
                if (!spieler.getHand().isEmpty()) {
                    hasCards = true;
                    break;
                }
            }

            if (!hasCards) {
                System.out.println("Runde " + session.getAktuelleRunde() + " beendet!");

                werteRundeAus(raumName);

                if (session.getAktuelleRunde() >= 3) {
                    session.setSpielStatus("GAME_END");
                    System.out.println("SPIEL BEENDET!");
                    String gewinner = beendeSpiel(raumName);
                    System.out.println("GEWINNER: " + gewinner);
                } else {
                    session.naechsteRunde();
                    session.setSpielStatus("NEW_ROUND");
                    System.out.println("Neue Runde: " + session.getAktuelleRunde());
                }
            } else {
                session.naechsterZug();
                session.setSpielStatus("WAITING");
                session.resetTimer();
                System.out.println("Naechster Zug: " + session.getAktuellerZug());
            }

            synchronisiereStatusOhneUeberschreiben(raumName);
            debugSessionState(raumName);
            return true;
        }

        return false;
    }

    // ============================================================
    // 9. SYNCHRONISATION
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
        spiel.syncRevealCardsToSession(session);
        debugSessionState(raumName);
    }

    public void synchronisiereStatusOhneUeberschreiben(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) return;

        Spiel spiel = getSpiel(session.getRaumId());
        if (spiel == null) {
            String status = session.getSpielStatus();
            if (!"WAITING".equals(status) && !"NEW_ROUND".equals(status)) {
                session.setSpielStatus("WAITING");
            }
            return;
        }

        String aktuellerStatus = session.getSpielStatus();
        System.out.println("synchronisiereStatusOhneUeberschreiben: Aktueller Status = " + aktuellerStatus);

        if ("WAITING".equals(aktuellerStatus) || "NEW_ROUND".equals(aktuellerStatus)) {
            System.out.println("Status " + aktuellerStatus + " wird beibehalten");
            session.setAktuelleRunde(spiel.getAktuelleRunde());
            session.setAktuellerZug(spiel.getAktuellerZug());
            session.setMaxZuegeProRunde(spiel.getKartenProSpieler());
            session.resetTimer();
        } else {
            spiel.updateSessionStatus(session);
        }

        spiel.syncRevealCardsToSession(session);
        debugSessionState(raumName);
    }

    // ============================================================
    // 10. SPIELSTATUS - MIT TIMER
    // ============================================================

    public SpielStatusDTO getSpielStatus(String raumName, String spielerName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return new SpielStatusDTO("NO_GAME", 0, 0, 0, Map.of(), null, null, 0);
        }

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

        int timerSekunden = session.getTimerSekunden();
        if (timerSekunden < 0) {
            timerSekunden = 0;
        }

        Map<String, String> alleKarten = new HashMap<>();
        if ("REVEAL".equals(status)) {
            alleKarten = session.getGewaehlteKartenFuerEnthuellung();

            if (alleKarten == null || alleKarten.isEmpty()) {
                alleKarten = session.getAktuelleKartenMitNamen();
                if (!alleKarten.isEmpty()) {
                    session.setGewaehlteKartenFuerEnthuellung(alleKarten);
                }
            }

            if (alleKarten == null || alleKarten.isEmpty()) {
                alleKarten = session.getAlleGewaehltenKartenMitNamen();
                if (!alleKarten.isEmpty()) {
                    session.setGewaehlteKartenFuerEnthuellung(alleKarten);
                }
            }

            timerSekunden = 0;
            System.out.println("REVEAL Karten (final): " + alleKarten);
        }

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
                handKarten,
                timerSekunden
        );
    }

    // ============================================================
    // 11. PUNKTE UND SPIELENDE
    // ============================================================

    public boolean werteRundeAus(String raumName) {
        System.out.println("=== werteRundeAus ===");
        System.out.println("RaumName: " + raumName);

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden!");
            return false;
        }

        Runde runde = new Runde(session.getAktuelleRunde(), session.getSpielerInReihenfolge());

        Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();
        if (karten == null || karten.isEmpty()) {
            System.err.println("Keine Karten fuer Enthuellung gefunden!");
            return false;
        }

        System.out.println("Karten fuer Runde " + runde.getRundenNummer() + ": " + karten);

        for (Map.Entry<String, String> entry : karten.entrySet()) {
            String spielerName = entry.getKey();
            String kartenName = entry.getValue();

            Spieler spieler = null;
            for (Spieler s : session.getSpieler().values()) {
                if (s.getBenutzername().equals(spielerName)) {
                    spieler = s;
                    break;
                }
            }

            if (spieler != null) {
                String typ = getKartenTyp(kartenName);
                Karte karte = new DummyKarte(kartenName, typ);
                runde.karteAusspielen(spieler, karte);
                System.out.println("  " + spielerName + " spielt: " + kartenName);
            }
        }

        punkteBerechnung.werteRundeAus(runde);

        System.out.println("--- Punktestaende nach Runde " + runde.getRundenNummer() + " ---");
        for (Spieler s : session.getSpieler().values()) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }

        session.setSpielStatus("WAITING");
        session.resetTimer();
        synchronisiereStatus(raumName);

        System.out.println("Runde " + runde.getRundenNummer() + " ausgewertet!");
        return true;
    }

    public String beendeSpiel(String raumName) {
        System.out.println("=== beendeSpiel ===");
        System.out.println("RaumName: " + raumName);

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden!");
            return null;
        }

        List<Spieler> spieler = session.getSpielerInReihenfolge();

        System.out.println("\n--- ENDPUNKTE ---");
        for (Spieler s : spieler) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }

        String gewinner = findeGewinner(spieler);
        System.out.println("\n*** GEWINNER: " + gewinner + " ***");

        for (Spieler s : spieler) {
            if (s.getBenutzername().equals(gewinner)) {
                s.erhoeheGewonneneSpiele();
            }
            s.erhoeheGespielteSpiele();
        }

        session.setSpielStatus("GAME_END");
        synchronisiereStatus(raumName);
        beendeSession(raumName);

        return gewinner;
    }

    private String findeGewinner(List<Spieler> spieler) {
        if (spieler == null || spieler.isEmpty()) {
            return "Unbekannt";
        }

        Spieler gewinner = spieler.get(0);
        for (Spieler s : spieler) {
            if (s.getPunkte() > gewinner.getPunkte()) {
                gewinner = s;
            }
        }

        return gewinner.getBenutzername();
    }

    public Map<String, Integer> getPunktestaende(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return Map.of();
        }

        Map<String, Integer> result = new HashMap<>();
        for (Spieler s : session.getSpieler().values()) {
            result.put(s.getBenutzername(), s.getPunkte());
        }
        return result;
    }

    private String getKartenTyp(String kartenName) {
        String name = kartenName.toLowerCase();
        if (name.contains("maki")) return "maki";
        if (name.contains("tempura")) return "tempura";
        if (name.contains("sashimi")) return "sashimi";
        if (name.contains("nigiri")) return "nigiri";
        if (name.contains("wasabi")) return "wasabi";
        if (name.contains("pudding")) return "pudding";
        if (name.contains("staebchen") || name.contains("stäbchen")) return "staebchen";
        if (name.contains("teigtasche") || name.contains("dumpling")) return "teigtasche";
        return "karte";
    }

    // ============================================================
    // 12. DEBUG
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
        System.out.println("Timer: " + session.getTimerSekunden() + "s");
        System.out.println("Gewaehlte Karten: " + session.getAnzahlGewaehlt(session.getAktuellerZug()) + "/" + session.getSpielerAnzahl());
        Map<String, String> reveal = session.getGewaehlteKartenFuerEnthuellung();
        System.out.println("Karten fuer Enthuellung: " + (reveal != null ? reveal : "null"));
        System.out.println("====================");
    }
}