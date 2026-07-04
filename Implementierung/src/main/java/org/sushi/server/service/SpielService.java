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
 * Diese Klasse ist verantwortlich fuer:
 * - Erstellung und Verwaltung von Spielsessions
 * - Verwaltung des Spielstatus (WAITING, REVEAL, NEW_ROUND, GAME_END)
 * - Timer-Steuerung fuer jeden Raum
 * - Kartenauswahl der Spieler
 * - Bot-Entscheidungen
 * - Kartenweitergabe nach jedem Zug
 * - Punkteberechnung am Ende jeder Runde
 * - Spielende und Gewinnerermittlung
 *
 * Gemäß Pflichtenheft:
 * - /LF10/: Spielverwaltung nach den Spielregeln
 * - /LF50/: Intelligente Bots (Einfach/Komplex)
 * - /LF60/: Chat (Kommunikation zwischen Spielern)
 * - /LD100/: Kartenmenge pro Spieler abhängig von Spieleranzahl
 * - /LB60/: 2-5 Spieler pro Spiel
 * - /FA60/: Gleichzeitige Auswahl der Karten
 *
 * @author SEP Gruppe 06
 * @version 7.3 - Korrigierte Version mit Enthuellungs-Cleanup und Chat-Konformität
 */
public class SpielService {

    // ============================================================
    // FELDER
    // ============================================================

    /** Map mit allen aktiven Spielen (raumId -> Spiel) */
    private final Map<String, Spiel> aktiveSpiele;

    /** Map mit allen aktiven Spielsessions (raumId -> SpielSession) */
    private final Map<String, SpielSession> aktiveSessions;

    /** Logik fuer Bot-Entscheidungen - /LF50/ */
    private final BotEntscheidungsLogik botLogik;

    /** Logik fuer die Kartenweitergabe */
    private final Kartenweitergabe kartenweitergabe;

    /** Logik fuer die Punkteberechnung */
    private final PunkteBerechnung punkteBerechnung;

    /** Executor fuer Timer-Tasks (ein Thread pro Raum) */
    private final ScheduledExecutorService timerExecutor;

    /** Map mit allen aktiven Timer-Tasks (raumName -> TimerTaskEntry) */
    private final Map<String, TimerTaskEntry> timerTasks;

    /** Maximale Timer-Dauer in Sekunden - /NF60/ */
    private static final int MAX_TIMER_SEKUNDEN = 30;

    /**
     * Hilfsklasse fuer Timer-Tasks.
     * Enthaelt den Executor und den Laufstatus.
     */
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

    /**
     * Erstellt eine neue Spielsession fuer einen Raum.
     * Gemäß Pflichtenheft /LF10/: Spielverwaltung in einem Spielraum.
     *
     * @param raum Der Spielraum, fuer den die Session erstellt wird
     * @return Die neu erstellte Spielsession
     */
    public SpielSession createSession(Spielraum raum) {
        SpielSession session = new SpielSession(raum.getRaumId(), raum.getName());
        aktiveSessions.put(raum.getRaumId(), session);
        System.out.println("Spielsession erstellt fuer Raum: " + raum.getName());
        return session;
    }

    /**
     * Gibt eine Spielsession anhand der Raum-ID zurueck.
     *
     * @param raumId Die ID des Raums
     * @return Die Spielsession oder null, falls nicht gefunden
     */
    public SpielSession getSession(String raumId) {
        return aktiveSessions.get(raumId);
    }

    /**
     * Gibt eine Spielsession anhand des Raumnamens zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Die Spielsession oder null, falls nicht gefunden
     */
    public SpielSession getSessionByName(String raumName) {
        for (SpielSession session : aktiveSessions.values()) {
            if (session.getRaumName().equals(raumName)) {
                return session;
            }
        }
        return null;
    }

    /**
     * Prueft, ob fuer einen Raum eine aktive Session existiert.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn eine Session existiert
     */
    public boolean isSessionActive(String raumName) {
        return getSessionByName(raumName) != null;
    }

    /**
     * Beendet eine Spielsession.
     * Stoppt den Timer und entfernt die Session aus der aktiven Liste.
     *
     * @param raumName Der Name des Raums
     */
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
     * Erzwingt das Beenden eines Spiels.
     * Wird verwendet, wenn der Raum geloescht wird, obwohl ein Spiel laeuft.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn das Spiel erfolgreich beendet wurde
     */
    public boolean forceStopGame(String raumName) {
        System.out.println("=== forceStopGame ===");
        System.out.println("RaumName: " + raumName);

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.out.println("Keine aktive Session fuer diesen Raum");
            return false;
        }

        session.setAktiv(false);
        session.setSpielStatus("GAME_END");
        stopTimerTask(raumName);
        aktiveSessions.remove(session.getRaumId());
        aktiveSpiele.remove(session.getRaumId());

        System.out.println("Spiel wurde erzwungen beendet fuer Raum: " + raumName);
        return true;
    }

    // ============================================================
    // 2. SPIEL-VERWALTUNG
    // ============================================================

    /**
     * Erstellt ein neues Spiel fuer einen Raum mit einer Liste von Spielern.
     * Gemäß Pflichtenheft /LB60/: 2-5 Spieler pro Spiel.
     *
     * @param raum Der Spielraum
     * @param spieler Die Liste der Spieler (2-5)
     * @return Das erstellte Spiel
     * @throws IllegalArgumentException wenn weniger als 2 oder mehr als 5 Spieler vorhanden sind
     */
    public Spiel erstelleSpiel(Spielraum raum, List<Spieler> spieler) {
        // ✅ Gemäß Pflichtenheft /LB60/: 2-5 Spieler
        if (spieler.size() < 2 || spieler.size() > 5) {
            throw new IllegalArgumentException(
                    "Spiel benötigt 2 bis 5 Spieler (gemäß Pflichtenheft /LB60/)"
            );
        }

        Spiel spiel = new Spiel(spieler);
        aktiveSpiele.put(raum.getRaumId(), spiel);

        SpielSession session = getSession(raum.getRaumId());
        if (session != null) {
            spiel.setSession(session);
            session.resetTimer();
        }

        System.out.println("Neues Spiel erstellt fuer Raum: " + raum.getName());
        System.out.println("Spieler: " + spieler.size() + " (gemäß /LB60/)");

        return spiel;
    }

    /**
     * Startet ein Spiel in einem Raum.
     * Verteilt die Karten und startet den Timer.
     * Gemäß Pflichtenheft /LD100/: Kartenmenge abhängig von Spieleranzahl.
     *
     * @param raumId Die ID des Raums
     * @return true, wenn das Spiel erfolgreich gestartet wurde
     */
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
            // Stelle sicher, dass die Map für den ersten Zug existiert
            session.resetChoicesForCurrentTurn();
            synchronisiereStatus(raumId);
        }

        System.out.println("Spiel gestartet fuer Raum: " + raumId);
        return true;
    }

    /**
     * Gibt das Spiel fuer einen Raum zurueck.
     *
     * @param raumId Die ID des Raums
     * @return Das Spiel oder null, falls nicht gefunden
     */
    public Spiel getSpiel(String raumId) {
        return aktiveSpiele.get(raumId);
    }

    /**
     * Beendet eine Spielsitzung.
     * Entfernt das Spiel und die Session.
     *
     * @param raumId Die ID des Raums
     */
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

    /**
     * Prueft, ob ein Spiel in einem Raum aktiv ist.
     *
     * @param raumId Die ID des Raums
     * @return true, wenn ein Spiel aktiv ist
     */
    public boolean istSpielAktiv(String raumId) {
        return aktiveSpiele.containsKey(raumId);
    }

    // ============================================================
    // 3. TIMER-VERWALTUNG
    // ============================================================

    /**
     * Startet den Timer-Task fuer einen Raum.
     * Der Timer laeuft nur im WAITING-Status und loest bei Ablauf
     * automatische Kartenwahl aus.
     * Gemäß Pflichtenheft /NF60/: Maximale Antwortzeit 10 Sekunden.
     *
     * @param raumName Der Name des Raums
     */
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

                String status = session.getSpielStatus();

                // Nur im WAITING-Status den Timer laufen lassen
                if ("WAITING".equals(status) || "NEW_ROUND".equals(status)) {
                    session.decrementTimer();
                    int timerSekunden = session.getTimerSekunden();

                    System.out.println("Timer " + raumName + ": " + timerSekunden + "s");

                    if (timerSekunden <= 0) {
                        System.out.println("Timer abgelaufen in Raum: " + raumName);
                        handleTimerExpired(raumName);
                    }
                } else if ("REVEAL".equals(status)) {
                    // In REVEAL den Timer auf 0 setzen
                    session.setTimerSekunden(0);
                }

            } catch (Exception e) {
                System.err.println("Timer-Task Fehler fuer " + raumName + ": " + e.getMessage());
            }
        }, 0, 1, TimeUnit.SECONDS);

        System.out.println("Timer-Task gestartet fuer Raum: " + raumName);
    }

    /**
     * Stoppt den Timer-Task fuer einen Raum.
     *
     * @param raumName Der Name des Raums
     */
    private void stopTimerTask(String raumName) {
        TimerTaskEntry entry = timerTasks.remove(raumName);
        if (entry != null) {
            entry.stop();
            System.out.println("Timer-Task gestoppt fuer Raum: " + raumName);
        }
    }

    /**
     * Behandelt den Ablauf des Timers.
     * Fuehrt automatische Kartenwahl fuer alle Spieler durch, die noch nicht gewaehlt haben.
     * Bots werden automatisch mit der Bot-Logik bedient.
     * Gemäß Pflichtenheft /LF50/: Intelligente Bots.
     *
     * @param raumName Der Name des Raums
     */
    private void handleTimerExpired(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden fuer Timer-Expired!");
            return;
        }

        int zug = session.getAktuellerZug();

        // Pruefen ob alle Spieler bereits gewaehlt haben
        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("Alle Spieler haben bereits gewaehlt.");
            if (session.getSpielStatus().equals("WAITING")) {
                session.setSpielStatus("REVEAL");
                Map<String, String> karten = session.getAktuelleKartenMitNamen();
                session.setGewaehlteKartenFuerEnthuellung(karten);
                System.out.println("REVEAL: Karten gespeichert: " + karten);
                continueSpiel(raumName);
            }
            return;
        }

        List<String> spielerOhneWahl = session.getSpielerOhneWahl(zug);
        System.out.println("Timer abgelaufen! Spieler ohne Wahl: " + spielerOhneWahl);

        for (String spielerId : spielerOhneWahl) {
            Spieler spieler = session.getSpieler().get(spielerId);
            if (spieler == null) {
                continue;
            }

            if (spieler.getHand().isEmpty()) {
                System.out.println("Spieler " + spieler.getBenutzername() + " hat keine Karten mehr!");
                continue;
            }

            Karte gewaehlteKarte = null;

            // Pruefen ob es sich um einen Bot handelt - /LF50/
            if (istBot(spieler)) {
                // Bot entscheidet strategisch - /LF50/
                gewaehlteKarte = botLogik.entscheide(
                        spieler,
                        session.getSpielerInReihenfolge(),
                        session.getAktuelleRunde(),
                        zug,
                        istKomplexerBot(spieler)
                );
                System.out.println("Bot " + spieler.getBenutzername() + " waehlt strategisch: " +
                        (gewaehlteKarte != null ? gewaehlteKarte.getName() : "null"));
            } else {
                // Menschlicher Spieler -> automatische Wahl (erste Karte)
                if (!spieler.getHand().isEmpty()) {
                    gewaehlteKarte = spieler.getHand().getKarten().get(0);
                    System.out.println("Auto-Wahl fuer " + spieler.getBenutzername() + ": " +
                            (gewaehlteKarte != null ? gewaehlteKarte.getName() : "null"));
                }
            }

            if (gewaehlteKarte != null) {
                spieler.getHand().karteEntfernen(gewaehlteKarte);
                session.karteWaehlen(spielerId, gewaehlteKarte.getName(), zug);
                System.out.println(" " + spieler.getBenutzername() + " spielt: " + gewaehlteKarte.getName() +
                        " (" + session.getAnzahlGewaehlt(zug) + "/" + session.getSpielerAnzahl() + " Spieler)");
            }
        }

        // Pruefen ob alle Spieler gewaehlt haben
        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("ALLE Spieler haben gewaehlt! (Zug " + zug + ")");
            session.setSpielStatus("REVEAL");
            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);
            System.out.println("REVEAL Karten: " + karten);

            // Spiel fortsetzen
            continueSpiel(raumName);
        } else {
            System.out.println("Warte auf weitere Spieler... (" +
                    session.getAnzahlGewaehlt(zug) + "/" + session.getSpielerAnzahl() + ")");
            session.resetTimer();
        }
    }

    /**
     * Setzt den Timer fuer einen Raum zurueck.
     *
     * @param raumName Der Name des Raums
     */
    public void resetTimer(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session != null) {
            session.resetTimer();
            System.out.println("Timer zurueckgesetzt fuer Raum: " + raumName);
        }
    }

    /**
     * Gibt die aktuellen Timer-Sekunden fuer einen Raum zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Die Anzahl der Sekunden
     */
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

    /**
     * Verarbeitet die Kartenwahl eines Spielers.
     * Nach der Wahl werden automatisch Bot-Zuege ausgefuehrt.
     * Wenn alle Spieler gewaehlt haben, wird der Status auf REVEAL gesetzt.
     * Gemäß Pflichtenheft /FA60/: Gleichzeitige Auswahl der Karten.
     *
     * @param raumName Der Name des Raums
     * @param spielerName Der Name des Spielers
     * @param kartenName Der Name der gewaehlten Karte
     * @param runde Die aktuelle Runde
     * @param zug Der aktuelle Zug
     * @return true, wenn die Wahl erfolgreich war
     */
    public boolean waehleKarte(String raumName, String spielerName,
                               String kartenName, int runde, int zug) {
        System.out.println("=== waehleKarte START ===");
        System.out.println("Raum: " + raumName);
        System.out.println("Spieler: " + spielerName);
        System.out.println("Karte: " + kartenName);
        System.out.println("Runde: " + runde + ", Zug: " + zug);

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden fuer Raum: " + raumName);
            return false;
        }

        // Pruefen ob Runde und Zug uebereinstimmen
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

        // Stelle sicher, dass die Map für den aktuellen Zug existiert
        session.resetChoicesForCurrentTurnIfEmpty();

        String spielerId = getSpielerIdByName(session, spielerName);
        if (spielerId == null) {
            System.err.println("Spieler nicht gefunden: " + spielerName);
            return false;
        }

        if (session.spielerHatGewaehlt(spielerId, zug)) {
            System.err.println("Spieler " + spielerName + " hat bereits gewaehlt!");
            return false;
        }

        // Karte aus der Hand entfernen
        Spieler spieler = session.getSpieler().get(spielerId);
        Karte gewaehlteKarte = null;
        for (Karte k : spieler.getHand().getKarten()) {
            if (k.getName().equals(kartenName)) {
                gewaehlteKarte = k;
                break;
            }
        }

        if (gewaehlteKarte == null) {
            System.err.println("Karte nicht in der Hand: " + kartenName);
            return false;
        }

        spieler.getHand().karteEntfernen(gewaehlteKarte);

        // Karte in der Session speichern
        boolean gespeichert = session.karteWaehlen(spielerId, kartenName, zug);
        System.out.println("Karte gespeichert? " + gespeichert);

        int anzahlGewaehlt = session.getAnzahlGewaehlt(zug);
        int spielerAnzahl = session.getSpielerAnzahl();

        System.out.println("Spieler " + spielerName + " waehlt: " + kartenName +
                " (" + anzahlGewaehlt + "/" + spielerAnzahl + " Spieler)");

        // Bot-Zuege ausfuehren, falls vorhanden - /LF50/
        System.out.println("Fuehre Bot-Zuege aus...");
        int botZuege = fuehreBotZuegeAus(raumName);
        System.out.println("Bot-Zuege ausgefuehrt: " + botZuege);

        // Pruefen ob ALLE Spieler gewaehlt haben (inkl. Bots)
        boolean alleGewaehlt = session.alleSpielerHabenGewaehlt(zug);
        System.out.println("Alle Spieler haben gewaehlt? " + alleGewaehlt);

        if (alleGewaehlt) {
            System.out.println("ALLE Spieler haben gewaehlt! (Zug " + zug + ")");

            // Alle Karten fuer REVEAL sammeln
            Map<String, String> alleKarten = session.getAktuelleKartenMitNamen();
            System.out.println("Karten fuer Enthuellung: " + alleKarten);

            // Karten in der Session speichern
            session.setGewaehlteKartenFuerEnthuellung(alleKarten);

            // Status auf REVEAL setzen
            session.setSpielStatus("REVEAL");
            session.setTimerSekunden(0);

            System.out.println("Status auf REVEAL gesetzt fuer Raum: " + raumName);

            // Spiel fortsetzen
            System.out.println("Rufe continueSpiel auf...");
            boolean continueErgebnis = continueSpiel(raumName);
            System.out.println("continueSpiel Ergebnis: " + continueErgebnis);

            return true;
        }

        // Timer zuruecksetzen, wenn noch nicht alle gewaehlt haben
        session.resetTimer();
        System.out.println("=== waehleKarte ENDE (nicht alle gewaehlt) ===");
        return true;
    }

    /**
     * Prueft, ob alle Spieler in der aktuellen Runde gewaehlt haben.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn alle gewaehlt haben
     */
    public boolean alleSpielerHabenGewaehlt(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return false;
        }
        return session.alleSpielerHabenGewaehlt(session.getAktuellerZug());
    }

    /**
     * Gibt die gewaehlten Karten aller Spieler zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Map mit Spielername -> Kartenname
     */
    public Map<String, String> getGewaehlteKarten(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return Map.of();
        }
        return session.getAktuelleKartenMitNamen();
    }

    /**
     * Gibt die Liste der Spieler zurueck, die noch nicht gewaehlt haben.
     *
     * @param raumName Der Name des Raums
     * @return Liste der Spielernamen
     */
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

    /**
     * Gibt die Karten fuer die REVEAL-Phase zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Map mit Spielername -> Kartenname
     */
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

    /**
     * Sucht die Spieler-ID anhand des Benutzernamens in einer Session.
     *
     * @param session Die Spielsession
     * @param spielerName Der Benutzername
     * @return Die Spieler-ID oder null, falls nicht gefunden
     */
    private String getSpielerIdByName(SpielSession session, String spielerName) {
        for (var entry : session.getSpieler().entrySet()) {
            if (entry.getValue().getBenutzername().equals(spielerName)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Gibt alle aktiven Sessions zurueck.
     *
     * @return Liste der aktiven Sessions
     */
    public List<SpielSession> getAktiveSessions() {
        return new ArrayList<>(aktiveSessions.values());
    }

    /**
     * Gibt alle aktiven Spiele zurueck.
     *
     * @return Liste der aktiven Spiele
     */
    public List<Spiel> getAktiveSpiele() {
        return new ArrayList<>(aktiveSpiele.values());
    }

    // ============================================================
    // 6. BOT-INTEGRATION (gemäß /LF50/)
    // ============================================================

    /**
     * Prueft, ob ein Spieler ein Bot ist.
     * Gemäß Pflichtenheft /LF50/: Bots haben Namen die mit "Bot_" beginnen.
     *
     * @param spieler Der zu pruefende Spieler
     * @return true, wenn es sich um einen Bot handelt
     */
    private boolean istBot(Spieler spieler) {
        return spieler != null && spieler.getBenutzername() != null &&
                spieler.getBenutzername().startsWith("Bot_");
    }

    /**
     * Prueft, ob ein Bot komplex ist (strategische Entscheidungen).
     * Gemäß Pflichtenheft /LD120/: Bot-Typ "Komplex".
     *
     * @param spieler Der Bot-Spieler
     * @return true, wenn es sich um einen komplexen Bot handelt
     */
    private boolean istKomplexerBot(Spieler spieler) {
        if (!istBot(spieler)) {
            return false;
        }
        return spieler.getNachName() != null && spieler.getNachName().equals("Komplex");
    }

    /**
     * Fuehrt die Zuege fuer alle Bots in einer Session aus.
     * Gemäß Pflichtenheft /LF50/: Intelligente Bots mit vordefinierten Entscheidungsregeln.
     *
     * @param raumName Der Name des Raums
     * @return Die Anzahl der ausgeführten Bot-Zuege
     */
    public int fuehreBotZuegeAus(String raumName) {
        System.out.println("=== fuehreBotZuegeAus ===");
        System.out.println("Raum: " + raumName);

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.out.println("Session null");
            return 0;
        }

        int botZuege = 0;
        int aktuellerZug = session.getAktuellerZug();

        // Pruefen ob der Status WAITING ist
        if (!"WAITING".equals(session.getSpielStatus())) {
            System.out.println("Status ist nicht WAITING: " + session.getSpielStatus());
            return 0;
        }

        // Pruefen ob alle Spieler bereits gewaehlt haben
        if (session.alleSpielerHabenGewaehlt(aktuellerZug)) {
            System.out.println("Alle Spieler haben bereits gewaehlt");
            return 0;
        }

        List<String> spielerOhneWahl = session.getSpielerOhneWahl(aktuellerZug);
        System.out.println("Spieler ohne Wahl: " + spielerOhneWahl);

        for (String spielerId : spielerOhneWahl) {
            Spieler spieler = session.getSpieler().get(spielerId);
            if (spieler == null) {
                continue;
            }

            System.out.println("Pruefe Spieler: " + spieler.getBenutzername() + " (Bot? " + istBot(spieler) + ")");

            // Nur Bots ausfuehren
            if (!istBot(spieler)) {
                System.out.println("Kein Bot, ueberspringe");
                continue;
            }

            if (spieler.getHand().isEmpty()) {
                System.out.println("Bot " + spieler.getBenutzername() + " hat keine Karten mehr!");
                continue;
            }

            // Bot entscheidet - /LF50/
            boolean istKomplex = "Komplex".equals(spieler.getNachName());
            System.out.println("Bot " + spieler.getBenutzername() + " (komplex? " + istKomplex + ") trifft Entscheidung");
            System.out.println("Handkarten: " + spieler.getHand().getKarten().size());

            Karte gewaehlteKarte = botLogik.entscheide(
                    spieler,
                    session.getSpielerInReihenfolge(),
                    session.getAktuelleRunde(),
                    aktuellerZug,
                    istKomplex
            );

            if (gewaehlteKarte != null) {
                System.out.println("Bot " + spieler.getBenutzername() + " waehlt: " + gewaehlteKarte.getName());
                // Karte aus der Hand entfernen
                spieler.getHand().karteEntfernen(gewaehlteKarte);

                // Karte in der Session speichern
                session.karteWaehlen(spielerId, gewaehlteKarte.getName(), aktuellerZug);
                botZuege++;
                System.out.println("Bot " + spieler.getBenutzername() + " spielt: " + gewaehlteKarte.getName());
            } else {
                System.out.println("Bot " + spieler.getBenutzername() + " konnte keine Karte waehlen");
            }
        }

        // Pruefen ob alle Spieler jetzt gewaehlt haben
        if (session.alleSpielerHabenGewaehlt(aktuellerZug)) {
            System.out.println("ALLE Spieler haben gewaehlt (nach Bot-Zuegen)!");
            session.setSpielStatus("REVEAL");
            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);
            session.setTimerSekunden(0);
            continueSpiel(raumName);
        }

        System.out.println("Bot-Zuege insgesamt: " + botZuege);
        return botZuege;
    }

    /**
     * Gibt alle Bots in einer Session zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Liste der Bot-Spieler
     */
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

    // ============================================================
    // 7. KARTENWEITERGABE
    // ============================================================

    /**
     * Gibt die Karten aller Spieler an den linken Nachbarn weiter.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn die Weitergabe erfolgreich war
     */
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

        // Pruefen ob noch Karten vorhanden sind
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

    /**
     * Prueft, ob Karten weitergegeben werden koennen.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn Karten weitergegeben werden koennen
     */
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
    // 8. CONTINUE SPIEL (KORRIGIERT)
    // ============================================================

    /**
     * Setzt das Spiel nach der REVEAL-Phase fort.
     * Wertet die Runde aus, gibt Karten weiter und startet den naechsten Zug.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn das Spiel erfolgreich fortgesetzt wurde
     */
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

        // ============================================================
        // 1. Wenn bereits in REVEAL, die Karten anzeigen und weitergeben
        // ============================================================
        if ("REVEAL".equals(session.getSpielStatus())) {
            System.out.println("REVEAL Phase - Karten werden aufgedeckt und weitergegeben");

            // Sicherstellen, dass die Karten fuer REVEAL gespeichert sind
            Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();

            // Fallback: Wenn keine Karten in kartenFuerEnthuellung, von der Session holen
            if (karten == null || karten.isEmpty()) {
                System.out.println("Keine Karten in kartenFuerEnthuellung - hole von getAktuelleKartenMitNamen");
                karten = session.getAktuelleKartenMitNamen();
                if (karten != null && !karten.isEmpty()) {
                    session.setGewaehlteKartenFuerEnthuellung(karten);
                }
            }

            // Pruefen ob ueberhaupt Karten vorhanden sind
            if (karten == null || karten.isEmpty()) {
                System.err.println("Keine Karten fuer REVEAL gefunden!");
                session.setSpielStatus("WAITING");
                session.resetTimer();
                return false;
            }

            System.out.println("Karten fuer REVEAL: " + karten);

            // Karten weitergeben
            boolean weitergegeben = gebeKartenWeiter(raumName);

            if (weitergegeben) {
                // Auswahl fuer diesen Zug zuruecksetzen
                session.clearChoicesForTurn(zug);

                // ✅ KORREKTUR: Enthuellung zuruecksetzen
                session.clearEnthuellung();
                System.out.println("Enthuellung nach Kartenweitergabe geloescht");

                // Pruefen ob noch Karten vorhanden sind
                boolean hasCards = false;
                for (Spieler spieler : session.getSpielerInReihenfolge()) {
                    if (!spieler.getHand().isEmpty()) {
                        hasCards = true;
                        break;
                    }
                }

                if (!hasCards) {
                    // Runde beenden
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
                        session.resetTimer();
                    }
                } else {
                    // ============================================================
                    // Naechster Zug
                    // ============================================================
                    session.naechsterZug();

                    // ============================================================
                    // ✅ KORREKTUR: Stelle sicher, dass die Map fuer den neuen Zug existiert
                    // ============================================================
                    session.resetChoicesForCurrentTurn();

                    // ============================================================
                    // WICHTIG: Forcer la mise à jour du zug dans le Spiel
                    // ============================================================
                    Spiel spiel = getSpiel(session.getRaumId());
                    if (spiel != null) {
                        spiel.setAktuellerZug(session.getAktuellerZug());
                        System.out.println("Spiel.aktuellerZug auf " + session.getAktuellerZug() + " gesetzt");
                    }

                    // ============================================================
                    // WICHTIG: Status auf WAITING setzen UND Timer zuruecksetzen
                    // ============================================================
                    session.setSpielStatus("WAITING");
                    session.resetTimer();  // Timer auf 30s zuruecksetzen
                    System.out.println("Naechster Zug: " + session.getAktuellerZug() + " - Timer: " + session.getTimerSekunden() + "s");
                }

                synchronisiereStatusOhneUeberschreiben(raumName);
                debugSessionState(raumName);
                return true;
            }

            return false;
        }

        // ============================================================
        // 2. Pruefen ob alle Spieler gewaehlt haben (fuer WAITING -> REVEAL)
        // ============================================================
        if ("WAITING".equals(session.getSpielStatus())) {
            // Pruefen ob alle Spieler gewaehlt haben
            if (!session.alleSpielerHabenGewaehlt(zug)) {
                System.out.println("Nicht alle Spieler haben gewaehlt - fuehre Bot-Zuege aus");
                fuehreBotZuegeAus(raumName);

                // Nach Bot-Zuegen erneut pruefen
                if (!session.alleSpielerHabenGewaehlt(zug)) {
                    System.err.println("Nicht alle Spieler haben gewaehlt!");
                    List<String> ohneWahl = session.getSpielerOhneWahl(zug);
                    System.err.println("Spieler ohne Wahl: " + ohneWahl);
                    return false;
                }
            }

            // Wenn alle gewaehlt haben, auf REVEAL wechseln
            System.out.println("Alle haben gewaehlt - wechsle zu REVEAL");

            // ✅ KORREKTUR: Karten aus gewaehlteKarten holen
            Map<String, String> karten = session.getAktuelleKartenMitNamen();

            // ✅ KORREKTUR: Pruefen ob Karten vorhanden sind
            if (karten == null || karten.isEmpty()) {
                System.err.println("Keine Karten in gewaehlteKarten fuer Zug " + zug);
                // Versuche die Karten von einem anderen Zug zu holen
                for (int i = zug; i >= 1; i--) {
                    Map<String, String> testKarten = session.getKartenFuerZug(i);
                    if (testKarten != null && !testKarten.isEmpty()) {
                        karten = testKarten;
                        System.out.println("Verwende Karten von Zug " + i + ": " + karten);
                        break;
                    }
                }
            }

            if (karten == null || karten.isEmpty()) {
                System.err.println("Keine Karten zum Aufdecken gefunden!");
                session.setSpielStatus("WAITING");
                session.resetTimer();
                return false;
            }

            session.setSpielStatus("REVEAL");
            session.setGewaehlteKartenFuerEnthuellung(karten);
            session.setTimerSekunden(0);

            System.out.println("REVEAL Karten: " + karten);

            // Rekursiv aufrufen um REVEAL zu verarbeiten
            return continueSpiel(raumName);
        }

        // Wenn Status nicht REVEAL oder WAITING ist, nichts tun
        System.out.println("Status ist nicht REVEAL oder WAITING: " + session.getSpielStatus());
        return false;
    }

    // ============================================================
    // 9. SYNCHRONISATION (KORRIGIERT)
    // ============================================================

    /**
     * Synchronisiert den Status der Session mit dem Spiel.
     *
     * @param raumName Der Name des Raums
     */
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
        // Stelle sicher, dass die Map für den aktuellen Zug existiert
        session.resetChoicesForCurrentTurnIfEmpty();
        debugSessionState(raumName);
    }

    /**
     * Synchronisiert den Status, ohne den aktuellen Status zu ueberschreiben.
     *
     * KORREKTUR: Der aktuelle Zug wird JETZT synchronisiert, wenn der Status
     * WAITING oder NEW_ROUND ist. Dies behebt das Problem, dass Client und
     * Server unterschiedliche Zug-Nummern hatten.
     *
     * @param raumName Der Name des Raums
     */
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

            // ============================================================
            // ✅ KORREKTUR: Der Zug wird jetzt synchronisiert!
            // Dies stellt sicher, dass Client und Server die gleiche Zug-Nummer haben.
            // ============================================================
            int spielZug = spiel.getAktuellerZug();
            int sessionZug = session.getAktuellerZug();

            if (spielZug != sessionZug) {
                System.out.println("🔄 Zug-Synchronisation: Session " + sessionZug + " → Spiel " + spielZug);
                session.setAktuellerZug(spielZug);
                // Stelle sicher, dass die Map für den neuen Zug existiert
                session.resetChoicesForCurrentTurnIfEmpty();
            } else {
                System.out.println("✅ Zug bereits synchronisiert: " + sessionZug);
            }

            session.setMaxZuegeProRunde(spiel.getKartenProSpieler());
            session.resetTimer();
        } else {
            spiel.updateSessionStatus(session);
        }

        spiel.syncRevealCardsToSession(session);
        debugSessionState(raumName);
    }

    // ============================================================
    // 10. SPIELSTATUS
    // ============================================================

    /**
     * Gibt den aktuellen Spielstatus fuer einen Spieler zurueck.
     * Enthaelt alle Informationen fuer die Client-Anzeige.
     *
     * @param raumName Der Name des Raums
     * @param spielerName Der Name des Spielers
     * @return SpielStatusDTO mit allen Statusinformationen
     */
    public SpielStatusDTO getSpielStatus(String raumName, String spielerName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return new SpielStatusDTO("NO_GAME", 0, 0, 0, Map.of(), null, null, 0);
        }

        // Punkte des Spielers ermitteln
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

        // Timer-Sekunden abrufen
        int timerSekunden = session.getTimerSekunden();
        if (timerSekunden < 0) {
            timerSekunden = 0;
        }

        // Karten fuer REVEAL abrufen
        Map<String, String> alleKarten = new HashMap<>();

        if ("REVEAL".equals(status)) {
            alleKarten = session.getGewaehlteKartenFuerEnthuellung();

            // Fallback: Wenn keine Karten gespeichert sind, von der Session holen
            if (alleKarten == null || alleKarten.isEmpty()) {
                alleKarten = session.getAktuelleKartenMitNamen();
                if (alleKarten != null && !alleKarten.isEmpty()) {
                    session.setGewaehlteKartenFuerEnthuellung(alleKarten);
                }
            }

            // Timer auf 0 setzen fuer REVEAL
            timerSekunden = 0;
            System.out.println("REVEAL: Sende Karten: " + alleKarten);
        }

        // Handkarten des Spielers
        List<String> handKarten = new ArrayList<>();
        if (spieler != null) {
            for (Karte k : spieler.getHand().getKarten()) {
                handKarten.add(k.getName());
            }
        }

        // Gewinner bei GAME_END
        String gewinner = null;
        if ("GAME_END".equals(status)) {
            gewinner = findeGewinner(session.getSpielerInReihenfolge());
        }

        // alleKarten darf nie null sein
        if (alleKarten == null) {
            alleKarten = Map.of();
        }

        return new SpielStatusDTO(
                status,
                runde,
                zug,
                punkte,
                alleKarten,
                gewinner,
                handKarten,
                timerSekunden
        );
    }

    // ============================================================
    // 11. PUNKTE UND SPIELENDE
    // ============================================================

    /**
     * Wertet die aktuelle Runde aus und berechnet die Punkte.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn die Auswertung erfolgreich war
     */
    public boolean werteRundeAus(String raumName) {
        System.out.println("=== werteRundeAus ===");
        System.out.println("RaumName: " + raumName);

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden!");
            return false;
        }

        Runde runde = new Runde(session.getAktuelleRunde(), session.getSpielerInReihenfolge());

        // Karten fuer die Runde abrufen
        Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();
        if (karten == null || karten.isEmpty()) {
            System.err.println("Keine Karten fuer Enthuellung gefunden!");
            return false;
        }

        System.out.println("Karten fuer Runde " + runde.getRundenNummer() + ": " + karten);

        // Karten den Spielern zuordnen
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

        // Punkte berechnen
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

    /**
     * Beendet das Spiel und ermittelt den Gewinner.
     *
     * @param raumName Der Name des Raums
     * @return Der Name des Gewinners
     */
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

        // Gewinner ermitteln
        String gewinner = findeGewinner(spieler);
        System.out.println("\n*** GEWINNER: " + gewinner + " ***");

        // Statistiken aktualisieren - /LD40/ und /LD50/
        for (Spieler s : spieler) {
            if (s.getBenutzername().equals(gewinner)) {
                s.erhoeheGewonneneSpiele();  // /LD40/
            }
            s.erhoeheGespielteSpiele();  // /LD50/
        }

        session.setSpielStatus("GAME_END");
        synchronisiereStatus(raumName);
        beendeSession(raumName);

        return gewinner;
    }

    /**
     * Ermittelt den Gewinner basierend auf den Punkten.
     *
     * @param spieler Liste der Spieler
     * @return Der Name des Gewinners
     */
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

    /**
     * Gibt die Punktestaende aller Spieler zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Map mit Spielername -> Punkte
     */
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

    /**
     * Bestimmt den Kartentyp anhand des Namens.
     *
     * @param kartenName Der Name der Karte
     * @return Der Kartentyp als String
     */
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

    /**
     * Gibt den aktuellen Zustand einer Session fuer Debugging-Zwecke aus.
     *
     * @param raumName Der Name des Raums
     */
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
        System.out.println("Hat Map fuer Zug? " + session.hasChoicesForCurrentTurn());
        Map<String, String> reveal = session.getGewaehlteKartenFuerEnthuellung();
        System.out.println("Karten fuer Enthuellung: " + (reveal != null ? reveal : "null"));
        System.out.println("====================");
    }
}