package org.sushi.shared.model;

import org.sushi.shared.enums.StatusRaum;

import java.util.ArrayList;
import java.util.Collections;

public class Spielraum {
    private String raumId;
    private String name;
    private int maxSpieler;
    private boolean isPrivat;
    private String passwort;
    private int timerEinstellung;
    private Spieler host;
    private ArrayList<Spieler> spielerListe;
    private StatusRaum status;
    private Spiel spiel;

    public String getRaumId(){
        return this.raumId;
    }

    public String getName(){
        return this.name;
    }
    public int getMaxSpieler(){
        return this.maxSpieler;
    }
    public boolean isPrivat(){
        return this.isPrivat;
    }
    public String getPassWort(){
        return this.passwort;
    }
    public int getTimerEinstellung(){
        return this.timerEinstellung;
    }
    public Spieler getHost(){
        return this.host;
    }
    public ArrayList<Spieler> getSpielerListe(){
        return (ArrayList<Spieler>) Collections.unmodifiableList(this.spielerListe);
    }

    public StatusRaum getStatus(){
        return this.status;
    }


}
