package org.sushi.client.controller;

import org.sushi.client.gui.PasswortVergessenView;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;

import javafx.application.Platform;
import javafx.scene.control.Alert;

/**
 * Controller für die Passwort-Vergessen-Funktion.
 *
 * @author Michel Ange Nji-Le
 * @version 1.0
 */
public class PasswortVergessenController {

    private final PasswortVergessenView view;
    private final ClientVerbindung verbindung;
    private final VorraumView vorraumView;

    public PasswortVergessenController(PasswortVergessenView view, ClientVerbindung verbindung, VorraumView vorraumView) {
        this.view = view;
        this.verbindung = verbindung;
        this.vorraumView = vorraumView;
        initEvents();
    }

    private void initEvents() {
        view.getSendenButton().setOnAction(e -> linkSenden());
        view.getZurueckButton().setOnAction(e -> {
            view.close();
            vorraumView.show();
        });
    }

    /**
     * Sendet den Link zum Zurücksetzen des Passworts an die eingegebene E-Mail.
     */
    private void linkSenden() {
        String email = view.getEmailFeld().getText().trim();

        // Validierung
        if (email.isEmpty()) {
            view.setStatusNachricht("Bitte E-Mail-Adresse eingeben!", true);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            view.setStatusNachricht("Bitte eine gültige E-Mail-Adresse eingeben!", true);
            return;
        }

        view.setStatusNachricht("Wird gesendet...", false);

        // Asynchroner Aufruf (TODO: Mit echtem Server-Endpunkt verbinden)
        new Thread(() -> {
            try {
                // Temporäre Simulation (später durch echten API-Call ersetzen)
                Thread.sleep(1500);

                Platform.runLater(() -> {
                    // Erfolgsmeldung anzeigen
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Link gesendet");
                    alert.setHeaderText("E-Mail wurde gesendet");
                    alert.setContentText("Ein Link zum Zurücksetzen deines Passworts wurde an " + email + " gesendet.\nBitte überprüfe dein Postfach.");
                    alert.showAndWait();

                    // Fenster schließen und zum Login zurückkehren
                    view.close();
                    vorraumView.show();
                    vorraumView.setStatusNachricht("E-Mail mit Link wurde gesendet!", false);
                    vorraumView.clearFields();
                });

            } catch (Exception e) {
                Platform.runLater(()
                        -> view.setStatusNachricht("Fehler beim Senden: " + e.getMessage(), true));
            }
        }).start();
    }
}
