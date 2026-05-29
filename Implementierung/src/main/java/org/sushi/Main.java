package org.sushi;

import javafx.application.Application;
import javafx.stage.Stage;
import org.sushi.client.controller.VorraumController;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;

/**
 * Hauptklasse der Sushi Go!-Anwendung.
 * 
 * Startet den JavaFX-Client und zeigt den Login-Bildschirm an.
 * Entspricht Lastenheft /FA40 (Internetverbindung erforderlich).
 * 
 * @author Pascal Nague
 * @version 1.0
 */
public class Main extends Application {
    
    private ClientVerbindung verbindung;

    /**
     * Hauptmethode zum Starten der Anwendung.
     * 
     * @param args Kommandozeilenargumente
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Initialisiert und startet die JavaFX-Bühne.
     * 
     * @param primaryStage Die primäre Bühne der Anwendung
     */
    @Override
    public void start(Stage primaryStage) {
        // Verbindung zum Server herstellen (Lastenheft /FA40)
        verbindung = new ClientVerbindung();
        
        // Test der Verbindung 
        try {
            verbindung.get("/api/health");
        } catch (Exception e) {
            System.err.println("Achtung: Server nicht erreichbar! Stelle sicher, dass der Server läuft.");
        }
        
        // View und Controller initialisieren
        VorraumView view = new VorraumView(primaryStage);
        new VorraumController(view, verbindung);
        
        // View anzeigen
        view.show();
    }
    
    /**
     * Wird beim Schließen der Anwendung aufgerufen.
     */
    @Override
    public void stop() {
        System.out.println("Sushi Go! wird beendet...");
    }
}