package org.sushi.server.service;

import org.sushi.shared.model.*;
import org.sushi.shared.dto.SpielStatusDTO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Zentrale Service-Klasse fuer die Verwaltung von Spielen.
 * <p>
 * Diese Klasse ist verantwortlich fuer die gesamte Spiel-Logik,
 * einschliesslich:
 * <ul>
 *   <li>Erstellung und Verwaltung von Spiel-Sessions</li>
 *   <li>Kartenverteilung und -weitergabe</li>
 *   <li>Kartenwahl der Spieler</li>
 *   <li>Timer-Verwaltung fuer Zuege</li>
 *   <li>Punkteberechnung und Spielende</li>
 *   <li>Bot-Integration</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 22.0 - Correction de la fin de partie
 * @see SpielSession
 * @see Spiel
 * @see KartenDeck
 */
public class SpielService {

    // ============================================================
    // KONSTANTEN
    // ============================================================

    private static final int MAX_TIMER_SEKUNDEN = 30;
    private static final int MAX_RUNDEN = 3;

    // ============================================================
    // FELDER
    // ============================================================

    private final Map<String, SpielSession> aktiveSessions;
    private final Map<String, Spiel> aktiveSpiele;
    private final ScheduledExecutorService timerExecutor;
    private final Map<String, ScheduledExecutorService> timerTasks;
    private final Map<String, Boolean> continueInProgress;
    private final Map<String, Boolean> spielBeendet;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    /**
     * Konstruktor fuer den SpielService.
     * <p>
     * Initialisiert die Maps und den Timer-Executor.
     * </p>
     */
    public SpielService() {
        this.aktiveSessions = new ConcurrentHashMap<>();
        this.aktiveSpiele = new ConcurrentHashMap<>();
        this.timerExecutor = Executors.newScheduledThreadPool(10);
        this.timerTasks = new ConcurrentHashMap<>();
        this.continueInProgress = new ConcurrentHashMap<>();
        this.spielBeendet = new ConcurrentHashMap<>();

        System.out.println("[SpielService] SpielService initialisiert");
    }

    // ============================================================
    // SESSION-VERWALTUNG
    // ============================================================

    /**
     * Erstellt eine neue Spiel-Session fuer einen Raum.
     *
     * @param raum Der Spielraum
     * @return Die erstellte SpielSession
     * @throws IllegalArgumentException wenn der Raum null ist
     */
    public SpielSession createSession(Spielraum raum) {
        if (raum == null) {
            throw new IllegalArgumentException("Raum darf nicht null sein!");
        }

        SpielSession session = new SpielSession(raum.getRaumId(), raum.getName());
        aktiveSessions.put(raum.getName(), session);
        System.out.println("Session erstellt fuer Raum: " + raum.getName());
        return session;
    }

    /**
     * Gibt eine Spiel-Session anhand des Raumnamens zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Die SpielSession oder null
     */
    public SpielSession getSessionByName(String raumName) {
        return aktiveSessions.get(raumName);
    }

    /**
     * Prueft, ob eine Session fuer einen Raum aktiv ist.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn eine aktive Session existiert
     */
    public boolean isSessionActive(String raumName) {
        return aktiveSessions.containsKey(raumName) && !spielBeendet.getOrDefault(raumName, false);
    }

    /**
     * Beendet eine Spiel-Session.
     *
     * @param raumName Der Name des Raums
     */
    public void beendeSession(String raumName) {
        stopTimer(raumName);
        SpielSession session = aktiveSessions.remove(raumName);
        if (session != null) {
            session.setAktiv(false);
            session.setSpielStatus("GAME_END");
            aktiveSpiele.remove(raumName);
            spielBeendet.put(raumName, true);
            System.out.println("Session beendet fuer Raum: " + raumName);
        }
    }

    /**
     * Gibt alle aktiven Spiel-Sessions zurueck.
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

    /**
     * Beendet ein Spiel erzwungen.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn das Spiel erfolgreich beendet wurde
     */
    public boolean forceStopGame(String raumName) {
        SpielSession session = aktiveSessions.get(raumName);
        if (session == null) {
            return false;
        }

        session.setAktiv(false);
        session.setSpielStatus("GAME_END");
        stopTimer(raumName);
        aktiveSessions.remove(raumName);
        aktiveSpiele.remove(raumName);
        spielBeendet.put(raumName, true);

        System.out.println("Spiel erzwungen beendet fuer Raum: " + raumName);
        return true;
    }

    // ============================================================
    // SPIEL-VERWALTUNG
    // ============================================================

    /**
     * Erstellt ein neues Spiel.
     *
     * @param raum Der Spielraum
     * @param spielerListe Die Liste der Spieler
     * @return Das erstellte Spiel
     * @throws IllegalArgumentException wenn der Raum null ist oder die Spieleranzahl ungueltig ist
     */
    public Spiel erstelleSpiel(Spielraum raum, List<Spieler> spielerListe) {
        if (raum == null) {
            throw new IllegalArgumentException("Raum darf nicht null sein!");
        }

        if (spielerListe == null || spielerListe.size() < 2 || spielerListe.size() > 5) {
            throw new IllegalArgumentException("Spiel benoetigt 2 bis 5 Spieler (gemass /LB60/)");
        }

        System.out.println("=== [SpielService] erstelleSpiel ===");
        System.out.println("Raum: " + raum.getName());
        System.out.println("Spieler: " + spielerListe.size());

        Spiel spiel = new Spiel(spielerListe);
        aktiveSpiele.put(raum.getName(), spiel);
        spielBeendet.put(raum.getName(), false);

        SpielSession session = getSessionByName(raum.getName());
        if (session == null) {
            session = createSession(raum);
        }

        for (Spieler s : spielerListe) {
            session.addSpieler(s);
            System.out.println("Session-Spieler hinzugefuegt: " + s.getBenutzername());
        }

        spiel.setSession(session);
        System.out.println("Spiel erstellt fuer Raum: " + raum.getName());
        return spiel;
    }

    /**
     * Startet ein Spiel in einem Raum.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn der Start erfolgreich war
     */
    public boolean starteSpiel(String raumName) {
        System.out.println("=== [SpielService] starteSpiel ===");
        System.out.println("Raum: " + raumName);

        spielBeendet.put(raumName, false);

        Spiel spiel = aktiveSpiele.get(raumName);
        if (spiel == null) {
            System.err.println("Kein Spiel fuer Raum: " + raumName);
            return false;
        }

        List<Spieler> spielerListe = spiel.getSpieler();
        int spielerAnzahl = spielerListe.size();
        int kartenProSpieler = KartenDeck.getKartenProSpieler(spielerAnzahl);

        System.out.println(spielerAnzahl + " Spieler, " + kartenProSpieler + " Karten pro Spieler");

        List<Karte> deck = KartenDeck.erstelleDeck(spielerAnzahl);
        System.out.println("Deck erstellt: " + deck.size() + " Karten");

        List<List<Karte>> haende = KartenDeck.verteileKarten(deck, spielerAnzahl);

        for (int i = 0; i < spielerListe.size(); i++) {
            Spieler s = spielerListe.get(i);
            s.setHand(new Hand(haende.get(i)));
            s.setPunkte(0);
            System.out.println(s.getBenutzername() + " erhaelt " + haende.get(i).size() + " Karten (Runde 1)");
            System.out.println("   Karten: " + haende.get(i));
        }

        spiel.starteSpiel();

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Keine Session fuer Raum: " + raumName);
            return false;
        }

        session.setSpielStatus("WAITING");
        session.setAktuelleRunde(1);
        session.setAktuellerZug(1);
        session.setMaxZuegeProRunde(kartenProSpieler);
        session.resetTimer();

        for (Spieler s : spielerListe) {
            session.addSpieler(s);
            System.out.println("Session-Spieler: " + s.getBenutzername() + " Hand: " + s.getHand().getKarten());
        }

        startTimer(raumName);

        System.out.println("Spiel gestartet in Raum: " + raumName);
        return true;
    }

    /**
     * Gibt ein Spiel zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Das Spiel oder null
     */
    public Spiel getSpiel(String raumName) {
        return aktiveSpiele.get(raumName);
    }

    // ============================================================
    // KARTENAUSWAHL
    // ============================================================

    /**
     * Verarbeitet die Kartenwahl eines Spielers.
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
        System.out.println("=== [SpielService] waehleKarte ===");
        System.out.println("Raum: " + raumName);
        System.out.println("Spieler: " + spielerName);
        System.out.println("Karte: " + kartenName);

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("Spiel bereits beendet");
            return false;
        }

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden: " + raumName);
            return false;
        }

        if ("GAME_END".equals(session.getSpielStatus())) {
            System.out.println("Spielstatus ist GAME_END");
            return false;
        }

        String spielerId = null;
        for (Map.Entry<String, Spieler> entry : session.getSpieler().entrySet()) {
            if (entry.getValue().getBenutzername().equals(spielerName)) {
                spielerId = entry.getKey();
                break;
            }
        }

        if (spielerId == null) {
            System.err.println("Spieler nicht in Session: " + spielerName);
            return false;
        }

        if (session.spielerHatGewaehlt(spielerId, zug)) {
            System.out.println("Spieler hat bereits gewaehlt: " + spielerName);
            return true;
        }

        Spieler spieler = session.getSpieler().get(spielerId);
        if (spieler == null) {
            System.err.println("Spieler-Objekt null: " + spielerName);
            return false;
        }

        Karte gewaehlteKarte = null;
        for (Karte k : spieler.getHand().getKarten()) {
            if (k.getName().equals(kartenName)) {
                gewaehlteKarte = k;
                break;
            }
        }

        if (gewaehlteKarte == null) {
            System.err.println("Karte nicht in der Hand: " + kartenName);
            System.err.println("   Hand enthaelt: " + spieler.getHand().getKarten());
            return false;
        }

        spieler.getHand().karteEntfernen(gewaehlteKarte);
        System.out.println("Karte aus Hand entfernt: " + kartenName);
        System.out.println("   Verbleibende Hand: " + spieler.getHand().getKarten());

        session.karteWaehlen(spielerId, kartenName, zug);

        int anzahlGewaehlt = session.getAnzahlGewaehlt(zug);
        int spielerAnzahl = session.getSpielerAnzahl();

        System.out.println(anzahlGewaehlt + "/" + spielerAnzahl + " Spieler haben gewaehlt");

        if (anzahlGewaehlt >= spielerAnzahl) {
            System.out.println("Alle Spieler haben gewaehlt!");
            session.setSpielStatus("REVEAL");
            session.setTimerSekunden(0);

            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);

            if (!continueInProgress.containsKey(raumName) || !continueInProgress.get(raumName)) {
                continueInProgress.put(raumName, true);
                timerExecutor.schedule(() -> {
                    continueSpiel(raumName);
                    continueInProgress.remove(raumName);
                }, 1500, TimeUnit.MILLISECONDS);
            }
        } else {
            fuehreBotZuegeAus(raumName);
        }

        return true;
    }

    // ============================================================
    // CONTINUE SPIEL
    // ============================================================

    /**
     * Setzt das Spiel nach der REVEAL-Phase fort.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn das Fortsetzen erfolgreich war
     */
    public boolean continueSpiel(String raumName) {
        if (continueInProgress.containsKey(raumName) && continueInProgress.get(raumName)) {
            System.out.println("continueSpiel bereits in progress fuer Raum: " + raumName);
            return false;
        }

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("Spiel bereits beendet");
            return false;
        }

        continueInProgress.put(raumName, true);

        try {
            System.out.println("=== [SpielService] continueSpiel ===");
            System.out.println("Raum: " + raumName);

            SpielSession session = getSessionByName(raumName);
            if (session == null) {
                System.err.println("Session nicht gefunden");
                return false;
            }

            if ("GAME_END".equals(session.getSpielStatus())) {
                System.out.println("Spielstatus ist GAME_END");
                return false;
            }

            int zug = session.getAktuellerZug();

            Map<String, String> gewaehlte = session.getKartenFuerZug(zug);
            if (gewaehlte == null || gewaehlte.isEmpty()) {
                System.out.println("Keine Karten gewaehlt fuer Zug " + zug);
                session.setSpielStatus("WAITING");
                session.resetTimer();
                return false;
            }

            // Karten fuer REVEAL anzeigen
            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);

            // Karten weitergeben (nach links)
            List<Spieler> spieler = session.getSpielerInReihenfolge();
            if (spieler.size() >= 2) {
                Map<Spieler, List<Karte>> haende = new HashMap<>();
                for (Spieler s : spieler) {
                    haende.put(s, new ArrayList<>(s.getHand().getKarten()));
                }

                for (int i = 0; i < spieler.size(); i++) {
                    int vonIndex = (i + 1) % spieler.size();
                    Spieler von = spieler.get(vonIndex);
                    spieler.get(i).setHand(new Hand(haende.get(von)));
                }

                System.out.println("Karten weitergegeben (nach links)");
            }

            session.clearChoicesForTurn(zug);

            // Pruefen ob noch Karten vorhanden sind
            boolean hasCards = false;
            for (Spieler s : spieler) {
                if (!s.getHand().isEmpty()) {
                    hasCards = true;
                    break;
                }
            }

            if (!hasCards) {
                // ============================================================
                // RUNDE BEENDET - PUNKTE BERECHNEN
                // ============================================================
                System.out.println("Runde " + session.getAktuelleRunde() + " beendet!");
                werteRundeAus(raumName);

                // ============================================================
                // PRUEFEN OB SPIEL BEENDET (3 RUNDEN)
                // ============================================================
                if (session.getAktuelleRunde() >= MAX_RUNDEN) {
                    System.out.println("Spiel nach " + MAX_RUNDEN + " Runden beendet!");

                    // SPIEL BEENDEN - GEWINNER ERMITTELN
                    String gewinner = ermittleGewinner(raumName);

                    // STATUS SETZEN
                    session.setSpielStatus("GAME_END");
                    session.setTimerSekunden(0);
                    session.setGewinner(gewinner);

                    // PUNKTESTAENDE SPEICHERN
                    Map<String, Integer> punktestaende = getPunktestaende(raumName);
                    session.setPunktestaende(punktestaende);

                    System.out.println("GEWINNER: " + gewinner);
                    System.out.println("PUNKTESTAENDE: " + punktestaende);

                    // Session nicht sofort beenden - Client soll GAME_END sehen
                    // Session wird nach 60 Sekunden automatisch bereinigt
                    timerExecutor.schedule(() -> {
                        beendeSession(raumName);
                        System.out.println("Session cleaned up fuer Raum: " + raumName);
                    }, 60, TimeUnit.SECONDS);

                    return true;
                }

                // ============================================================
                // NEUE RUNDE STARTEN
                // ============================================================
                System.out.println("Starte Runde " + (session.getAktuelleRunde() + 1));

                session.naechsteRunde();
                session.setSpielStatus("WAITING");
                session.resetTimer();

                boolean verteilt = verteileKartenNeu(raumName);
                if (!verteilt) {
                    verteilt = forcedVerteileKartenNeu(raumName);
                    if (!verteilt) {
                        System.err.println("Fehler bei der Karten-Neuverteilung!");
                        return false;
                    }
                }

                System.out.println("Neue Runde " + session.getAktuelleRunde() + " gestartet!");

                for (Spieler s : session.getSpielerInReihenfolge()) {
                    System.out.println("   " + s.getBenutzername() + " Hand: " + s.getHand().getKarten());
                }

            } else {
                session.naechsterZug();
                session.setSpielStatus("WAITING");
                session.resetTimer();
                System.out.println("Naechster Zug: " + session.getAktuellerZug());
            }

            startTimer(raumName);
            return true;

        } finally {
            continueInProgress.remove(raumName);
        }
    }

    // ============================================================
    // KARTEN-NEUVERTEILUNG
    // ============================================================

    /**
     * Verteilt die Karten fuer die naechste Runde neu.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn die Neuverteilung erfolgreich war
     */
    private boolean verteileKartenNeu(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden fuer Neuverteilung");
            return false;
        }

        List<Spieler> spieler = session.getSpielerInReihenfolge();
        if (spieler == null || spieler.isEmpty()) {
            System.err.println("Keine Spieler in der Session!");
            return false;
        }

        int spielerAnzahl = spieler.size();
        int kartenProSpieler = KartenDeck.getKartenProSpieler(spielerAnzahl);

        System.out.println("Neuverteilung: " + spielerAnzahl + " Spieler, " + kartenProSpieler + " Karten pro Spieler");

        List<Karte> alleKarten = new ArrayList<>();
        for (Spieler s : spieler) {
            List<Karte> handKarten = s.getHand().getKarten();
            System.out.println("   " + s.getBenutzername() + " gibt " + handKarten.size() + " Karten ab: " + handKarten);
            alleKarten.addAll(handKarten);
        }

        System.out.println(alleKarten.size() + " Karten gesammelt");

        if (alleKarten.isEmpty()) {
            System.err.println("Keine Karten zum Verteilen! Erstelle neues Deck...");
            List<Karte> neuesDeck = KartenDeck.erstelleDeck(spielerAnzahl);
            alleKarten.addAll(neuesDeck);
            System.out.println("Neues Deck erstellt: " + alleKarten.size() + " Karten");
        }

        Collections.shuffle(alleKarten);

        int index = 0;
        for (Spieler s : spieler) {
            List<Karte> neueHand = new ArrayList<>();
            for (int i = 0; i < kartenProSpieler && index < alleKarten.size(); i++) {
                neueHand.add(alleKarten.get(index++));
            }
            s.setHand(new Hand(neueHand));
            System.out.println(s.getBenutzername() + " erhaelt " + neueHand.size() + " Karten (Runde " + session.getAktuelleRunde() + ")");
            System.out.println("   Karten: " + neueHand);
        }

        session.setMaxZuegeProRunde(kartenProSpieler);
        session.resetChoicesForCurrentTurn();
        session.clearEnthuellung();
        session.clearLetzteAngezeigteKarten();

        for (Spieler s : spieler) {
            session.addSpieler(s);
        }

        System.out.println("Karten neu verteilt fuer Runde " + session.getAktuelleRunde());
        return true;
    }

    /**
     * Erzwungene Neuverteilung der Karten (Fallback).
     *
     * @param raumName Der Name des Raums
     * @return true, wenn die Neuverteilung erfolgreich war
     */
    private boolean forcedVerteileKartenNeu(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden fuer Forced Redistribution");
            return false;
        }

        List<Spieler> spieler = session.getSpielerInReihenfolge();
        if (spieler == null || spieler.isEmpty()) {
            System.err.println("Keine Spieler in der Session!");
            return false;
        }

        int spielerAnzahl = spieler.size();
        int kartenProSpieler = KartenDeck.getKartenProSpieler(spielerAnzahl);

        System.out.println("Forced Redistribution: " + spielerAnzahl + " Spieler, " + kartenProSpieler + " Karten pro Spieler");

        List<Karte> neuesDeck = KartenDeck.erstelleDeck(spielerAnzahl);
        System.out.println("Neues Deck erstellt: " + neuesDeck.size() + " Karten");

        Collections.shuffle(neuesDeck);

        int index = 0;
        for (Spieler s : spieler) {
            List<Karte> neueHand = new ArrayList<>();
            for (int i = 0; i < kartenProSpieler && index < neuesDeck.size(); i++) {
                neueHand.add(neuesDeck.get(index++));
            }
            s.setHand(new Hand(neueHand));
            System.out.println(s.getBenutzername() + " erhaelt " + neueHand.size() + " Karten (Runde " + session.getAktuelleRunde() + ")");
            System.out.println("   Karten: " + neueHand);
        }

        session.setMaxZuegeProRunde(kartenProSpieler);
        session.resetChoicesForCurrentTurn();
        session.clearEnthuellung();
        session.clearLetzteAngezeigteKarten();

        for (Spieler s : spieler) {
            session.addSpieler(s);
        }

        System.out.println("Forced Redistribution erfolgreich fuer Runde " + session.getAktuelleRunde());
        return true;
    }

    // ============================================================
    // PUNKTE UND SPIELENDE
    // ============================================================

    /**
     * Wertet eine Runde aus.
     *
     * @param raumName Der Name des Raums
     */
    public void werteRundeAus(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden");
            return;
        }

        System.out.println("Runde " + session.getAktuelleRunde() + " wird gewertet");

        Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();
        if (karten == null || karten.isEmpty()) {
            System.out.println("Keine Karten fuer die Wertung");
            return;
        }

        System.out.println("   Ausgespielte Karten: " + karten);

        // Punkte basierend auf Kartentyp (vereinfacht)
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
                int punkte = getKartenPunkte(kartenName);
                spieler.addPunkte(punkte);
                System.out.println("   " + spielerName + " erhaelt " + punkte + " Punkte fuer " + kartenName);
            }
        }

        System.out.println("--- Punktestand nach Runde " + session.getAktuelleRunde() + " ---");
        for (Spieler s : session.getSpieler().values()) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }
    }

    /**
     * Berechnet die Punkte fuer eine Karte.
     *
     * @param kartenName Der Name der Karte
     * @return Die Punktzahl
     */
    private int getKartenPunkte(String kartenName) {
        if (kartenName == null) return 0;
        String name = kartenName.toLowerCase();
        if (name.contains("thunfisch")) return 3;
        if (name.contains("lachs")) return 2;
        if (name.contains("ei")) return 1;
        if (name.contains("tempura")) return 5;
        if (name.contains("sashimi")) return 10;
        if (name.contains("maki")) {
            if (name.contains("3")) return 6;
            if (name.contains("2")) return 3;
            return 0;
        }
        return 0;
    }

    /**
     * Ermittelt den Gewinner des Spiels.
     *
     * @param raumName Der Name des Raums
     * @return Der Name des Gewinners
     */
    public String ermittleGewinner(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden");
            return null;
        }

        String gewinner = null;
        int maxPunkte = -1;

        for (Spieler s : session.getSpieler().values()) {
            if (s.getPunkte() > maxPunkte) {
                maxPunkte = s.getPunkte();
                gewinner = s.getBenutzername();
            }
        }

        System.out.println("GEWINNER: " + gewinner + " mit " + maxPunkte + " Punkten");

        // Statistiken aktualisieren
        for (Spieler s : session.getSpieler().values()) {
            if (s.getBenutzername().equals(gewinner)) {
                s.erhoeheGewonneneSpiele();
            }
            s.erhoeheGespielteSpiele();
        }

        return gewinner;
    }

    /**
     * Beendet ein Spiel.
     *
     * @param raumName Der Name des Raums
     * @return Der Name des Gewinners
     */
    public String beendeSpiel(String raumName) {
        System.out.println("=== [SpielService] beendeSpiel ===");
        System.out.println("Raum: " + raumName);

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("Spiel bereits beendet");
            return null;
        }

        String gewinner = ermittleGewinner(raumName);

        SpielSession session = getSessionByName(raumName);
        if (session != null) {
            session.setSpielStatus("GAME_END");
            session.setTimerSekunden(0);
            session.setGewinner(gewinner);
            session.setPunktestaende(getPunktestaende(raumName));
        }

        spielBeendet.put(raumName, true);

        return gewinner;
    }

    /**
     * Gibt die Punktestaende aller Spieler zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Map mit Spielernamen und Punkten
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

    // ============================================================
    // SPIELSTATUS
    // ============================================================

    /**
     * Gibt den Spielstatus zurueck.
     *
     * @param raumName Der Name des Raums
     * @param spielerName Der Name des Spielers
     * @return Der Spielstatus als DTO
     */
    public SpielStatusDTO getSpielStatus(String raumName, String spielerName) {
        System.out.println("=== [SpielService] getSpielStatus ===");
        System.out.println("Raum: " + raumName);
        System.out.println("Spieler: " + spielerName);

        // WICHTIG: Wenn Spiel beendet ist, GAME_END zurueckgeben (nicht NO_GAME)
        if (spielBeendet.getOrDefault(raumName, false)) {
            SpielSession session = getSessionByName(raumName);
            if (session != null && "GAME_END".equals(session.getSpielStatus())) {
                // GAME_END Status mit Gewinner zurueckgeben
                Map<String, String> alleKarten = Map.of();
                String gewinner = session.getGewinner();
                int eigenePunkte = 0;
                List<String> handKarten = new ArrayList<>();

                for (Spieler s : session.getSpieler().values()) {
                    if (s.getBenutzername().equals(spielerName)) {
                        eigenePunkte = s.getPunkte();
                    }
                }

                System.out.println("[getSpielStatus] GAME_END - Gewinner: " + gewinner);
                return new SpielStatusDTO("GAME_END", session.getAktuelleRunde(),
                        session.getAktuellerZug(), eigenePunkte, alleKarten, gewinner, handKarten, 0);
            }
            return new SpielStatusDTO("NO_GAME", 0, 0, 0, Map.of(), null, null, 0);
        }

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return new SpielStatusDTO("NO_GAME", 0, 0, 0, Map.of(), null, null, 0);
        }

        int eigenePunkte = 0;
        List<String> handKarten = new ArrayList<>();

        for (Map.Entry<String, Spieler> entry : session.getSpieler().entrySet()) {
            Spieler s = entry.getValue();
            if (s.getBenutzername().equals(spielerName)) {
                eigenePunkte = s.getPunkte();
                for (Karte k : s.getHand().getKarten()) {
                    handKarten.add(k.getName());
                }
                System.out.println("   Handkarten fuer " + spielerName + ": " + handKarten);
            }
        }

        String status = session.getSpielStatus();
        int runde = session.getAktuelleRunde();
        int zug = session.getAktuellerZug();
        int timerSekunden = Math.max(0, session.getTimerSekunden());

        Map<String, String> alleKarten = session.getGewaehlteKartenFuerEnthuellung();
        if (alleKarten == null) alleKarten = Map.of();

        String gewinner = session.getGewinner();

        return new SpielStatusDTO(
                status, runde, zug, eigenePunkte, alleKarten, gewinner, handKarten, timerSekunden
        );
    }

    /**
     * Gibt den Spielstatus zurueck (ohne Spielernamen).
     *
     * @param raumName Der Name des Raums
     * @return Der Spielstatus als DTO
     */
    public SpielStatusDTO getSpielStatus(String raumName) {
        return getSpielStatus(raumName, null);
    }

    // ============================================================
    // BOT-INTEGRATION
    // ============================================================

    /**
     * Fuehrt die Bot-Zuege fuer einen Raum aus.
     *
     * @param raumName Der Name des Raums
     * @return Die Anzahl der ausgeführten Bot-Zuege
     */
    public int fuehreBotZuegeAus(String raumName) {
        System.out.println("[SpielService] fuehreBotZuegeAus fuer Raum: " + raumName);

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("Spiel bereits beendet");
            return 0;
        }

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.out.println("Session nicht gefunden");
            return 0;
        }

        if ("GAME_END".equals(session.getSpielStatus())) {
            System.out.println("Spielstatus ist GAME_END");
            return 0;
        }

        int botZuege = 0;
        int zug = session.getAktuellerZug();

        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("Alle Spieler haben bereits gewaehlt");
            return 0;
        }

        List<String> spielerOhneWahl = session.getSpielerOhneWahl(zug);
        System.out.println("Spieler ohne Wahl: " + spielerOhneWahl);

        for (String spielerId : spielerOhneWahl) {
            Spieler spieler = session.getSpieler().get(spielerId);
            if (spieler == null || !spieler.istBot() || spieler.getHand().isEmpty()) {
                continue;
            }

            Karte gewaehlteKarte = spieler.getHand().getKarten().get(0);
            spieler.getHand().karteEntfernen(gewaehlteKarte);
            session.karteWaehlen(spielerId, gewaehlteKarte.getName(), zug);
            botZuege++;

            System.out.println("Bot " + spieler.getBenutzername() + " spielt: " + gewaehlteKarte.getName());
        }

        System.out.println(botZuege + " Bot-Zuege ausgefuehrt");

        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("Alle Spieler haben gewaehlt (nach Bot-Zuegen)");
            session.setSpielStatus("REVEAL");
            session.setTimerSekunden(0);

            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);

            if (!continueInProgress.containsKey(raumName) || !continueInProgress.get(raumName)) {
                continueInProgress.put(raumName, true);
                timerExecutor.schedule(() -> {
                    continueSpiel(raumName);
                    continueInProgress.remove(raumName);
                }, 1500, TimeUnit.MILLISECONDS);
            }
        }

        return botZuege;
    }

    // ============================================================
    // TIMER-VERWALTUNG
    // ============================================================

    /**
     * Startet den Timer fuer einen Raum.
     *
     * @param raumName Der Name des Raums
     */
    private void startTimer(String raumName) {
        stopTimer(raumName);

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("Spiel bereits beendet, kein Timer");
            return;
        }

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("Session nicht gefunden fuer Timer");
            return;
        }

        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        timerTasks.put(raumName, executor);

        executor.scheduleAtFixedRate(() -> {
            try {
                if (!session.isAktiv()) {
                    return;
                }

                if (spielBeendet.getOrDefault(raumName, false)) {
                    return;
                }

                if ("GAME_END".equals(session.getSpielStatus())) {
                    return;
                }

                if ("WAITING".equals(session.getSpielStatus())) {
                    session.decrementTimer();

                    if (session.getTimerSekunden() <= 0) {
                        System.out.println("Timer abgelaufen in Raum: " + raumName);
                        handleTimerExpired(raumName);
                    }
                }
            } catch (Exception e) {
                System.err.println("Timer-Fehler: " + e.getMessage());
                e.printStackTrace();
            }
        }, 0, 1, TimeUnit.SECONDS);

        System.out.println("Timer gestartet fuer Raum: " + raumName);
    }

    /**
     * Stoppt den Timer fuer einen Raum.
     *
     * @param raumName Der Name des Raums
     */
    private void stopTimer(String raumName) {
        ScheduledExecutorService executor = timerTasks.remove(raumName);
        if (executor != null) {
            executor.shutdownNow();
            System.out.println("Timer gestoppt fuer Raum: " + raumName);
        }
    }

    /**
     * Behandelt den abgelaufenen Timer.
     *
     * @param raumName Der Name des Raums
     */
    private void handleTimerExpired(String raumName) {
        if (spielBeendet.getOrDefault(raumName, false)) {
            return;
        }

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            return;
        }

        if ("GAME_END".equals(session.getSpielStatus())) {
            return;
        }

        int zug = session.getAktuellerZug();
        List<String> spielerOhneWahl = session.getSpielerOhneWahl(zug);

        for (String spielerId : spielerOhneWahl) {
            Spieler spieler = session.getSpieler().get(spielerId);
            if (spieler == null || spieler.getHand().isEmpty()) {
                continue;
            }

            Karte ersteKarte = spieler.getHand().getKarten().get(0);
            spieler.getHand().karteEntfernen(ersteKarte);
            session.karteWaehlen(spielerId, ersteKarte.getName(), zug);

            System.out.println("Auto-Wahl fuer " + spieler.getBenutzername() + ": " + ersteKarte.getName());
        }

        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("Alle Spieler haben gewaehlt (nach Timer)");
            session.setSpielStatus("REVEAL");
            session.setTimerSekunden(0);

            Map<String, String> karten = session.getAktuelleKartenMitNamen();
            session.setGewaehlteKartenFuerEnthuellung(karten);

            if (!continueInProgress.containsKey(raumName) || !continueInProgress.get(raumName)) {
                continueInProgress.put(raumName, true);
                timerExecutor.schedule(() -> {
                    continueSpiel(raumName);
                    continueInProgress.remove(raumName);
                }, 1500, TimeUnit.MILLISECONDS);
            }
        } else {
            session.resetTimer();
        }
    }
}