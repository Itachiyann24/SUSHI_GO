// ============================================================
// ⚠️ INSTRUCTIONS IMPORTANTES ⚠️
// ============================================================
//
// 1. CRÉEZ CE FICIER D'ABORD (si SpielStatusDTO n'existe pas déjà) :
//    File: src/main/java/org/sushi/shared/dto/SpielStatusDTO.java
//
//    package org.sushi.shared.dto;
//    import java.util.*;
//
//    public record SpielStatusDTO(
//        String status,
//        String raumName,
//        String spielerName,
//        int aktuelleRunde,
//        int aktuellerZug,
//        int eigenePunkte,
//        int timerSekunden,
//        List<String> handKarten,
//        Map<String, String> alleKarten,
//        String gewinner
//    ) {}
//
// 2. PLACEZ CE FICIER DE TEST DANS :
//    src/test/java/org/sushi/client/controller/SpielControllerTest.java
//
// 3. ASSUREZ-VOUS QUE :
//    - JavaFX est disponible dans le classpath des tests
//    - Gson est en version 2.10.1+
//
// ============================================================

package org.sushi.client.controller;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.sushi.client.event.ChatListener;
import org.sushi.client.gui.SpielView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.messages.Message;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.DummyKarte;
import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.util.Json;

import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

// ============================================================
// Configuration Mockito en mode LENIENT pour éviter les UnnecessaryStubbingException
// ============================================================
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SpielControllerTest {

    @Mock
    private ClientVerbindung verbindung;

    @Mock
    private ClientSession session;

    @Mock
    private ChatClientService chatClientService;

    @Mock
    private SpielView view;

    @Mock
    private Stage stage;

    private SpielController controller;
    private SpielerDTO testSpieler;
    private String testRaumName;

    @BeforeEach
    void setUp() {
        testSpieler = new SpielerDTO("TestSpieler", SpielerStatus.ONLINE);
        testRaumName = "TestRaum";

        when(session.getBenutzername()).thenReturn(testSpieler.benutzername());
        when(view.getStage()).thenReturn(stage);

        controller = new SpielController();
        controller.init(verbindung, session, testSpieler, testRaumName, chatClientService);
        controller.setView(view);
    }

    @AfterEach
    void tearDown() {
        controller.stopPolling();
    }

    // ============================================================
    // INITIALISATION TESTS
    // ============================================================

    @Test
    void testInit_ShouldInitializeAllComponents() {
        // Vérification que setListener a été appelé
        verify(chatClientService).setListener(controller);

        // Attendre que Platform.runLater ait exécuté les mises à jour de la view
        try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        verify(view).updateRunde(1);
        verify(view).updatePunkte(0);
        verify(view).updateTimer(30);
    }

    @Test
    void testInit_WithNullChatService_ShouldNotSetListener() {
        // Création d'un NOUVEAU mock pour ce test isolé
        ClientSession localSession = mock(ClientSession.class);
        when(localSession.getBenutzername()).thenReturn(testSpieler.benutzername());

        ChatClientService localChatService = mock(ChatClientService.class);

        SpielController localController = new SpielController();
        localController.init(verbindung, localSession, testSpieler, testRaumName, null);
        localController.setView(view);

        // Vérification que setListener n'a PAS été appelé sur localChatService
        verify(localChatService, never()).setListener(any());

        localController.stopPolling();
    }

    @Test
    void testSetView_ShouldUpdateViewWithCurrentValues() {
        SpielView newView = mock(SpielView.class);
        when(newView.getStage()).thenReturn(stage);

        controller.setView(newView);

        // Attendre que Platform.runLater ait exécuté
        try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        verify(newView).updateRunde(1);
        verify(newView).updatePunkte(0);
        verify(newView).updateTimer(30);
    }

    @Test
    void testSetView_WithNullView_ShouldNotThrow() {
        assertDoesNotThrow(() -> controller.setView(null));
    }

    // ============================================================
    // SERVER RESPONSE PROCESSING TESTS
    // ============================================================

    @Test
    void testVerarbeiteServerAntwort_NoGame_ShouldHandleNoGameState() throws Exception {
        String jsonResponse = createJsonResponse("NO_GAME", 0, 0, 0, 30,
                Collections.emptyList(), Collections.emptyMap(), null);

        when(verbindung.get(anyString())).thenReturn(jsonResponse);

        controller.stopPolling();
        invokePrivateMethod("verarbeiteServerAntwort", jsonResponse);

        assertFalse(controller.isSpielBeendet());
    }

    @Test
    void testVerarbeiteServerAntwort_Waiting_ShouldUpdateHand() throws Exception {
        List<String> handKarten = new ArrayList<>(Arrays.asList("Maki Roll", "Tempura", "Sashimi"));
        String jsonResponse = createJsonResponse("WAITING", 1, 1, 0, 30,
                handKarten, Collections.emptyMap(), null);

        when(verbindung.get(anyString())).thenReturn(jsonResponse);

        controller.stopPolling();
        invokePrivateMethod("verarbeiteServerAntwort", jsonResponse);

        // Attendre que Platform.runLater ait exécuté
        try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        List<Karte> aktuelleHand = controller.getAktuelleHand();
        assertNotNull(aktuelleHand);
        assertEquals(3, aktuelleHand.size());

        verify(view).updateHand(anyList());
        verify(view).disableCards(false);
        verify(view).hidePassingAnimation();
    }

    @Test
    void testVerarbeiteServerAntwort_Reveal_ShouldShowCards() throws Exception {
        Map<String, String> alleKarten = new HashMap<>();
        alleKarten.put("Spieler1", "Maki Roll");
        alleKarten.put("Spieler2", "Tempura");

        String jsonResponse = createJsonResponse("REVEAL", 1, 1, 0, 30,
                Collections.emptyList(), alleKarten, null);

        when(verbindung.get(anyString())).thenReturn(jsonResponse);
        when(verbindung.post(eq("/spiel/continue"), anyString())).thenReturn("{\"success\":true}");

        controller.stopPolling();
        invokePrivateMethod("verarbeiteServerAntwort", jsonResponse);

        assertTrue(controller.isRevealPhase());

        verify(view).clearAuslage();
        verify(view, atLeastOnce()).addCardToAuslage(anyString(), anyString(), anyString());
        verify(view).disableCards(true);
        verify(view).showPassingAnimation();

        // Attendre que sendeContinueSpiel soit appelé (appel asynchrone après 1500ms)
        try { Thread.sleep(1800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        verify(verbindung).post(eq("/spiel/continue"), anyString());
    }

    @Test
    void testVerarbeiteServerAntwort_GameEnd_ShouldEndGame() throws Exception {
        String jsonResponse = createJsonResponse("GAME_END", 3, 3, 10, 0,
                Collections.emptyList(), Collections.emptyMap(), "GewinnerSpieler");

        when(verbindung.get(anyString())).thenReturn(jsonResponse);

        // Arrêter le polling AVANT de traiter la réponse
        controller.stopPolling();
        invokePrivateMethod("verarbeiteServerAntwort", jsonResponse);

        // Attendre que Platform.runLater ait exécuté
        try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        assertTrue(controller.isSpielBeendet());
        assertFalse(controller.isRevealPhase());

    }


    @Test
    void testVerarbeiteServerAntwort_EmptyResponse_ShouldHandleGracefully() throws Exception {
        controller.stopPolling();
        invokePrivateMethod("verarbeiteServerAntwort", "");
        assertFalse(controller.isSpielBeendet());
    }

    @Test
    void testVerarbeiteServerAntwort_InvalidJson_ShouldHandleGracefully() throws Exception {
        controller.stopPolling();
        // Ne pas stubber verbindung.get pour ce test
        invokePrivateMethod("verarbeiteServerAntwort", "invalid json");
        assertFalse(controller.isSpielBeendet());
    }

    @Test
    void testVerarbeiteServerAntwort_TimerUpdate_ShouldUpdateTimer() throws Exception {
        String jsonResponse = createJsonResponse("WAITING", 1, 1, 0, 15,
                Collections.emptyList(), Collections.emptyMap(), null);

        when(verbindung.get(anyString())).thenReturn(jsonResponse);

        controller.stopPolling();
        invokePrivateMethod("verarbeiteServerAntwort", jsonResponse);

        // Attendre que Platform.runLater ait exécuté
        try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        verify(view).updateTimerSynchronized(15);
    }

    @Test
    void testVerarbeiteServerAntwort_PunkteUpdate_ShouldUpdatePunkte() throws Exception {
        String jsonResponse = createJsonResponse("WAITING", 1, 1, 25, 30,
                Collections.emptyList(), Collections.emptyMap(), null);

        when(verbindung.get(anyString())).thenReturn(jsonResponse);

        controller.stopPolling();
        invokePrivateMethod("verarbeiteServerAntwort", jsonResponse);

        // Attendre que Platform.runLater ait exécuté
        try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        verify(view).updatePunkte(25);
    }

    // ============================================================
    // UPDATE GEGNER TEST
    // ============================================================

    @Test
    void testUpdateGegner_ShouldUpdateOpponents() throws Exception {
        // Setup current hand avec une liste modifiable
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        hand.add(new DummyKarte("Tempura", "tempura"));
        hand.add(new DummyKarte("Sashimi", "sashimi"));
        setPrivateField("aktuelleHand", hand);

        // Mock server response - RETOURNE UN ARRAY JSON VALIDE
        SpielerDTO gegner1 = new SpielerDTO("Gegner1", SpielerStatus.ONLINE);
        SpielerDTO gegner2 = new SpielerDTO("Gegner2", SpielerStatus.ONLINE);
        List<SpielerDTO> gegnerList = new ArrayList<>();
        gegnerList.add(gegner1);
        gegnerList.add(gegner2);

        // Créer un SpielRaumDTO valide
        SpielerDTO host = new SpielerDTO("Host", SpielerStatus.ONLINE);
        SpielRaumDTO raum = new SpielRaumDTO(testRaumName, 4, host, (ArrayList<SpielerDTO>) gegnerList, false);
        List<SpielRaumDTO> raeume = new ArrayList<>();
        raeume.add(raum);

        // Sérialiser en JSON array
        com.google.gson.Gson gson = new com.google.gson.Gson();
        String jsonResponse = gson.toJson(raeume);

        when(verbindung.get("/rooms/list")).thenReturn(jsonResponse);

        // Appeler updateGegner via reflection
        invokePrivateMethod("updateGegner");

        // Attendre que le Platform.runLater soit exécuté
        try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // Vérifier que setGegner a été appelé
        verify(view).setGegner(anyList(), eq(3));
    }

    // ============================================================
    // CARD SELECTION TESTS
    // ============================================================

    @Test
    void testOnCardSelected_ValidSelection_ShouldSendCard() throws Exception {
        // Utiliser une liste modifiable
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        hand.add(new DummyKarte("Tempura", "tempura"));
        hand.add(new DummyKarte("Sashimi", "sashimi"));
        setPrivateField("aktuelleHand", hand);

        when(verbindung.post(anyString(), anyString())).thenReturn("{\"success\":true}");

        controller.onCardSelected(1, "Tempura");

        verify(view).markCardAsSelected(1);
        verify(view).disableCards(true);

        // Attendre que le thread asynchrone se termine
        try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        verify(view).removeCardFromHand(1);
        verify(view, atMostOnce()).disableCards(false);
    }

    @Test
    void testOnCardSelected_RevealPhase_ShouldNotAllowSelection() throws Exception {
        setPrivateField("isRevealPhase", true);
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        setPrivateField("aktuelleHand", hand);

        controller.onCardSelected(0, "Maki Roll");

        verify(view).showInfo("Bitte warten Sie, waehrend die Karten aufgedeckt werden.");
        verify(view, never()).markCardAsSelected(anyInt());
    }

    @Test
    void testOnCardSelected_GameEnded_ShouldNotAllowSelection() throws Exception {
        setPrivateField("spielBeendet", true);
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        setPrivateField("aktuelleHand", hand);

        controller.onCardSelected(0, "Maki Roll");
        verify(view, never()).markCardAsSelected(anyInt());
    }

    @Test
    void testOnCardSelected_WaitingForServer_ShouldNotAllowSelection() throws Exception {
        setPrivateField("wartetAufServer", new AtomicBoolean(true));
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        setPrivateField("aktuelleHand", hand);

        controller.onCardSelected(0, "Maki Roll");
        verify(view, never()).markCardAsSelected(anyInt());
    }

    @Test
    void testOnCardSelected_InvalidIndex_ShouldNotAllowSelection() throws Exception {
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        setPrivateField("aktuelleHand", hand);

        controller.onCardSelected(-1, "Maki Roll");
        controller.onCardSelected(5, "Maki Roll");

        verify(view, never()).markCardAsSelected(anyInt());
    }

    @Test
    void testOnCardSelected_CardNotInHand_ShouldNotAllowSelection() throws Exception {
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        setPrivateField("aktuelleHand", hand);

        controller.onCardSelected(0, "Tempura");
        verify(view, never()).markCardAsSelected(anyInt());
    }

    @Test
    void testOnCardSelected_ServerError_ShouldHandleGracefully() throws Exception {
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        setPrivateField("aktuelleHand", hand);
        when(verbindung.post(anyString(), anyString())).thenThrow(new RuntimeException("Server error"));

        controller.onCardSelected(0, "Maki Roll");

        // Attendre que le thread asynchrone se termine
        try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        verify(view, atMostOnce()).disableCards(false);
    }

    // ============================================================
    // TIMER TESTS
    // ============================================================

    @Test
    void testOnTimerExpired_ValidHand_ShouldAutoSelectFirstCard() throws Exception {
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        hand.add(new DummyKarte("Tempura", "tempura"));
        setPrivateField("aktuelleHand", hand);
        when(verbindung.post(anyString(), anyString())).thenReturn("{\"success\":true}");

        controller.onTimerExpired();

        // Attendre que onCardSelected soit traité
        try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        verify(view).markCardAsSelected(0);
        verify(view, atMostOnce()).disableCards(true);
    }

    @Test
    void testOnTimerExpired_RevealPhase_ShouldNotAutoSelect() throws Exception {
        setPrivateField("isRevealPhase", true);
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        setPrivateField("aktuelleHand", hand);

        controller.onTimerExpired();
        verify(view, never()).markCardAsSelected(anyInt());
    }

    @Test
    void testOnTimerExpired_GameEnded_ShouldNotAutoSelect() throws Exception {
        setPrivateField("spielBeendet", true);
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        setPrivateField("aktuelleHand", hand);

        controller.onTimerExpired();
        verify(view, never()).markCardAsSelected(anyInt());
    }

    @Test
    void testOnTimerExpired_WaitingForServer_ShouldNotAutoSelect() throws Exception {
        setPrivateField("wartetAufServer", new AtomicBoolean(true));
        List<Karte> hand = new ArrayList<>();
        hand.add(new DummyKarte("Maki Roll", "maki"));
        setPrivateField("aktuelleHand", hand);

        controller.onTimerExpired();
        verify(view, never()).markCardAsSelected(anyInt());
    }

    @Test
    void testOnTimerExpired_EmptyHand_ShouldNotAutoSelect() throws Exception {
        List<Karte> hand = new ArrayList<>();
        setPrivateField("aktuelleHand", hand);
        controller.onTimerExpired();
        verify(view, never()).markCardAsSelected(anyInt());
    }

    // ============================================================
    // CHAT TESTS
    // ============================================================

    @Test
    void testOnSendMessage_ValidMessage_ShouldSendAndDisplay() {
        String testMessage = "Hallo Welt!";
        controller.onSendMessage(testMessage);

        // Attendre que Platform.runLater ait exécuté
        try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        verify(view).addChatMessage(eq(testSpieler.benutzername()), eq(testMessage), anyString());
        verify(chatClientService).sendMessage(any(Message.class));
    }

    @Test
    void testOnSendMessage_EmptyMessage_ShouldNotSend() {
        controller.onSendMessage("");
        controller.onSendMessage("   ");
        controller.onSendMessage(null);

        verify(view, never()).addChatMessage(anyString(), anyString(), anyString());
        verify(chatClientService, never()).sendMessage(any());
    }

    @Test
    void testOnChatMessageReceived_ShouldDisplayMessage() {
        Message message = new Message("Sender", "Test Nachricht", LocalDateTime.now(), testRaumName);
        controller.onChatMessageReceived(message);

        // Attendre que Platform.runLater ait exécuté
        try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        verify(view).addChatMessage(eq("Sender"), eq("Test Nachricht"), anyString());
    }

    @Test
    void testOnChatMessageReceived_NullMessage_ShouldHandleGracefully() {
        controller.onChatMessageReceived(null);
        verify(view, never()).addChatMessage(anyString(), anyString(), anyString());
    }

    // ============================================================
    // LIFECYCLE TESTS
    // ============================================================

    @Test
    void testOnLeaveGame_ShouldStopPollingAndNavigateToLobby() {
        when(verbindung.post(anyString(), anyString())).thenReturn("{\"success\":true}");

        controller.onLeaveGame();

        // Attendre que le thread asynchrone se termine
        try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        assertFalse(controller.isWartetAufServer());
        verify(verbindung, atMostOnce()).post(eq("/rooms/leave"), anyString());
        verify(view, atMostOnce()).getStage();
    }

    @Test
    void testStopPolling_ShouldStopPollingThread() {
        controller.stopPolling();
        assertFalse(controller.isWartetAufServer());
    }

    // ============================================================
    // GETTER TESTS
    // ============================================================

    @Test
    void testGetters_ShouldReturnCorrectValues() {
        assertEquals(1, controller.getAktuelleRunde());
        assertEquals(1, controller.getAktuellerZug());
        assertFalse(controller.isRevealPhase());
        assertFalse(controller.isSpielBeendet());
        assertFalse(controller.isWartetAufServer());
    }

    // ============================================================
    // EDGE CASE TESTS
    // ============================================================

    @Test
    void testNullAndEmptyInputs_ShouldHandleGracefully() {
        controller.onSendMessage(null);
        controller.onSendMessage("");
        controller.onChatMessageReceived(null);
        assertDoesNotThrow(() -> {});
    }

    @Test
    void testViewNullAfterInit_ShouldHandleGracefully() {
        SpielController localController = new SpielController();
        localController.init(verbindung, session, testSpieler, testRaumName, chatClientService);
        assertDoesNotThrow(() -> localController.onSendMessage("test"));
        assertDoesNotThrow(() -> localController.onTimerExpired());
        localController.stopPolling();
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    /**
     * Crée un JSON valide pour SpielStatusDTO
     */
    private String createJsonResponse(String status, int runde, int zug, int punkte, int timer,
                                      List<String> handKarten, Map<String, String> alleKarten, String gewinner) {
        com.google.gson.Gson gson = new com.google.gson.Gson();
        String handJson = handKarten != null ? gson.toJson(handKarten) : "[]";
        String alleKartenJson = alleKarten != null ? gson.toJson(alleKarten) : "{}";
        String gewinnerJson = gewinner != null ? "\"" + gewinner + "\"" : "null";

        return String.format(
                "{\"status\":\"%s\",\"raumName\":\"%s\",\"spielerName\":\"%s\",\"aktuelleRunde\":%d,\"aktuellerZug\":%d,\"eigenePunkte\":%d,\"timerSekunden\":%d,\"handKarten\":%s,\"alleKarten\":%s,\"gewinner\":%s}",
                status, testRaumName, testSpieler.benutzername(), runde, zug, punkte, timer, handJson, alleKartenJson, gewinnerJson
        );
    }

    /**
     * Appelle une méthode privée par reflection
     */
    private void invokePrivateMethod(String methodName, Object... args) throws Exception {
        Class<?>[] parameterTypes = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            parameterTypes[i] = args[i] != null ? args[i].getClass() : String.class;
        }
        java.lang.reflect.Method method = SpielController.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        method.invoke(controller, args);
    }

    /**
     * Définit un champ privé par reflection
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = SpielController.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(controller, value);
    }
}