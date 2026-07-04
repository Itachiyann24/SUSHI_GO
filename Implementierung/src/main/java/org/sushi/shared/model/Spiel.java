package org.sushi.shared.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Modellklasse fuer ein Spiel Sushi Go!.
 *
 * Diese Klasse verwaltet den Zustand eines Spiels, einschliesslich:
 * - Die Spieler und ihre Haende
 * - Die aktuelle Runde und den aktuellen Zug
 * - Den Spielstatus
 * - Die Kartenverteilung
 * - Die Punkteberechnung
 *
 * Gemäß Pflichtenheft:
 * - /LB60/: Spiel mit 2 bis 5 Spielern
 * - /LD100/: Kartenmenge pro Spieler ist abhängig von der Anzahl der Spieler
 * - Offizielle Sushi Go! Regeln: 2→10, 3→9, 4→8, 5→7 Karten pro Spieler
 *
 * @author SEP Gruppe 06
 * @version 4.0 - Korrigiert gemäß Pflichtenheft
 */
public class Spiel {

    // ============================================================
    // FELDER
    // ============================================================

    /** Liste der Spieler in diesem Spiel */
    private final List<Spieler> spieler;

    /** Aktuelle Runde (1-3) */
    private int aktuelleRunde;

    /** Aktueller Zug innerhalb der Runde */
    private int aktuellerZug;

    /** Maximale Anzahl Zuege pro Runde (Anzahl Karten pro Spieler) */
    private int kartenProSpieler;

    /** Status des Spiels (WAITING, REVEAL, ROUND_END, GAME_END) */
    private String status;

    /** Map fuer Enthuellung der Karten (spielerName -> kartenName) */
    private Map<String, String> kartenFuerEnthuellung;

    /** Referenz auf die SpielSession */
    private SpielSession session;

    /** Timer-Wert fuer die Session */
    private int timerSekunden;

    /** Maximale Timer-Dauer in Sekunden (gemäß Pflichtenheft) */
    private static final int MAX_TIMER_SEKUNDEN = 30;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    /**
     * Konstruktor fuer ein neues Spiel.
     * Gemäß Pflichtenheft /LB60/: Spiel mit 2 bis 5 Spielern.
     *
     * @param spieler Die Liste der Spieler (2-5)
     * @throws IllegalArgumentException wenn weniger als 2 oder mehr als 5 Spieler
     */
    public Spiel(List<Spieler> spieler) {
        if (spieler == null || spieler.size() < 2 || spieler.size() > 5) {
            throw new IllegalArgumentException("Spiel benötigt 2 bis 5 Spieler (gemäß Pflichtenheft /LB60/)");
        }

        this.spieler = new ArrayList<>(spieler);
        this.aktuelleRunde = 1;
        this.aktuellerZug = 1;
        this.status = "WAITING";
        this.kartenFuerEnthuellung = new HashMap<>();
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        this.kartenProSpieler = 0;
        System.out.println("Neues Spiel erstellt mit " + spieler.size() + " Spielern (gemäß Pflichtenheft /LB60/)");
    }

    // ============================================================
    // SPIEL-STEUERUNG
    // ============================================================

    /**
     * Startet das Spiel.
     * Verteilt die Karten an alle Spieler.
     * Gemäß Pflichtenheft /LD100/: Kartenmenge abhängig von Spieleranzahl.
     */
    public void starteSpiel() {
        System.out.println("=== starteSpiel ===");
        System.out.println("Spieleranzahl: " + spieler.size());

        // ✅ Gemäß Pflichtenheft /LD100/: Karten pro Spieler abhängig von Spieleranzahl
        this.kartenProSpieler = berechneKartenProSpieler(spieler.size());
        System.out.println("Karten pro Spieler: " + kartenProSpieler + " (gemäß Pflichtenheft /LD100/)");

        // Karten mischen
        List<String> kartenNamen = KartenDeck.erzeugeKartenNamen();
        Collections.shuffle(kartenNamen);
        System.out.println("Gesamtkarten im Deck: " + kartenNamen.size());

        // ✅ Nur die benötigte Anzahl Karten nehmen (gemäß offiziellen Regeln)
        int benoetigteKarten = kartenProSpieler * spieler.size();
        if (kartenNamen.size() > benoetigteKarten) {
            kartenNamen = kartenNamen.subList(0, benoetigteKarten);
            System.out.println("Deck auf " + benoetigteKarten + " Karten reduziert");
        }

        // Karten verteilen
        int index = 0;
        for (Spieler s : spieler) {
            List<Karte> handKarten = new ArrayList<>();
            for (int i = 0; i < kartenProSpieler && index < kartenNamen.size(); i++) {
                String name = kartenNamen.get(index++);
                handKarten.add(new DummyKarte(name, getKartenTyp(name)));
            }
            s.setHand(new Hand(handKarten));
            s.setPunkte(0);
            System.out.println("Spieler " + s.getBenutzername() + " erhält " + handKarten.size() + " Karten");
        }

        this.status = "WAITING";
        this.aktuelleRunde = 1;
        this.aktuellerZug = 1;
        this.kartenFuerEnthuellung = new HashMap<>();
        this.timerSekunden = MAX_TIMER_SEKUNDEN;

        System.out.println("Spiel gestartet! Runde 1, Zug 1");
    }

    /**
     * Berechnet die Anzahl Karten pro Spieler gemäß den offiziellen Sushi Go! Regeln.
     * Gemäß Pflichtenheft /LD100/: Abhängig von der Anzahl der Spieler.
     *
     * @param spielerAnzahl Die Anzahl der Spieler (2-5)
     * @return Die Anzahl Karten pro Spieler
     */
    private int berechneKartenProSpieler(int spielerAnzahl) {
        switch (spielerAnzahl) {
            case 2: return 10;
            case 3: return 9;
            case 4: return 8;
            case 5: return 7;
            default:
                System.err.println("Ungültige Spieleranzahl: " + spielerAnzahl + " (gemäß Pflichtenheft /LB60/ sind 2-5 erlaubt)");
                return 10; // Fallback
        }
    }

    /**
     * Naechster Zug.
     */
    public void naechsterZug() {
        aktuellerZug++;
        this.status = "WAITING";
        this.kartenFuerEnthuellung = new HashMap<>();
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        System.out.println("Naechster Zug: " + aktuellerZug);

        if (session != null) {
            updateSessionStatus(session);
        }
    }

    /**
     * Naechste Runde.
     * Gemäß Pflichtenheft: 3 Runden pro Spiel.
     */
    public void naechsteRunde() {
        if (aktuelleRunde >= 3) {
            System.out.println("Spiel bereits in Runde 3 - kann nicht weitergehen");
            return;
        }

        aktuelleRunde++;
        aktuellerZug = 1;
        this.status = "WAITING";
        this.kartenFuerEnthuellung = new HashMap<>();
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        System.out.println("Naechste Runde: " + aktuelleRunde);

        // Karten neu verteilen
        verteileKartenNeu();

        if (session != null) {
            updateSessionStatus(session);
        }
    }

    /**
     * Verteilt die Karten fuer die naechste Runde neu.
     * Gemäß Pflichtenheft /LD100/: Kartenmenge abhängig von Spieleranzahl.
     */
    private void verteileKartenNeu() {
        System.out.println("=== verteileKartenNeu für Runde " + aktuelleRunde + " ===");

        // ✅ Gemäß Pflichtenheft /LD100/: Karten pro Spieler abhängig von Spieleranzahl
        this.kartenProSpieler = berechneKartenProSpieler(spieler.size());
        System.out.println("Karten pro Spieler: " + kartenProSpieler + " (gemäß Pflichtenheft /LD100/)");

        // Sammle alle Karten von allen Spielern
        List<Karte> alleKarten = new ArrayList<>();
        for (Spieler s : spieler) {
            alleKarten.addAll(s.getHand().getKarten());
            s.setHand(new Hand());
        }

        System.out.println("Alle Karten gesammelt: " + alleKarten.size());

        // Mischen
        Collections.shuffle(alleKarten);

        // ✅ Nur die benötigte Anzahl Karten nehmen
        int benoetigteKarten = kartenProSpieler * spieler.size();
        if (alleKarten.size() > benoetigteKarten) {
            // Die überschüssigen Karten werden nicht verwendet (gemäß offiziellen Regeln)
            alleKarten = alleKarten.subList(0, benoetigteKarten);
            System.out.println("Deck auf " + benoetigteKarten + " Karten reduziert");
        }

        // Neu verteilen
        int index = 0;
        for (Spieler s : spieler) {
            List<Karte> neueHand = new ArrayList<>();
            for (int i = 0; i < kartenProSpieler && index < alleKarten.size(); i++) {
                neueHand.add(alleKarten.get(index++));
            }
            s.setHand(new Hand(neueHand));
            System.out.println("Spieler " + s.getBenutzername() + " erhält " + neueHand.size() + " Karten für Runde " + aktuelleRunde);
        }
    }

    /**
     * Beendet die aktuelle Runde und wertet sie aus.
     * Gemäß Pflichtenheft: 3 Runden pro Spiel.
     */
    public void beendeRunde() {
        System.out.println("Beende Runde " + aktuelleRunde);
        this.status = "ROUND_END";

        // Punkte berechnen
        // (In einer vollstaendigen Implementierung wuerde hier die Punkteberechnung erfolgen)

        // Pruefen ob Spiel beendet (gemäß Pflichtenheft: 3 Runden)
        if (aktuelleRunde >= 3) {
            this.status = "GAME_END";
            System.out.println("Spiel beendet nach 3 Runden (gemäß Pflichtenheft)");
        }

        if (session != null) {
            updateSessionStatus(session);
        }
    }

    // ============================================================
    // KARTENWAHL
    // ============================================================

    /**
     * Spieler waehlt eine Karte.
     * Gemäß Pflichtenheft /FA60/: Alle Spieler wählen gleichzeitig.
     *
     * @param spieler Der Spieler
     * @param kartenName Der Name der gewaehlten Karte
     * @return true, wenn die Wahl erfolgreich war
     */
    public boolean waehleKarte(Spieler spieler, String kartenName) {
        if (spieler == null || kartenName == null) {
            return false;
        }

        // Pruefen ob der Spieler die Karte hat
        Hand hand = spieler.getHand();
        if (!hand.enthaeltKarte(kartenName)) {
            System.err.println("Spieler " + spieler.getBenutzername() + " hat keine Karte mit Namen: " + kartenName);
            return false;
        }

        // Karte aus der Hand entfernen
        Karte karte = hand.karteEntfernen(kartenName);
        if (karte == null) {
            return false;
        }

        // Karte fuer Enthuellung speichern
        kartenFuerEnthuellung.put(spieler.getBenutzername(), kartenName);

        System.out.println("Spieler " + spieler.getBenutzername() + " waehlt: " + kartenName);

        // Pruefen ob alle Spieler gewaehlt haben
        if (alleSpielerHabenGewaehlt()) {
            this.status = "REVEAL";
            System.out.println("ALLE Spieler haben gewaehlt! (gemäß Pflichtenheft /FA60/ - gleichzeitige Auswahl)");
        }

        if (session != null) {
            updateSessionStatus(session);
        }

        return true;
    }

    /**
     * Prueft, ob alle Spieler ihre Karte gewaehlt haben.
     *
     * @return true, wenn alle Spieler gewaehlt haben
     */
    private boolean alleSpielerHabenGewaehlt() {
        for (Spieler s : spieler) {
            if (!kartenFuerEnthuellung.containsKey(s.getBenutzername())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Gibt die gewaehlten Karten fuer die Enthuellung zurueck.
     *
     * @return Map mit Spielernamen und Kartennamen
     */
    public Map<String, String> getKartenFuerEnthuellung() {
        return new HashMap<>(kartenFuerEnthuellung);
    }

    /**
     * Loescht die gewaehlten Karten fuer die Enthuellung.
     */
    public void clearEnthuellung() {
        kartenFuerEnthuellung = new HashMap<>();
    }

    // ============================================================
    // SESSION-SYNCHRONISATION
    // ============================================================

    /**
     * Setzt die Session fuer dieses Spiel.
     *
     * @param session Die SpielSession
     */
    public void setSession(SpielSession session) {
        this.session = session;
        if (session != null) {
            updateSessionStatus(session);
        }
    }

    /**
     * Aktualisiert den Status der Session mit den aktuellen Spieldaten.
     *
     * @param session Die SpielSession
     */
    public void updateSessionStatus(SpielSession session) {
        if (session == null) {
            return;
        }

        session.setSpielStatus(this.status);
        session.setAktuelleRunde(this.aktuelleRunde);
        session.setAktuellerZug(this.aktuellerZug);
        session.setMaxZuegeProRunde(this.kartenProSpieler);
        session.setTimerSekunden(this.timerSekunden);

        syncRevealCardsToSession(session);

        System.out.println("Session Status aktualisiert: " + this.status +
                " (Runde " + this.aktuelleRunde + ", Zug " + this.aktuellerZug + ")");
    }

    /**
     * Synchronisiert die Karten fuer die Enthuellung mit der Session.
     *
     * @param session Die SpielSession
     */
    public void syncRevealCardsToSession(SpielSession session) {
        if (session == null) {
            return;
        }

        if ("REVEAL".equals(this.status)) {
            Map<String, String> karten = getKartenFuerEnthuellung();
            if (!karten.isEmpty()) {
                session.setGewaehlteKartenFuerEnthuellung(karten);
                System.out.println("Sync Reveal Cards: " + karten);
            }
        }
    }

    /**
     * Aktualisiert den Status der Session ohne den Status zu ueberschreiben.
     *
     * @param session Die SpielSession
     */
    public void updateSessionStatusWithoutOverwriting(SpielSession session) {
        if (session == null) {
            return;
        }

        String aktuellerStatus = session.getSpielStatus();
        System.out.println("updateSessionStatusWithoutOverwriting: Aktueller Status = " + aktuellerStatus);

        if (!"WAITING".equals(aktuellerStatus) && !"NEW_ROUND".equals(aktuellerStatus)) {
            session.setSpielStatus(this.status);
            System.out.println("updateSessionStatusWithoutOverwriting: Status gesetzt auf " + this.status);
        } else {
            System.out.println("updateSessionStatusWithoutOverwriting: Status " + aktuellerStatus + " beibehalten");
        }

        session.setAktuelleRunde(this.aktuelleRunde);
        session.setAktuellerZug(this.aktuellerZug);
        session.setMaxZuegeProRunde(this.kartenProSpieler);
        session.setTimerSekunden(this.timerSekunden);

        if ("WAITING".equals(aktuellerStatus) || "NEW_ROUND".equals(aktuellerStatus)) {
            session.resetTimer();
        }

        syncRevealCardsToSession(session);

        System.out.println("updateSessionStatusWithoutOverwriting: Runde=" + this.aktuelleRunde +
                ", Zug=" + this.aktuellerZug + ", Timer=" + this.timerSekunden + "s");
    }

    // ============================================================
    // HILFSMETHODEN
    // ============================================================

    /**
     * Bestimmt den Kartentyp aus dem Namen.
     *
     * @param kartenName Der Name der Karte
     * @return Der Kartentyp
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

    /**
     * Prueft, ob ein Spieler noch Karten hat.
     *
     * @param spieler Der Spieler
     * @return true, wenn der Spieler noch Karten hat
     */
    public boolean hatKarten(Spieler spieler) {
        return spieler != null && spieler.getHand() != null && !spieler.getHand().isEmpty();
    }

    /**
     * Gibt die Anzahl der verbleibenden Karten eines Spielers zurueck.
     *
     * @param spieler Der Spieler
     * @return Anzahl der Karten
     */
    public int getKartenAnzahl(Spieler spieler) {
        if (spieler == null || spieler.getHand() == null) {
            return 0;
        }
        return spieler.getHand().getAnzahlKarten();
    }

    // ============================================================
    // GETTER UND SETTER
    // ============================================================

    /**
     * Gibt die Liste der Spieler zurueck.
     *
     * @return Liste der Spieler
     */
    public List<Spieler> getSpieler() {
        return new ArrayList<>(spieler);
    }

    /**
     * Gibt die aktuelle Runde zurueck.
     *
     * @return Die aktuelle Runde
     */
    public int getAktuelleRunde() {
        return aktuelleRunde;
    }

    /**
     * Setzt die aktuelle Runde.
     *
     * @param aktuelleRunde Die neue Runde
     */
    public void setAktuelleRunde(int aktuelleRunde) {
        this.aktuelleRunde = aktuelleRunde;
    }

    /**
     * Gibt den aktuellen Zug zurueck.
     *
     * @return Der aktuelle Zug
     */
    public int getAktuellerZug() {
        return aktuellerZug;
    }

    /**
     * Setzt den aktuellen Zug.
     *
     * @param aktuellerZug Der neue Zug
     */
    public void setAktuellerZug(int aktuellerZug) {
        this.aktuellerZug = aktuellerZug;
    }

    /**
     * Gibt die Anzahl der Karten pro Spieler zurueck.
     * Gemäß Pflichtenheft /LD100/: Abhängig von der Anzahl der Spieler.
     *
     * @return Anzahl der Karten pro Spieler
     */
    public int getKartenProSpieler() {
        return kartenProSpieler;
    }

    /**
     * Setzt die Anzahl der Karten pro Spieler.
     *
     * @param kartenProSpieler Die neue Anzahl
     */
    public void setKartenProSpieler(int kartenProSpieler) {
        this.kartenProSpieler = kartenProSpieler;
    }

    /**
     * Gibt den Spielstatus zurueck.
     *
     * @return Der Spielstatus
     */
    public String getStatus() {
        return status;
    }

    /**
     * Setzt den Spielstatus.
     *
     * @param status Der neue Spielstatus
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gibt die Timer-Sekunden zurueck.
     *
     * @return Die Timer-Sekunden
     */
    public int getTimerSekunden() {
        return timerSekunden;
    }

    /**
     * Setzt die Timer-Sekunden.
     *
     * @param timerSekunden Die neuen Timer-Sekunden
     */
    public void setTimerSekunden(int timerSekunden) {
        this.timerSekunden = Math.max(0, Math.min(timerSekunden, MAX_TIMER_SEKUNDEN));
    }

    // ============================================================
    // TO_STRING
    // ============================================================

    @Override
    public String toString() {
        return "Spiel{" +
                "spieler=" + spieler.size() +
                ", aktuelleRunde=" + aktuelleRunde +
                ", aktuellerZug=" + aktuellerZug +
                ", status='" + status + '\'' +
                ", kartenProSpieler=" + kartenProSpieler +
                ", timerSekunden=" + timerSekunden +
                '}';
    }
}