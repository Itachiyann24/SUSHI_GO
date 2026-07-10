package org.sushi.server.service;

import org.sushi.shared.model.*;
import org.sushi.shared.dto.SpielStatusDTO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Zentrale Service-Klasse für die Verwaltung von Spielen.
 *
 * @author SEP Gruppe 06
 * @version 20.0 - Mit garantierter Karten-Neuverteilung für Runde 2 und 3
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

    public SpielService() {
        this.aktiveSessions = new ConcurrentHashMap<>();
        this.aktiveSpiele = new ConcurrentHashMap<>();
        this.timerExecutor = Executors.newScheduledThreadPool(10);
        this.timerTasks = new ConcurrentHashMap<>();
        this.continueInProgress = new ConcurrentHashMap<>();
        this.spielBeendet = new ConcurrentHashMap<>();

        System.out.println("✅ [SpielService] SpielService initialisiert");
    }

    // ============================================================
    // SESSION-VERWALTUNG
    // ============================================================

    public SpielSession createSession(Spielraum raum) {
        if (raum == null) {
            throw new IllegalArgumentException("Raum darf nicht null sein!");
        }

        SpielSession session = new SpielSession(raum.getRaumId(), raum.getName());
        aktiveSessions.put(raum.getName(), session);
        System.out.println("✅ Session erstellt fuer Raum: " + raum.getName());
        return session;
    }

    public SpielSession getSessionByName(String raumName) {
        return aktiveSessions.get(raumName);
    }

    public boolean isSessionActive(String raumName) {
        return aktiveSessions.containsKey(raumName) && !spielBeendet.getOrDefault(raumName, false);
    }

    public void beendeSession(String raumName) {
        stopTimer(raumName);
        SpielSession session = aktiveSessions.remove(raumName);
        if (session != null) {
            session.setAktiv(false);
            session.setSpielStatus("GAME_END");
            aktiveSpiele.remove(raumName);
            spielBeendet.put(raumName, true);
            System.out.println("✅ Session beendet fuer Raum: " + raumName);
        }
    }

    public List<SpielSession> getAktiveSessions() {
        return new ArrayList<>(aktiveSessions.values());
    }

    public List<Spiel> getAktiveSpiele() {
        return new ArrayList<>(aktiveSpiele.values());
    }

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

        System.out.println("✅ Spiel erzwungen beendet fuer Raum: " + raumName);
        return true;
    }

    // ============================================================
    // SPIEL-VERWALTUNG
    // ============================================================

    public Spiel erstelleSpiel(Spielraum raum, List<Spieler> spielerListe) {
        if (raum == null) {
            throw new IllegalArgumentException("Raum darf nicht null sein!");
        }

        if (spielerListe == null || spielerListe.size() < 2 || spielerListe.size() > 5) {
            throw new IllegalArgumentException("Spiel benötigt 2 bis 5 Spieler (gemäß /LB60/)");
        }

        System.out.println("=== [SpielService] erstelleSpiel ===");
        System.out.println("📌 Raum: " + raum.getName());
        System.out.println("👤 Spieler: " + spielerListe.size());

        Spiel spiel = new Spiel(spielerListe);
        aktiveSpiele.put(raum.getName(), spiel);
        spielBeendet.put(raum.getName(), false);

        SpielSession session = getSessionByName(raum.getName());
        if (session == null) {
            session = createSession(raum);
        }

        for (Spieler s : spielerListe) {
            session.addSpieler(s);
            System.out.println("👤 Session-Spieler hinzugefügt: " + s.getBenutzername());
        }

        spiel.setSession(session);
        System.out.println("✅ Spiel erstellt fuer Raum: " + raum.getName());
        return spiel;
    }

    public boolean starteSpiel(String raumName) {
        System.out.println("=== [SpielService] starteSpiel ===");
        System.out.println("📌 Raum: " + raumName);

        spielBeendet.put(raumName, false);

        Spiel spiel = aktiveSpiele.get(raumName);
        if (spiel == null) {
            System.err.println("❌ Kein Spiel fuer Raum: " + raumName);
            return false;
        }

        List<Spieler> spielerListe = spiel.getSpieler();
        int spielerAnzahl = spielerListe.size();
        int kartenProSpieler = KartenDeck.getKartenProSpieler(spielerAnzahl);

        System.out.println("📊 " + spielerAnzahl + " Spieler, " + kartenProSpieler + " Karten pro Spieler");

        List<Karte> deck = KartenDeck.erstelleDeck(spielerAnzahl);
        System.out.println("📊 Deck erstellt: " + deck.size() + " Karten");

        List<List<Karte>> haende = KartenDeck.verteileKarten(deck, spielerAnzahl);

        for (int i = 0; i < spielerListe.size(); i++) {
            Spieler s = spielerListe.get(i);
            s.setHand(new Hand(haende.get(i)));
            s.setPunkte(0);
            System.out.println("📤 " + s.getBenutzername() + " erhält " + haende.get(i).size() + " Karten (Runde 1)");
            System.out.println("   Karten: " + haende.get(i));
        }

        spiel.starteSpiel();

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("❌ Keine Session fuer Raum: " + raumName);
            return false;
        }

        session.setSpielStatus("WAITING");
        session.setAktuelleRunde(1);
        session.setAktuellerZug(1);
        session.setMaxZuegeProRunde(kartenProSpieler);
        session.resetTimer();

        for (Spieler s : spielerListe) {
            session.addSpieler(s);
            System.out.println("👤 Session-Spieler: " + s.getBenutzername() + " Hand: " + s.getHand().getKarten());
        }

        startTimer(raumName);

        System.out.println("✅ Spiel gestartet in Raum: " + raumName);
        return true;
    }

    public Spiel getSpiel(String raumName) {
        return aktiveSpiele.get(raumName);
    }

    // ============================================================
    // KARTENAUSWAHL
    // ============================================================

    public boolean waehleKarte(String raumName, String spielerName,
                               String kartenName, int runde, int zug) {
        System.out.println("=== [SpielService] waehleKarte ===");
        System.out.println("📌 Raum: " + raumName);
        System.out.println("👤 Spieler: " + spielerName);
        System.out.println("🃏 Karte: " + kartenName);

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("⚠️ Spiel bereits beendet");
            return false;
        }

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("❌ Session nicht gefunden: " + raumName);
            return false;
        }

        if ("GAME_END".equals(session.getSpielStatus())) {
            System.out.println("⚠️ Spielstatus ist GAME_END");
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
            System.err.println("❌ Spieler nicht in Session: " + spielerName);
            return false;
        }

        if (session.spielerHatGewaehlt(spielerId, zug)) {
            System.out.println("⚠️ Spieler hat bereits gewaehlt: " + spielerName);
            return true;
        }

        Spieler spieler = session.getSpieler().get(spielerId);
        if (spieler == null) {
            System.err.println("❌ Spieler-Objekt null: " + spielerName);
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
            System.err.println("❌ Karte nicht in der Hand: " + kartenName);
            System.err.println("   Hand enthält: " + spieler.getHand().getKarten());
            return false;
        }

        spieler.getHand().karteEntfernen(gewaehlteKarte);
        System.out.println("✅ Karte aus Hand entfernt: " + kartenName);
        System.out.println("   Verbleibende Hand: " + spieler.getHand().getKarten());

        session.karteWaehlen(spielerId, kartenName, zug);

        int anzahlGewaehlt = session.getAnzahlGewaehlt(zug);
        int spielerAnzahl = session.getSpielerAnzahl();

        System.out.println("📊 " + anzahlGewaehlt + "/" + spielerAnzahl + " Spieler haben gewaehlt");

        if (anzahlGewaehlt >= spielerAnzahl) {
            System.out.println("🎉 Alle Spieler haben gewaehlt!");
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
    // CONTINUE SPIEL - MIT GARANTIERTER NEUVERTEILUNG
    // ============================================================

    public boolean continueSpiel(String raumName) {
        if (continueInProgress.containsKey(raumName) && continueInProgress.get(raumName)) {
            System.out.println("⚠️ continueSpiel bereits in progress für Raum: " + raumName);
            return false;
        }

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("⚠️ Spiel bereits beendet");
            return false;
        }

        continueInProgress.put(raumName, true);

        try {
            System.out.println("=== [SpielService] continueSpiel ===");
            System.out.println("📌 Raum: " + raumName);

            SpielSession session = getSessionByName(raumName);
            if (session == null) {
                System.err.println("❌ Session nicht gefunden");
                return false;
            }

            if ("GAME_END".equals(session.getSpielStatus())) {
                System.out.println("⚠️ Spielstatus ist GAME_END");
                return false;
            }

            int zug = session.getAktuellerZug();

            Map<String, String> gewaehlte = session.getKartenFuerZug(zug);
            if (gewaehlte == null || gewaehlte.isEmpty()) {
                System.out.println("⚠️ Keine Karten gewählt für Zug " + zug);
                session.setSpielStatus("WAITING");
                session.resetTimer();
                return false;
            }

            // Karten für REVEAL anzeigen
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

                System.out.println("🔄 Karten weitergegeben (nach links)");
            }

            session.clearChoicesForTurn(zug);

            // Prüfen ob noch Karten vorhanden sind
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
                System.out.println("📊 Runde " + session.getAktuelleRunde() + " beendet!");
                werteRundeAus(raumName);

                // ============================================================
                // PRÜFEN OB SPIEL BEENDET (3 RUNDEN)
                // ============================================================
                if (session.getAktuelleRunde() >= MAX_RUNDEN) {
                    System.out.println("🏆 Spiel nach " + MAX_RUNDEN + " Runden beendet!");
                    beendeSpiel(raumName);
                    return true;
                }

                // ============================================================
                // NEUE RUNDE STARTEN - KARTEN NEU VERTEILEN
                // ============================================================
                System.out.println("🔄 Starte Runde " + (session.getAktuelleRunde() + 1));

                // Runde erhöhen
                session.naechsteRunde();
                session.setSpielStatus("WAITING");
                session.resetTimer();

                // 🔥🔥🔥 KARTEN NEU VERTEILEN FÜR NEUE RUNDE 🔥🔥🔥
                boolean verteilt = verteileKartenNeu(raumName);
                if (!verteilt) {
                    System.err.println("❌ Fehler bei der Karten-Neuverteilung! Versuche Forced Redistribution...");
                    // Forced Redistribution
                    verteilt = forcedVerteileKartenNeu(raumName);
                    if (!verteilt) {
                        System.err.println("❌ Forced Redistribution fehlgeschlagen!");
                        return false;
                    }
                }

                System.out.println("✅ Neue Runde " + session.getAktuelleRunde() + " gestartet!");

                // 🔥 WICHTIG: Session-Status nach Neuverteilung prüfen
                for (Spieler s : session.getSpielerInReihenfolge()) {
                    System.out.println("   👤 " + s.getBenutzername() + " Hand: " + s.getHand().getKarten());
                }

            } else {
                // Nächster Zug in der gleichen Runde
                session.naechsterZug();
                session.setSpielStatus("WAITING");
                session.resetTimer();
                System.out.println("✅ Nächster Zug: " + session.getAktuellerZug());
            }

            startTimer(raumName);
            return true;

        } finally {
            continueInProgress.remove(raumName);
        }
    }

    /**
     * Verteilt Karten für eine neue Runde.
     */
    private boolean verteileKartenNeu(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("❌ Session nicht gefunden für Neuverteilung");
            return false;
        }

        List<Spieler> spieler = session.getSpielerInReihenfolge();
        if (spieler == null || spieler.isEmpty()) {
            System.err.println("❌ Keine Spieler in der Session!");
            return false;
        }

        int spielerAnzahl = spieler.size();
        int kartenProSpieler = KartenDeck.getKartenProSpieler(spielerAnzahl);

        System.out.println("📊 Neuverteilung: " + spielerAnzahl + " Spieler, " + kartenProSpieler + " Karten pro Spieler");

        // 1. Alle Karten von allen Spielern sammeln
        List<Karte> alleKarten = new ArrayList<>();
        for (Spieler s : spieler) {
            List<Karte> handKarten = s.getHand().getKarten();
            System.out.println("   " + s.getBenutzername() + " gibt " + handKarten.size() + " Karten ab: " + handKarten);
            alleKarten.addAll(handKarten);
        }

        System.out.println("📊 " + alleKarten.size() + " Karten gesammelt");

        if (alleKarten.isEmpty()) {
            System.err.println("❌ Keine Karten zum Verteilen! Erstelle neues Deck...");
            // Neues Deck erstellen
            List<Karte> neuesDeck = KartenDeck.erstelleDeck(spielerAnzahl);
            alleKarten.addAll(neuesDeck);
            System.out.println("📊 Neues Deck erstellt: " + alleKarten.size() + " Karten");
        }

        // 2. Karten mischen
        Collections.shuffle(alleKarten);

        // 3. Karten neu verteilen
        int index = 0;
        for (Spieler s : spieler) {
            List<Karte> neueHand = new ArrayList<>();
            for (int i = 0; i < kartenProSpieler && index < alleKarten.size(); i++) {
                neueHand.add(alleKarten.get(index++));
            }
            s.setHand(new Hand(neueHand));
            System.out.println("📤 " + s.getBenutzername() + " erhält " + neueHand.size() + " Karten (Runde " + session.getAktuelleRunde() + ")");
            System.out.println("   Karten: " + neueHand);
        }

        // 4. Session aktualisieren
        session.setMaxZuegeProRunde(kartenProSpieler);
        session.resetChoicesForCurrentTurn();
        session.clearEnthuellung();
        session.clearLetzteAngezeigteKarten();

        // 5. Session-Spieler aktualisieren
        for (Spieler s : spieler) {
            session.addSpieler(s);
        }

        System.out.println("✅ Karten neu verteilt für Runde " + session.getAktuelleRunde());
        return true;
    }

    /**
     * Forced Redistribution - Erzwingt die Neuverteilung mit einem neuen Deck.
     */
    private boolean forcedVerteileKartenNeu(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("❌ Session nicht gefunden für Forced Redistribution");
            return false;
        }

        List<Spieler> spieler = session.getSpielerInReihenfolge();
        if (spieler == null || spieler.isEmpty()) {
            System.err.println("❌ Keine Spieler in der Session!");
            return false;
        }

        int spielerAnzahl = spieler.size();
        int kartenProSpieler = KartenDeck.getKartenProSpieler(spielerAnzahl);

        System.out.println("📊 Forced Redistribution: " + spielerAnzahl + " Spieler, " + kartenProSpieler + " Karten pro Spieler");

        // Neues Deck erstellen
        List<Karte> neuesDeck = KartenDeck.erstelleDeck(spielerAnzahl);
        System.out.println("📊 Neues Deck erstellt: " + neuesDeck.size() + " Karten");

        // Karten mischen
        Collections.shuffle(neuesDeck);

        // Karten verteilen
        int index = 0;
        for (Spieler s : spieler) {
            List<Karte> neueHand = new ArrayList<>();
            for (int i = 0; i < kartenProSpieler && index < neuesDeck.size(); i++) {
                neueHand.add(neuesDeck.get(index++));
            }
            s.setHand(new Hand(neueHand));
            System.out.println("📤 " + s.getBenutzername() + " erhält " + neueHand.size() + " Karten (Runde " + session.getAktuelleRunde() + ")");
            System.out.println("   Karten: " + neueHand);
        }

        // Session aktualisieren
        session.setMaxZuegeProRunde(kartenProSpieler);
        session.resetChoicesForCurrentTurn();
        session.clearEnthuellung();
        session.clearLetzteAngezeigteKarten();

        for (Spieler s : spieler) {
            session.addSpieler(s);
        }

        System.out.println("✅ Forced Redistribution erfolgreich für Runde " + session.getAktuelleRunde());
        return true;
    }

    // ============================================================
    // PUNKTE UND SPIELENDE
    // ============================================================

    public void werteRundeAus(String raumName) {
        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("❌ Session nicht gefunden");
            return;
        }

        System.out.println("📊 Runde " + session.getAktuelleRunde() + " wird gewertet");
    }

    public String beendeSpiel(String raumName) {
        System.out.println("=== [SpielService] beendeSpiel ===");
        System.out.println("📌 Raum: " + raumName);

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("⚠️ Spiel bereits beendet");
            return null;
        }

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("❌ Session nicht gefunden");
            return null;
        }

        session.setSpielStatus("GAME_END");
        session.setTimerSekunden(0);
        spielBeendet.put(raumName, true);

        String gewinner = null;
        int maxPunkte = -1;

        for (Spieler s : session.getSpieler().values()) {
            if (s.getPunkte() > maxPunkte) {
                maxPunkte = s.getPunkte();
                gewinner = s.getBenutzername();
            }
        }

        System.out.println("🏆 Gewinner: " + gewinner + " mit " + maxPunkte + " Punkten");

        for (Spieler s : session.getSpieler().values()) {
            if (s.getBenutzername().equals(gewinner)) {
                s.erhoeheGewonneneSpiele();
            }
            s.erhoeheGespielteSpiele();
        }

        timerExecutor.schedule(() -> {
            beendeSession(raumName);
            System.out.println("🗑️ Session cleaned up fuer Raum: " + raumName);
        }, 10, TimeUnit.SECONDS);

        return gewinner;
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

    // ============================================================
    // SPIELSTATUS
    // ============================================================

    public SpielStatusDTO getSpielStatus(String raumName, String spielerName) {
        System.out.println("=== [SpielService] getSpielStatus ===");
        System.out.println("📌 Raum: " + raumName);
        System.out.println("👤 Spieler: " + spielerName);

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("⚠️ Spiel ist beendet -> NO_GAME");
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
                System.out.println("   ✅ Handkarten für " + spielerName + ": " + handKarten);
            }
        }

        String status = session.getSpielStatus();
        int runde = session.getAktuelleRunde();
        int zug = session.getAktuellerZug();
        int timerSekunden = Math.max(0, session.getTimerSekunden());

        Map<String, String> alleKarten = session.getGewaehlteKartenFuerEnthuellung();
        if (alleKarten == null) alleKarten = Map.of();

        String gewinner = null;
        if ("GAME_END".equals(status)) {
            gewinner = session.getSpieler().values().stream()
                    .max(Comparator.comparingInt(Spieler::getPunkte))
                    .map(Spieler::getBenutzername)
                    .orElse(null);
        }

        return new SpielStatusDTO(
                status, runde, zug, eigenePunkte, alleKarten, gewinner, handKarten, timerSekunden
        );
    }

    public SpielStatusDTO getSpielStatus(String raumName) {
        return getSpielStatus(raumName, null);
    }

    // ============================================================
    // BOT-INTEGRATION
    // ============================================================

    public int fuehreBotZuegeAus(String raumName) {
        System.out.println("🤖 [SpielService] fuehreBotZuegeAus fuer Raum: " + raumName);

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("⚠️ Spiel bereits beendet");
            return 0;
        }

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.out.println("⚠️ Session nicht gefunden");
            return 0;
        }

        if ("GAME_END".equals(session.getSpielStatus())) {
            System.out.println("⚠️ Spielstatus ist GAME_END");
            return 0;
        }

        int botZuege = 0;
        int zug = session.getAktuellerZug();

        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("✅ Alle Spieler haben bereits gewaehlt");
            return 0;
        }

        List<String> spielerOhneWahl = session.getSpielerOhneWahl(zug);
        System.out.println("📊 Spieler ohne Wahl: " + spielerOhneWahl);

        for (String spielerId : spielerOhneWahl) {
            Spieler spieler = session.getSpieler().get(spielerId);
            if (spieler == null || !spieler.istBot() || spieler.getHand().isEmpty()) {
                continue;
            }

            Karte gewaehlteKarte = spieler.getHand().getKarten().get(0);
            spieler.getHand().karteEntfernen(gewaehlteKarte);
            session.karteWaehlen(spielerId, gewaehlteKarte.getName(), zug);
            botZuege++;

            System.out.println("🤖 Bot " + spieler.getBenutzername() + " spielt: " + gewaehlteKarte.getName());
        }

        System.out.println("📊 " + botZuege + " Bot-Zuege ausgefuehrt");

        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("🎉 Alle Spieler haben gewaehlt (nach Bot-Zuegen)");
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

    private void startTimer(String raumName) {
        stopTimer(raumName);

        if (spielBeendet.getOrDefault(raumName, false)) {
            System.out.println("⚠️ Spiel bereits beendet, kein Timer");
            return;
        }

        SpielSession session = getSessionByName(raumName);
        if (session == null) {
            System.err.println("❌ Session nicht gefunden fuer Timer");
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
                        System.out.println("⏰ Timer abgelaufen in Raum: " + raumName);
                        handleTimerExpired(raumName);
                    }
                }
            } catch (Exception e) {
                System.err.println("❌ Timer-Fehler: " + e.getMessage());
                e.printStackTrace();
            }
        }, 0, 1, TimeUnit.SECONDS);

        System.out.println("⏰ Timer gestartet fuer Raum: " + raumName);
    }

    private void stopTimer(String raumName) {
        ScheduledExecutorService executor = timerTasks.remove(raumName);
        if (executor != null) {
            executor.shutdownNow();
            System.out.println("⏰ Timer gestoppt fuer Raum: " + raumName);
        }
    }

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

            System.out.println("⏰ Auto-Wahl fuer " + spieler.getBenutzername() + ": " + ersteKarte.getName());
        }

        if (session.alleSpielerHabenGewaehlt(zug)) {
            System.out.println("🎉 Alle Spieler haben gewaehlt (nach Timer)");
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