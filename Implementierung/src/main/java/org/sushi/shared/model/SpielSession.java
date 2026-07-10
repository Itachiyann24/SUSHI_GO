package org.sushi.shared.model;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Verwaltet eine Spielsession fuer einen Raum.
 *
 * @author SEP Gruppe 06
 * @version 12.0 - Mit Gewinner und Punkteständen
 */
public class SpielSession {

    // ============================================================
    // FELDER
    // ============================================================

    private final String raumId;
    private final String raumName;
    private final Map<String, Spieler> spieler;
    private final List<String> spielerReihenfolge;
    private final Map<Integer, Map<String, String>> gewaehlteKarten;
    private Map<String, String> kartenFuerEnthuellung;
    private Map<String, String> letzteAngezeigteKarten;
    private final List<Runde> runden;

    private int aktuelleRunde;
    private int aktuellerZug;
    private int maxZuegeProRunde;
    private String spielStatus;
    private int timerSekunden;
    private boolean aktiv;

    // 🔥 NEU: Für Spielende
    private String gewinner;
    private Map<String, Integer> punktestaende;

    private static final int MAX_TIMER_SEKUNDEN = 30;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    public SpielSession(String raumId, String raumName) {
        this.raumId = raumId;
        this.raumName = raumName;
        this.spieler = new LinkedHashMap<>();
        this.spielerReihenfolge = new ArrayList<>();
        this.gewaehlteKarten = new ConcurrentHashMap<>();
        this.kartenFuerEnthuellung = new HashMap<>();
        this.letzteAngezeigteKarten = new HashMap<>();
        this.runden = new ArrayList<>();
        this.aktuelleRunde = 1;
        this.aktuellerZug = 1;
        this.spielStatus = "WAITING";
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        this.aktiv = true;
        this.gewinner = null;
        this.punktestaende = new HashMap<>();

        this.gewaehlteKarten.put(1, new ConcurrentHashMap<>());

        System.out.println("✅ SpielSession erstellt: " + raumName);
    }

    // ============================================================
    // SPIELER-VERWALTUNG
    // ============================================================

    public void addSpieler(Spieler spieler) {
        if (spieler == null) return;
        if (!this.spieler.containsKey(spieler.getId())) {
            this.spieler.put(spieler.getId(), spieler);
            if (!this.spielerReihenfolge.contains(spieler.getId())) {
                this.spielerReihenfolge.add(spieler.getId());
            }
            System.out.println("👤 Spieler hinzugefuegt: " + spieler.getBenutzername());
        } else {
            // Spieler aktualisieren (z.B. nach Neuverteilung)
            this.spieler.put(spieler.getId(), spieler);
            System.out.println("👤 Spieler aktualisiert: " + spieler.getBenutzername());
        }
    }

    public void removeSpieler(String spielerId) {
        Spieler entfernt = this.spieler.remove(spielerId);
        if (entfernt != null) {
            this.spielerReihenfolge.remove(spielerId);
            System.out.println("👤 Spieler entfernt: " + entfernt.getBenutzername());
        }
    }

    public List<Spieler> getSpielerInReihenfolge() {
        List<Spieler> result = new ArrayList<>();
        for (String id : spielerReihenfolge) {
            Spieler s = spieler.get(id);
            if (s != null) result.add(s);
        }
        return result;
    }

    public Map<String, Spieler> getSpieler() {
        return spieler;
    }

    public int getSpielerAnzahl() {
        return spieler.size();
    }

    public List<String> getSpielerIds() {
        return new ArrayList<>(spieler.keySet());
    }

    // ============================================================
    // KARTENAUSWAHL
    // ============================================================

    public Map<Integer, Map<String, String>> getGewaehlteKarten() {
        return gewaehlteKarten;
    }

    public boolean karteWaehlen(String spielerId, String kartenName, int zug) {
        if (!spieler.containsKey(spielerId)) {
            System.err.println("❌ Spieler nicht in Session: " + spielerId);
            return false;
        }

        gewaehlteKarten.computeIfAbsent(zug, k -> new ConcurrentHashMap<>())
                .put(spielerId, kartenName);
        System.out.println("✅ Karte gespeichert: " + spielerId + " -> " + kartenName);
        return true;
    }

    public boolean spielerHatGewaehlt(String spielerId, int zug) {
        Map<String, String> karten = gewaehlteKarten.get(zug);
        return karten != null && karten.containsKey(spielerId);
    }

    public boolean alleSpielerHabenGewaehlt(int zug) {
        Map<String, String> karten = gewaehlteKarten.get(zug);
        return karten != null && karten.size() >= spieler.size();
    }

    public int getAnzahlGewaehlt(int zug) {
        Map<String, String> karten = gewaehlteKarten.get(zug);
        return karten != null ? karten.size() : 0;
    }

    public List<String> getSpielerOhneWahl(int zug) {
        List<String> result = new ArrayList<>();
        Map<String, String> wahlen = gewaehlteKarten.getOrDefault(zug, new HashMap<>());
        for (String spielerId : spieler.keySet()) {
            if (!wahlen.containsKey(spielerId)) {
                result.add(spielerId);
            }
        }
        return result;
    }

    public Map<String, String> getKartenFuerZug(int zug) {
        return gewaehlteKarten.getOrDefault(zug, new HashMap<>());
    }

    public Map<String, String> getAktuelleKartenMitNamen() {
        Map<String, String> result = new HashMap<>();
        Map<String, String> karten = gewaehlteKarten.get(aktuellerZug);
        if (karten != null) {
            for (Map.Entry<String, String> entry : karten.entrySet()) {
                Spieler spieler = this.spieler.get(entry.getKey());
                if (spieler != null) {
                    result.put(spieler.getBenutzername(), entry.getValue());
                }
            }
        }
        return result;
    }

    public void clearChoicesForTurn(int zug) {
        gewaehlteKarten.remove(zug);
        System.out.println("🗑️ Wahlen fuer Zug " + zug + " geloescht");
    }

    public void resetChoicesForCurrentTurn() {
        gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
        System.out.println("✅ Choices reset for turn " + aktuellerZug);
    }

    // ============================================================
    // ENTHUELLUNG
    // ============================================================

    public void setGewaehlteKartenFuerEnthuellung(Map<String, String> karten) {
        this.kartenFuerEnthuellung = new HashMap<>(karten);
        this.letzteAngezeigteKarten = new HashMap<>(karten);
        System.out.println("📊 Karten fuer Enthuellung gespeichert: " + karten.size() + " Karten");
    }

    public Map<String, String> getGewaehlteKartenFuerEnthuellung() {
        return kartenFuerEnthuellung != null ? new HashMap<>(kartenFuerEnthuellung) : Map.of();
    }

    public void clearEnthuellung() {
        this.kartenFuerEnthuellung = new HashMap<>();
        System.out.println("🗑️ Enthuellung geloescht");
    }

    public Map<String, String> getLetzteAngezeigteKarten() {
        if (kartenFuerEnthuellung != null && !kartenFuerEnthuellung.isEmpty()) {
            return new HashMap<>(kartenFuerEnthuellung);
        }
        if (letzteAngezeigteKarten != null && !letzteAngezeigteKarten.isEmpty()) {
            return new HashMap<>(letzteAngezeigteKarten);
        }
        return getAktuelleKartenMitNamen();
    }

    public void clearLetzteAngezeigteKarten() {
        this.letzteAngezeigteKarten = new HashMap<>();
    }

    // ============================================================
    // RUNDEN
    // ============================================================

    public void addRunde(Runde runde) {
        if (runde != null) {
            this.runden.add(runde);
            System.out.println("✅ Runde " + runde.getRundenNummer() + " gespeichert");
        }
    }

    public List<Runde> getRunden() {
        return new ArrayList<>(runden);
    }

    // ============================================================
    // STEUERUNG
    // ============================================================

    public void naechsterZug() {
        aktuellerZug++;
        resetTimer();
        gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
        kartenFuerEnthuellung = new HashMap<>();
        System.out.println("🔄 Naechster Zug: " + aktuellerZug);
    }

    public void naechsteRunde() {
        aktuelleRunde++;
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        gewaehlteKarten.put(1, new ConcurrentHashMap<>());
        kartenFuerEnthuellung = new HashMap<>();
        letzteAngezeigteKarten = new HashMap<>();
        resetTimer();
        System.out.println("🔄 Naechste Runde: " + aktuelleRunde);
    }

    // ============================================================
    // TIMER
    // ============================================================

    public int getTimerSekunden() { return timerSekunden; }

    public void setTimerSekunden(int timerSekunden) {
        this.timerSekunden = Math.max(0, Math.min(timerSekunden, MAX_TIMER_SEKUNDEN));
    }

    public void decrementTimer() {
        if (timerSekunden > 0) timerSekunden--;
    }

    public void resetTimer() {
        this.timerSekunden = MAX_TIMER_SEKUNDEN;
        System.out.println("⏰ Timer zurueckgesetzt auf " + MAX_TIMER_SEKUNDEN + "s");
    }

    public int getMaxTimerSekunden() { return MAX_TIMER_SEKUNDEN; }

    // ============================================================
    // SESSION-STATUS
    // ============================================================

    public boolean isAktiv() { return aktiv; }

    public void setAktiv(boolean aktiv) { this.aktiv = aktiv; }

    // ============================================================
    // GETTER/SETTER
    // ============================================================

    public String getRaumId() { return raumId; }
    public String getRaumName() { return raumName; }
    public int getAktuelleRunde() { return aktuelleRunde; }
    public void setAktuelleRunde(int runde) { this.aktuelleRunde = runde; }
    public int getAktuellerZug() { return aktuellerZug; }
    public void setAktuellerZug(int zug) { this.aktuellerZug = zug; }
    public int getMaxZuegeProRunde() { return maxZuegeProRunde; }
    public void setMaxZuegeProRunde(int max) { this.maxZuegeProRunde = max; }
    public String getSpielStatus() { return spielStatus; }

    public void setSpielStatus(String status) {
        this.spielStatus = status;
        if ("REVEAL".equals(status) || "GAME_END".equals(status)) {
            setTimerSekunden(0);
        }
        System.out.println("📊 Spielstatus: " + status);
    }

    // ============================================================
    // 🔥 NEU: GEWINNER UND PUNKTESTÄNDE
    // ============================================================

    public String getGewinner() {
        return gewinner;
    }

    public void setGewinner(String gewinner) {
        this.gewinner = gewinner;
        System.out.println("🏆 Gewinner gesetzt: " + gewinner);
    }

    public Map<String, Integer> getPunktestaende() {
        return punktestaende != null ? new HashMap<>(punktestaende) : new HashMap<>();
    }

    public void setPunktestaende(Map<String, Integer> punktestaende) {
        this.punktestaende = punktestaende != null ? new HashMap<>(punktestaende) : new HashMap<>();
        System.out.println("📊 Punktestände gesetzt: " + this.punktestaende);
    }

    /**
     * Fügt einen Punktestand für einen Spieler hinzu oder aktualisiert ihn.
     */
    public void addPunktestand(String spielerName, int punkte) {
        if (punktestaende == null) {
            punktestaende = new HashMap<>();
        }
        punktestaende.put(spielerName, punkte);
    }

    // ============================================================
    // TO-STRING
    // ============================================================

    @Override
    public String toString() {
        return "SpielSession{" +
                "raumName='" + raumName + '\'' +
                ", spieler=" + spieler.size() +
                ", runde=" + aktuelleRunde +
                ", zug=" + aktuellerZug +
                ", status='" + spielStatus + '\'' +
                ", timer=" + timerSekunden + 's' +
                ", gewinner='" + gewinner + '\'' +
                '}';
    }
}