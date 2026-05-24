package org.sushi.shared.model;

import java.util.ArrayList;

public class Spielraum {
    private int id;
    private String name;
    private int maxSpieler;
    private boolean isPrivat;
    private String passWordHash;
    private int timerEinstellung;
    private Spieler host;
    private ArrayList<Spieler> spielerListe;
    private StatusRaum status;

}
