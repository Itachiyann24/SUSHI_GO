package org.sushi.shared.model;

import org.sushi.shared.enums.StatusRaum;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Spielraum {
    private String raumId;
    private String name;
    private int maxSpieler;
    private boolean isPrivat;
    private String passwort;
    private int timerEinstellung;
    private String hostId;
    private ArrayList<Spieler> spielerListe;
    private StatusRaum status;
    private Spiel spiel;

    public Spielraum(
            String name,
            String passwort,
            int maxSpieler,
            int timerEinstellung,
            String hostId
    ){
        this.raumId = UUID.randomUUID().toString();
        this.name = name;
        this.passwort = passwort;
        this.maxSpieler = maxSpieler;
        this.timerEinstellung = timerEinstellung;
        this.hostId = hostId;
        this.spielerListe = new ArrayList<>();
        this.spiel = null;  // GEÄNDERT: Spiel wird später mit Spielern initialisiert
        this.isPrivat = (passwort.isEmpty());
        this.status = StatusRaum.WARTEND;
    }

    public Spielraum(String raumId,
                     String name,
                     String passwort,
                     int maxSpieler,
                     boolean isPrivat,
                     StatusRaum status,
                     int timerEinstellung,
                     String host){
        this.raumId = raumId;
        this.name = name;
        this.passwort = passwort;
        this.maxSpieler = maxSpieler;
        this.isPrivat = isPrivat;
        this.status = status;
        this.timerEinstellung = timerEinstellung;
        this.hostId = host;
        this.spielerListe = new ArrayList<>();
        this.spiel = null;  // GEÄNDERT: Spiel wird später mit Spielern initialisiert
    }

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

    public String getHostId(){
        return this.hostId;
    }

    // GEÄNDERT: Rückgabetyp von ArrayList auf List geändert
    // Grund: ClassCastException bei Collections.unmodifiableList()
    public List<Spieler> getSpielerListe(){
        return Collections.unmodifiableList(this.spielerListe);
    }

    public StatusRaum getStatus(){
        return this.status;
    }

    public void setSpielerListe(List<Spieler> spielerListe){
        this.spielerListe = new ArrayList<>(spielerListe);
    }

    /**
     * Setzt den Status des Spielraums.
     *
     * @param status Neuer Status des Raums (WARTEND, LAUFEND, BEENDET)
     */
    public void setStatus(StatusRaum status) {
        this.status = status;
    }

    /**
     * Setzt das Spiel für diesen Raum.
     *
     * @param spiel Das Spiel-Objekt
     */
    public void setSpiel(Spiel spiel) {
        this.spiel = spiel;
    }

    /**
     * Gibt das Spiel zurück.
     *
     * @return Das Spiel-Objekt
     */
    public Spiel getSpiel() {
        return spiel;
    }
}