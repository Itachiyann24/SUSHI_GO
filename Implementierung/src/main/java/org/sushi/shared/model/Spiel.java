package org.sushi.shared.model;

import java.util.*;

/**
 * Repraesentiert ein Spiel Sushi Go!
 *
 * @author SEP Gruppe 06
 * @version 11.0
 */
public class Spiel {

    // ============================================================
    // FELDER
    // ============================================================

    private final List<Spieler> spieler;
    private int aktuelleRunde = 1;
    private int aktuellerZug = 1;
    private int kartenProSpieler = 0;
    private String status = "WAITING";
    private SpielSession session;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    public Spiel(List<Spieler> spieler) {
        if (spieler == null || spieler.size() < 2 || spieler.size() > 5) {
            throw new IllegalArgumentException("Spiel benötigt 2 bis 5 Spieler (gemäß /LB60/)");
        }
        this.spieler = new ArrayList<>(spieler);
        System.out.println("✅ Spiel erstellt mit " + spieler.size() + " Spielern");
    }

    // ============================================================
    // SPIEL-STEUERUNG
    // ============================================================

    public void starteSpiel() {
        System.out.println("=== [Spiel] starteSpiel ===");

        this.kartenProSpieler = KartenDeck.getKartenProSpieler(spieler.size());
        System.out.println("📊 Karten pro Spieler: " + kartenProSpieler);

        this.status = "WAITING";
        this.aktuelleRunde = 1;
        this.aktuellerZug = 1;

        if (session != null) {
            updateSessionStatus(session);
        }

        System.out.println("✅ Spiel gestartet!");
    }

    // ============================================================
    // SESSION-SYNCHRONISATION
    // ============================================================

    public void setSession(SpielSession session) {
        this.session = session;
        if (session != null) {
            updateSessionStatus(session);
        }
    }

    public void updateSessionStatus(SpielSession session) {
        if (session == null) return;
        session.setSpielStatus(this.status);
        session.setAktuelleRunde(this.aktuelleRunde);
        session.setAktuellerZug(this.aktuellerZug);
        session.setMaxZuegeProRunde(this.kartenProSpieler);
    }

    // ============================================================
    // GETTER
    // ============================================================

    public List<Spieler> getSpieler() {
        return new ArrayList<>(spieler);
    }

    public int getAktuelleRunde() {
        return aktuelleRunde;
    }

    public int getAktuellerZug() {
        return aktuellerZug;
    }

    public int getKartenProSpieler() {
        return kartenProSpieler;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}