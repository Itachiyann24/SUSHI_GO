package org.sushi.shared.model;

/**
 * Repraesentiert einen Bot-Spieler im Sushi Go!-System.
 * <p>
 * Ein Bot ist ein KI-gesteuerter Spieler, der automatisch Entscheidungen
 * trifft und an Spielen teilnehmen kann. Bots werden verwendet, um
 * Spiele mit weniger menschlichen Spielern zu fuellen.
 * </p>
 * <p>
 * Eigenschaften eines Bots:
 * <ul>
 *   <li>Automatische Kartenwahl basierend auf dem Schwierigkeitsgrad</li>
 *   <li>Kein menschlicher Eingriff erforderlich</li>
 *   <li>Verschiedene Schwierigkeitsgrade (einfach, komplex, standard)</li>
 *   <li>Verhalten sich wie normale Spieler aus Sicht des Spiels</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Spieler
 * @see org.sushi.server.service.BotService
 * @see org.sushi.server.logic.BotEntscheidungsLogik
 */
public class Bot extends Spieler {

    private String schwierigkeitsgrad;
    private boolean istAktiv;

    /**
     * Konstruktor fuer einen Bot.
     *
     * @param benutzername Der Name des Bots
     * @param schwierigkeitsgrad Der Schwierigkeitsgrad des Bots (Einfach, Komplex, Standard)
     */
    public Bot(String benutzername, String schwierigkeitsgrad) {
        super(benutzername, "Bot", schwierigkeitsgrad, "", benutzername + "@bot.sushi");
        this.schwierigkeitsgrad = schwierigkeitsgrad;
        this.istAktiv = true;
        this.setAvatarPath("/images/Avatars/bot.png");
        this.setIstBot(true);
    }

    /**
     * Gibt den Schwierigkeitsgrad des Bots zurueck.
     *
     * @return Der Schwierigkeitsgrad als String
     */
    public String getSchwierigkeitsgrad() {
        return schwierigkeitsgrad;
    }

    /**
     * Setzt den Schwierigkeitsgrad des Bots.
     *
     * @param schwierigkeitsgrad Der neue Schwierigkeitsgrad
     */
    public void setSchwierigkeitsgrad(String schwierigkeitsgrad) {
        this.schwierigkeitsgrad = schwierigkeitsgrad;
    }

    /**
     * Prueft, ob der Bot aktiv ist.
     *
     * @return true, wenn der Bot aktiv ist
     */
    public boolean istAktiv() {
        return istAktiv;
    }

    /**
     * Aktiviert oder deaktiviert den Bot.
     *
     * @param istAktiv true, wenn der Bot aktiv sein soll
     */
    public void setAktiv(boolean istAktiv) {
        this.istAktiv = istAktiv;
    }

    /**
     * Gibt eine String-Repraesentation des Bots zurueck.
     *
     * @return Die String-Repraesentation des Bots
     */
    @Override
    public String toString() {
        return "Bot{" +
                "benutzername='" + getBenutzername() + '\'' +
                ", schwierigkeitsgrad='" + schwierigkeitsgrad + '\'' +
                ", istAktiv=" + istAktiv +
                '}';
    }
}