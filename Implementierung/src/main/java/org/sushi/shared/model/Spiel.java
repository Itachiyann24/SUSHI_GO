package org.sushi.shared.model;

import java.util.List;
import java.util.Map;

public class Spiel {
    private int rundeNr;
    private int dauer;
    private List<Spieler> spielerListe;
    private Map<Spieler,List<Karte>> kartenHaende;
    private List<Karte> ausgespielteKarte;
    private int punkteStand;

}
