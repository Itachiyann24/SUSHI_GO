package org.sushi.shared.model;
import org.sushi.shared.enums.SpielerStatus;
public class Spieler {
    private String benutzername;
    private String vorName;
    private String nachName;
    private String passwort;
    private String email;
    private SpielerStatus status;
    private int anzahlGewonneneSpiel;
    private int anzahlGespielteSpiele;
    private String id;

    public String getBenutzername() {
        return benutzername;
    }

    public String getVorName() {
        return vorName;
    }

    public String getNachName() {
        return nachName;
    }

    public String getPasswort() {
        return passwort;
    }

    public String getEmail() {
        return email;
    }

    public SpielerStatus getStatus() {
        return status;
    }

    public int getAnzahlGewonneneSpiel() {
        return anzahlGewonneneSpiel;
    }

    public int getAnzahlGespielteSpiele() {
        return anzahlGespielteSpiele;
    }

    public String getId() {
        return id;
    }

}
