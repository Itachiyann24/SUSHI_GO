package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.gui.SpielView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.model.DummyKarte;
import org.sushi.shared.model.Karte;
import org.sushi.util.Json;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller fuer die Spielansicht (Client).
 * Verwaltet die Spiel-Logik auf Client-Seite.
 * Verbindet die UI mit dem Server ueber HTTP.
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class SpielController {

    // ============================================================
    // FELDER
    // ============================================================

    private ClientVerbindung verbindung;
    private ClientSession session;
    private SpielerDTO aktuellerSpieler;
    private String raumName;
    private SpielView view;
    private List<Karte> aktuelleHand;
    private int aktuelleRunde = 1;
    private int aktuellerZug = 1;
    private boolean wartetAufServer = false;
    private String gewaehlteKarte = null;
    private int gewaehlterIndex = -1;
    private Thread pollingThread;
    private volatile boolean running = true;
    private int serverTimerSekunden = 30;
    private boolean timerSynchronized = false;

    /** Flag, ob die ersten Karten bereits empfangen wurden */
    private boolean ersteKartenEmpfangen = false;

    // ============================================================
    // OEFFENTLICHE METHODEN
    // ============================================================

    public void init(ClientVerbindung verbindung, ClientSession session,
                     SpielerDTO spieler, String raumName) {
        this.verbindung = verbindung;
        this.session = session;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.serverTimerSekunden = 30;
        this.ersteKartenEmpfangen = false;
        starteSpielPolling();
        System.out.println("=== SpielController INIT ===");
        System.out.println("Spieler: " + spieler.benutzername());
        System.out.println("Raum: " + raumName);
    }

    public void setView(SpielView view) {
        this.view = view;
    }

    // ============================================================
    // POLLING
    // ============================================================

    private void starteSpielPolling() {
        pollingThread = new Thread(() -> {
            while (running) {
                try {
                    int interval = (serverTimerSekunden <= 5 && serverTimerSekunden > 0) ? 200 : 800;

                    String url = "/spiel/status?raumName=" + raumName +
                            "&spielerName=" + aktuellerSpieler.benutzername();
                    String response = verbindung.get(url);
                    if (response != null && !response.isEmpty()) {
                        verarbeiteServerAntwort(response);
                    }

                    Thread.sleep(interval);
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    System.err.println("Polling Fehler: " + e.getMessage());
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
        System.out.println("Polling gestartet fuer Raum: " + raumName);
    }

    private void verarbeiteServerAntwort(String response) {
        try {
            System.out.println("Spiel-Update Empfangen: " + response);
            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);
            if (status == null) {
                System.out.println("Kein gueltiger Spielstatus empfangen");
                return;
            }

            System.out.println("Spiel-Update Status: " + status.status());

            // Timer synchronisieren
            int timerVomServer = status.timerSekunden();
            if (timerVomServer >= 0 && timerVomServer != serverTimerSekunden) {
                serverTimerSekunden = timerVomServer;
                System.out.println("Timer vom Server: " + serverTimerSekunden + "s");
                if (view != null) {
                    Platform.runLater(() -> view.updateTimerSynchronized(serverTimerSekunden));
                }
            }

            // Gegner aktualisieren
            updateGegner();

            // UI-Updates auf dem FX-Thread
            Platform.runLater(() -> {
                // Punkte
                if (status.eigenePunkte() > 0) {
                    updatePunkte(status.eigenePunkte());
                }

                // Runde
                if (status.aktuelleRunde() > 0 && status.aktuelleRunde() != aktuelleRunde) {
                    aktuelleRunde = status.aktuelleRunde();
                    updateRunde(aktuelleRunde);
                }

                // Zug
                if (status.aktuellerZug() > 0 && status.aktuellerZug() != aktuellerZug) {
                    aktuellerZug = status.aktuellerZug();
                }

                // ⬇️ REVEAL : Afficher les cartes dans l'Auslage
                if ("REVEAL".equals(status.status()) && status.alleKarten() != null) {
                    if (view != null) view.pauseTimer();
                    onAllCardsSelected(status.alleKarten());
                }

                // ⬇️ NEW_ROUND : Nouvelle main
                if ("NEW_ROUND".equals(status.status()) && status.handKarten() != null) {
                    List<Karte> neueHand = convertStringToKarten(status.handKarten());
                    ersteKartenEmpfangen = true;
                    onNewRound(neueHand, status.aktuelleRunde());
                    if (view != null) view.resetTimer();
                }

                // ⬇️ GAME_END
                if ("GAME_END".equals(status.status()) && status.gewinner() != null) {
                    if (view != null) view.stopTimer();
                    onGameEnd(status.gewinner());
                }

                // ⬇️ WAITING : Gérer les cartes sans réafficher en boucle
                if ("WAITING".equals(status.status())) {
                    if (view != null) {
                        view.timerRunning = true;

                        // Ne pas réafficher si les cartes sont déjà présentes
                        if (!ersteKartenEmpfangen) {
                            if (status.handKarten() != null && !status.handKarten().isEmpty()) {
                                List<Karte> hand = convertStringToKarten(status.handKarten());
                                aktuelleHand = hand;
                                ersteKartenEmpfangen = true;
                                view.updateHand(hand);
                                view.disableCards(false);
                                view.addChatMessage("System", "🃏 " + hand.size() + " Karten erhalten", "Jetzt");
                                System.out.println("✅ Premières cartes affichées: " + hand.size());
                            }
                        } else {
                            // Les cartes sont déjà affichées, ne pas réinitialiser
                            System.out.println("ℹ️ Cartes déjà affichées, pas de mise à jour");
                        }

                        view.disableCards(false);
                    }
                }
            });

        } catch (Exception e) {
            System.err.println("Fehler beim Parsen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================================================
    // GEGNER
    // ============================================================

    private void updateGegner() {
        if (view == null) return;

        Platform.runLater(() -> {
            List<SpielerDTO> gegner = new ArrayList<>();

            try {
                String response = verbindung.get("/rooms/list");
                if (response != null && !response.isEmpty()) {
                    List<SpielRaumDTO> raeume = Json.fromJsonArray(response, SpielRaumDTO.class);
                    for (SpielRaumDTO raum : raeume) {
                        if (raum.name().equals(raumName) && raum.spielerList() != null) {
                            for (SpielerDTO spieler : raum.spielerList()) {
                                if (!spieler.benutzername().equals(aktuellerSpieler.benutzername())) {
                                    gegner.add(spieler);
                                }
                            }
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Fehler beim Laden der Spieler: " + e.getMessage());
                gegner.addAll(getFallbackGegner());
            }

            if (gegner.isEmpty()) {
                gegner.addAll(getFallbackGegner());
            }

            int kartenProSpieler = 9;
            view.setGegner(gegner, kartenProSpieler);
        });
    }

    private List<SpielerDTO> getFallbackGegner() {
        List<SpielerDTO> gegner = new ArrayList<>();
        String currentPlayer = aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "";

        Map<String, String> defaultAvatars = new HashMap<>();
        defaultAvatars.put("jenner", "/images/Avatars/a1.png");
        defaultAvatars.put("michel", "/images/Avatars/a2.png");
        defaultAvatars.put("Bot_3", "/images/Avatars/bot.png");
        defaultAvatars.put("yann", "/images/Avatars/a3.png");
        defaultAvatars.put("spieler1", "/images/Avatars/a4.png");
        defaultAvatars.put("spieler3", "/images/Avatars/a5.png");
        defaultAvatars.put("spieler4", "/images/Avatars/a6.png");

        for (Map.Entry<String, String> entry : defaultAvatars.entrySet()) {
            if (!entry.getKey().equals(currentPlayer)) {
                gegner.add(new SpielerDTO(entry.getKey(), null, entry.getValue()));
            }
        }
        return gegner;
    }

    // ============================================================
    // KARTEN-KONVERTIERUNG
    // ============================================================

    private List<Karte> convertStringToKarten(List<String> kartenNamen) {
        List<Karte> karten = new ArrayList<>();
        if (kartenNamen == null) {
            return karten;
        }
        for (String name : kartenNamen) {
            String typ = getKartenTyp(name);
            karten.add(new DummyKarte(name, typ));
        }
        return karten;
    }

    private String getKartenTyp(String kartenName) {
        String name = kartenName.toLowerCase();
        if (name.contains("maki")) return "maki";
        if (name.contains("tempura")) return "tempura";
        if (name.contains("sashimi")) return "sashimi";
        if (name.contains("nigiri")) return "nigiri";
        if (name.contains("wasabi")) return "wasabi";
        if (name.contains("pudding")) return "pudding";
        if (name.contains("staebchen") || name.contains("stäbchen")) return "staebchen";
        if (name.contains("teigtasche") || name.contains("dumpling")) return "teigtasche";
        return "karte";
    }

    private int getKartenWert(Karte karte) {
        String name = karte.getName().toLowerCase();
        if (name.contains("lachs")) return 2;
        if (name.contains("thunfisch")) return 3;
        if (name.contains("ei")) return 1;
        return 0;
    }

    // ============================================================
    // KARTENAUSWAHL
    // ============================================================

    public void onCardSelected(int kartenIndex, String kartenName) {
        System.out.println("🎯 onCardSelected: " + kartenName + " (Index: " + kartenIndex + ")");

        if (wartetAufServer) {
            if (view != null) {
                view.addChatMessage("System", "Bitte warten, andere Spieler sind noch am Überlegen...", "");
            }
            return;
        }

        System.out.println("✅ Karte gewählt: " + kartenName);
        gewaehlteKarte = kartenName;
        gewaehlterIndex = kartenIndex;

        if (view != null) {
            Platform.runLater(() -> view.markCardAsSelected(kartenIndex));
        }
        sendCardChoice();
    }

    private void sendCardChoice() {
        if (gewaehlteKarte == null) {
            System.out.println("Keine Karte zum Senden!");
            return;
        }

        System.out.println("📤 Sende Kartenwahl an Server: " + gewaehlteKarte);

        wartetAufServer = true;
        if (view != null) {
            Platform.runLater(() -> view.disableCards(true));
        }

        KartenWahlDTO dto = new KartenWahlDTO(
                raumName,
                aktuellerSpieler.benutzername(),
                gewaehlterIndex,
                gewaehlteKarte,
                aktuelleRunde,
                aktuellerZug
        );

        String jsonRequest = Json.toJson(dto);
        System.out.println("JSON Request: " + jsonRequest);

        new Thread(() -> {
            try {
                String response = verbindung.post("/spiel/waehleKarte", jsonRequest);
                System.out.println("Kartenwahl Antwort: " + response);

                Platform.runLater(() -> {
                    if (view != null) {
                        view.removeCardFromHand(gewaehlterIndex);
                        view.addChatMessage("System", "Sie haben '" + gewaehlteKarte + "' gewählt.", "");
                    }
                    wartetAufServer = false;
                    if (view != null) {
                        view.disableCards(false);
                    }
                    gewaehlteKarte = null;
                    gewaehlterIndex = -1;
                });

            } catch (Exception e) {
                System.err.println("Fehler beim Senden der Karte: " + e.getMessage());
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (view != null) {
                        view.showError("Fehler beim Senden der Karte: " + e.getMessage());
                    }
                    wartetAufServer = false;
                    if (view != null) {
                        view.disableCards(false);
                    }
                });
            }
        }).start();
    }

    // ============================================================
    // TIMER-EXPIRATION
    // ============================================================

    public void onTimerExpired() {
        System.out.println("⏰ Timer abgelaufen! Automatische Kartenwahl fuer: " +
                aktuellerSpieler.benutzername());

        if (gewaehlteKarte == null && aktuelleHand != null && !aktuelleHand.isEmpty()) {
            Karte ersteKarte = aktuelleHand.get(0);
            int index = 0;

            System.out.println("🤖 Automatische Wahl: " + ersteKarte.getName());

            Platform.runLater(() -> {
                if (view != null) {
                    view.markCardAsSelected(index);
                    view.addChatMessage("System", "⏰ Zeit abgelaufen! Karte '" +
                            ersteKarte.getName() + "' wurde automatisch gewählt.", "Jetzt");
                }
            });

            gewaehlteKarte = ersteKarte.getName();
            gewaehlterIndex = index;
            sendCardChoice();
        } else if (gewaehlteKarte != null) {
            sendCardChoice();
        } else {
            System.out.println("⚠️ Keine Karten mehr in der Hand!");
            Platform.runLater(() -> {
                if (view != null) {
                    view.addChatMessage("System", "⚠️ Keine Karten mehr in der Hand!", "Jetzt");
                }
            });
        }
    }

    // ============================================================
    // SPIEL-FORTSETZUNG
    // ============================================================

    private void continueSpiel() {
        System.out.println("📤 Sende continueSpiel Anfrage an Server...");

        new Thread(() -> {
            try {
                String jsonRequest = "{\"raumName\":\"" + raumName +
                        "\", \"spielerName\":\"" + aktuellerSpieler.benutzername() + "\"}";

                String response = verbindung.post("/spiel/continue", jsonRequest);
                System.out.println("ContinueSpiel Antwort: " + response);

            } catch (Exception e) {
                System.err.println("Fehler beim Senden von continueSpiel: " + e.getMessage());
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (view != null) {
                        view.addChatMessage("System", "Server nicht erreichbar. Versuche lokal fortzusetzen...", "Jetzt");
                    }
                });
                fallbackContinueLocal();
            }
        }).start();
    }

    private void fallbackContinueLocal() {
        System.out.println("Fallback: Lokales Fortsetzen...");
        aktuellerZug++;
        if (view != null) {
            view.resetTimer();
            view.addChatMessage("System", "Lokales Fortsetzen (Zug " + aktuellerZug + ")", "Jetzt");
        }
    }

    // ============================================================
    // SPIEL-EREIGNISSE
    // ============================================================

    public void onAllCardsSelected(Map<String, String> alleKarten) {
        Platform.runLater(() -> {
            System.out.println("REVEAL: Alle Karten wurden gewählt!");
            wartetAufServer = false;

            if (view != null) {
                view.disableCards(false);
                view.clearAuslage();
            }

            gewaehlteKarte = null;
            gewaehlterIndex = -1;

            for (Map.Entry<String, String> entry : alleKarten.entrySet()) {
                String spielerName = entry.getKey();
                String kartenName = entry.getValue();
                String typ = getKartenTyp(kartenName);
                if (view != null) {
                    view.addCardToAuslage(spielerName, kartenName, typ);
                }
            }

            if (view != null) {
                view.addChatMessage("System", "Alle Karten wurden aufgedeckt.", "Jetzt");
            }

            continueSpiel();
        });
    }

    public void onNewRound(List<Karte> neueHand, int runde) {
        Platform.runLater(() -> {
            System.out.println("🔄 Neue Runde: " + runde);
            System.out.println("Karten in der Hand: " + (neueHand != null ? neueHand.size() : 0));

            this.aktuelleHand = neueHand;
            this.aktuelleRunde = runde;
            this.aktuellerZug = 1;
            this.wartetAufServer = false;
            this.gewaehlteKarte = null;
            this.gewaehlterIndex = -1;
            this.ersteKartenEmpfangen = true;  // Réinitialiser le flag

            if (view != null) {
                view.clearHand();
                view.clearAuslage();
                view.updateRunde(runde);
                view.updateTimer(30);
            }

            if (neueHand != null && !neueHand.isEmpty()) {
                for (int i = 0; i < neueHand.size(); i++) {
                    Karte karte = neueHand.get(i);
                    final int index = i;
                    String name = karte.getName();
                    String typ = getKartenTyp(name);
                    int wert = getKartenWert(karte);

                    System.out.println("  ➕ Karte " + i + ": " + name);
                    view.addCardToHand(name, typ, wert, () -> onCardSelected(index, name));
                }
                view.setKartenAnzahl(neueHand.size());
            } else {
                System.out.println("⚠️ neueHand ist leer oder null!");
            }

            if (view != null) {
                view.addChatMessage("System", "Runde " + runde + " beginnt. Wählen Sie eine Karte.", "");
            }
        });
    }

    public void onGameEnd(String gewinner) {
        Platform.runLater(() -> {
            if (view != null) {
                view.addChatMessage("System", "Spiel beendet. Gewinner: " + gewinner, "");
                view.disableCards(true);
                view.showInfo("Spiel beendet. Gewinner: " + gewinner);
            }
        });
    }

    // ============================================================
    // UI-UPDATES
    // ============================================================

    public void updatePunkte(int punkte) {
        if (view != null) {
            Platform.runLater(() -> view.updatePunkte(punkte));
        }
    }

    public void updateRunde(int runde) {
        if (view != null) {
            Platform.runLater(() -> view.updateRunde(runde));
        }
    }

    public void updateTimer(int sekunden) {
        this.serverTimerSekunden = sekunden;
        if (view != null) {
            Platform.runLater(() -> view.updateTimerSynchronized(sekunden));
        }
    }

    // ============================================================
    // CHAT & VERLASSEN
    // ============================================================

    public void onSendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        if (view != null) {
            view.addChatMessage(aktuellerSpieler.benutzername(), text, "Jetzt");
        }
    }

    public void onLeaveGame() {
        System.out.println("Spiel wird verlassen: " + raumName);
        stopPolling();
        if (view != null) {
            view.close();
        }
    }

    // ============================================================
    // POLLING-STEUERUNG
    // ============================================================

    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
        System.out.println("Polling gestoppt fuer Raum: " + raumName);
    }

    public void cancelCardSelection() {
        gewaehlteKarte = null;
        gewaehlterIndex = -1;
        Platform.runLater(() -> {
            if (view != null) {
                view.disableCards(false);
                view.clearCardSelection();
            }
        });
    }

    // ============================================================
    // GETTER
    // ============================================================

    public int getAktuelleRunde() {
        return aktuelleRunde;
    }

    public int getAktuellerZug() {
        return aktuellerZug;
    }

    public List<Karte> getAktuelleHand() {
        return aktuelleHand;
    }

    public int getServerTimerSekunden() {
        return serverTimerSekunden;
    }
}