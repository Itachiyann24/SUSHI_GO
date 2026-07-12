package org.sushi.client.controller;

import org.sushi.client.gui.PasswortVergessenView;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;

import javafx.application.Platform;
import javafx.scene.control.Alert;

/**
 * Controller fuer die Passwort-Vergessen-Funktion.
 * <p>
 * Diese Klasse ist verantwortlich fuer die Verarbeitung der Benutzeranfragen
 * zum Zurücksetzen eines vergessenen Passworts. Sie validiert die eingegebene
 * E-Mail-Adresse und sendet eine Anfrage an den Server, um einen
 * Passwort-Zurücksetzungs-Link zu generieren und zu versenden.
 * </p>
 *
 * @author Michel Ange Nji-Le
 * @version 1.0
 * @see PasswortVergessenView
 * @see VorraumView
 * @see ClientVerbindung
 */
public class PasswortVergessenController {

    private final PasswortVergessenView view;
    private final ClientVerbindung verbindung;
    private final VorraumView vorraumView;

    /**
     * Konstruktor fuer den PasswortVergessenController.
     *
     * @param view Die zugehoerige View-Instanz
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param vorraumView Die VorraumView fuer die Rueckkehr zum Login
     */
    public PasswortVergessenController(PasswortVergessenView view, ClientVerbindung verbindung, VorraumView vorraumView) {
        this.view = view;
        this.verbindung = verbindung;
        this.vorraumView = vorraumView;
        initEvents();
    }

    /**
     * Initialisiert die Event-Handler fuer die UI-Elemente.
     * <p>
     * - Der "Senden"-Button loest das Senden des Links aus.
     * - Der "Zurueck"-Button schliesst das Fenster und zeigt die VorraumView an.
     * </p>
     */
    private void initEvents() {
        view.getSendenButton().setOnAction(e -> linkSenden());
        view.getZurueckButton().setOnAction(e -> {
            view.close();
            vorraumView.show();
        });
    }

    /**
     * Sendet den Link zum Zurücksetzen des Passworts an die eingegebene E-Mail.
     * <p>
     * Diese Methode fuehrt folgende Schritte durch:
     * <ol>
     *   <li>Extrahiert und trimmt die eingegebene E-Mail-Adresse</li>
     *   <li>Validiert, ob die E-Mail-Adresse nicht leer ist</li>
     *   <li>Validiert, ob die E-Mail-Adresse ein @ und einen Punkt enthaelt</li>
     *   <li>Sendet die Anfrage asynchron an den Server</li>
     *   <li>Zeigt bei Erfolg eine Bestaetigungsmeldung an</li>
     *   <li>Schliesst das Fenster und kehrt zum Login zurueck</li>
     * </ol>
     * </p>
     * <p>
     * <b>Hinweis:</b> Die Server-Integration ist derzeit simuliert und muss
     * durch einen echten API-Call ersetzt werden.
     * </p>
     */
    private void linkSenden() {
        String email = view.getEmailFeld().getText().trim();

        // Validierung
        if (email.isEmpty()) {
            view.setStatusNachricht("Bitte E-Mail-Adresse eingeben!", true);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            view.setStatusNachricht("Bitte eine gueltige E-Mail-Adresse eingeben!", true);
            return;
        }

        view.setStatusNachricht("Wird gesendet...", false);

        // Asynchroner Aufruf (TODO: Mit echtem Server-Endpunkt verbinden)
        new Thread(() -> {
            try {
                // Temporaere Simulation (spaeter durch echten API-Call ersetzen)
                Thread.sleep(1500);

                Platform.runLater(() -> {
                    // Erfolgsmeldung anzeigen
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Link gesendet");
                    alert.setHeaderText("E-Mail wurde gesendet");
                    alert.setContentText("Ein Link zum Zuruecksetzen deines Passworts wurde an " + email + " gesendet.\nBitte ueberpruefe dein Postfach.");
                    alert.showAndWait();

                    // Fenster schliessen und zum Login zurueckkehren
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