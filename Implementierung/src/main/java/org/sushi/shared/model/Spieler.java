package org.sushi.shared.model;

public class Spieler {
    private String benutzername;
    private String vorName;
    private String nachName;
    private String passwort;
    private String email;
    private Status status;
    private int anzahlGewonneneSpiel;
    private int anzahlGespielteSpiele;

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
    public Status getStatus() {
        return status;
    }
    public int getAnzahlGewonneneSpiel() {
        return anzahlGewonneneSpiel;
    }
    public int getAnzahlGespielteSpiele() {
        return anzahlGespielteSpiele;
    }


}
