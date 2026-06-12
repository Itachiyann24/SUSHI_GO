package org.sushi.client.controller;

import org.sushi.client.gui.SpielView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;

/**
 * Controller für die Spielansicht.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class SpielController {

    private ClientVerbindung verbindung;
    private ClientSession session;
    private SpielerDTO aktuellerSpieler;
    private String raumName;
    private SpielView view;

    public void init(ClientVerbindung verbindung, ClientSession session,
                     SpielerDTO spieler, String raumName) {
        this.verbindung = verbindung;
        this.session = session;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
    }

    public void setView(SpielView view) {
        this.view = view;
    }

    public void onSendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        // TODO: Nachricht an Server senden
        System.out.println("Nachricht gesendet: " + text);
        view.addChatMessage(aktuellerSpieler.benutzername(), text, "Jetzt");
    }

    public void onLeaveGame() {
        System.out.println("Spiel wird verlassen: " + raumName);
        // TODO: Zurück zur Lobby
        view.close();
    }
}