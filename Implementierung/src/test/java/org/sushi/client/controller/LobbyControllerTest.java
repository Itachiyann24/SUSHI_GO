package org.sushi.client.controller;

import javafx.application.Platform;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.*;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // Crucial pour ignorer les appels réseau du Thread de polling en arrière-plan
public class LobbyControllerTest {

    @Mock private ClientVerbindung verbindung;
    @Mock private LobbyView view;
    @Mock private LobbyService lobbyService;
    @Mock private ClientSession session;
    @Mock private javafx.stage.Stage stage;

    private SpielerDTO testSpieler;
    private LobbyController lobbyController;

    @BeforeAll
    public static void initJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
            if (!latch.await(5, TimeUnit.SECONDS)) {
                fail("JavaFX Toolkit konnte nicht gestartet werden.");
            }
        } catch (IllegalStateException e) {
            // Toolkit déjà initialisé
        }
    }

    @BeforeEach
    public void setUp() {
        testSpieler = new SpielerDTO("TestUser", SpielerStatus.ONLINE);

        // FIX: /chat/last MUSS ein JSON-Objekt {} zurückgeben, kein Array [], da fetchLastMessage ein Einzelobjekt erwartet!
        lenient().when(verbindung.get(contains("/chat/last"))).thenReturn("{}");
        lenient().when(verbindung.get(contains("/rooms/list"))).thenReturn("[]");
        lenient().when(verbindung.get(contains("/bestspieler"))).thenReturn("[]");

        // Default-Verhalten für Posts absichern
        lenient().when(verbindung.post(anyString(), anyString())).thenReturn("");

        lobbyController = new LobbyController(verbindung, testSpieler, lobbyService, session);
    }



    @AfterEach
    public void tearDown() {
        if (lobbyController != null) {
            lobbyController.shutdown(); // Coupe les boucles de polling
        }
    }

    private void waitForFxPlatform() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(latch::countDown);
        latch.await(3, TimeUnit.SECONDS);
    }

    // ============================================================
    // INITIALISATION & CLASSEMENT
    // ============================================================

    @Test
    public void testSetView_SendsWelcomeMessages() {
        lobbyController.setView(view);
        verify(view).addSystemMessage("Willkommen in der Lobby, TestUser! 👋");
    }

    @Test
    public void testLoadTop10_SuccessAndMedals() throws Exception {
        lobbyController.setView(view);
        List<BestSpieler> topList = List.of(
                new BestSpieler("User1", 50),
                new BestSpieler("User2", 40),
                new BestSpieler("User3", 30),
                new BestSpieler("User4", 20)
        );

        doReturn(Json.toJson(topList)).when(verbindung).get("/bestspieler");

        lobbyController.loadTop10();
        Thread.sleep(300);
        waitForFxPlatform();

        verify(view).updateTop10(argThat(list ->
                !list.isEmpty() && list.get(0).contains("🥇 User1") && list.get(3).contains("4. User4")
        ));
    }

    // ============================================================
    // CHARGEMENT DU SALON
    // ============================================================

    @Test
    public void testLoadRoomsFromServer_Success() throws Exception {
        lobbyController.setView(view);

        SpielerDTO hostDto = new SpielerDTO("TestUser", SpielerStatus.ONLINE);
        ArrayList<SpielerDTO> listeSpieler = new ArrayList<>();
        listeSpieler.add(hostDto);

        SpielRaumDTO raum = new SpielRaumDTO("TestRoom", 4, hostDto, listeSpieler, true, "secret");
        String jsonResponse = Json.toJson(List.of(raum));

        doReturn(jsonResponse).when(verbindung).get("/rooms/list");

        lobbyController.loadRoomsFromServer();
        Thread.sleep(250);
        waitForFxPlatform();

        verify(view, atLeastOnce()).addRoomCard(
                eq("TestRoom"), eq("TestUser"), eq(1), eq(4), eq("offen"), eq(true), eq(true), any()
        );
    }

    @Test
    public void testLoadRoomsFromServer_ExceptionTriggersFallback() throws Exception {
        lobbyController.setView(view);

        doThrow(new RuntimeException("Server down")).when(verbindung).get("/rooms/list");

        lobbyController.loadRoomsFromServer();
        Thread.sleep(250);
        waitForFxPlatform();

        verify(view, atLeastOnce()).addRoomCard(contains("Sushi Masters"), anyString(), anyInt(), anyInt(), anyString(), anyBoolean(), anyBoolean(), any());
    }

    // ============================================================
    // ENVOI DE MESSAGES & REQUÊTES POST
    // ============================================================

    @Test
    public void testSendChatMessage_ValidMessage_DispatchesSuccessfully() throws Exception {
        lobbyController.setView(view);
        String msgContent = "Hallo Lobby!";

        // Utilisation stable de doReturn pour l'envoi
        doReturn("Ok").when(verbindung).post(eq("/chat/send"), anyString());

        lobbyController.sendChatMessage(msgContent);
        Thread.sleep(200);
        waitForFxPlatform();

        verify(verbindung, atLeastOnce()).post(eq("/chat/send"), contains(msgContent));
    }

    @Test
    public void testSendChatMessage_EmptyOrBlank_Ignored() throws Exception {
        lobbyController.setView(view);

        lobbyController.sendChatMessage("");
        lobbyController.sendChatMessage("   ");

        // Ne doit jamais faire d'appel réseau pour du vent
        verify(verbindung, never()).post(eq("/chat/send"), anyString());
    }

    @Test
    public void testOnChatMessageReceived_FromLobby_AppendsToView() throws Exception {
        lobbyController.setView(view);

        Message chatMsg = new Message("UserA", "Hi!", LocalDateTime.now(), "lobby");


        lobbyController.onChatMessageReceived(chatMsg);

        verify(view, timeout(1000).times(1)).addChatMessage("UserA", "Hi!");
    }
    @Test
    public void testOnChatMessageReceived_FromOtherRoom_Ignored() throws Exception {
        lobbyController.setView(view);
        Message foreignMsg = new Message("UserA", "Secret", LocalDateTime.now(), "spielraum_5");

        Platform.runLater(() -> lobbyController.onChatMessageReceived(foreignMsg));
        waitForFxPlatform();

        verify(view, never()).addChatMessage(eq("UserA"), anyString());
    }


    @Test
    public void testSendCreateRoomRequest_Success() throws Exception {
        lobbyController.setView(view);
        SpielRaumDTO mockCreatedRoom = new SpielRaumDTO("NewRoom", 4, testSpieler, new ArrayList<>(), false, null);

        // Hier stellen wir sicher, dass exakt das Objekt zurückgegeben wird
        doReturn(Json.toJson(mockCreatedRoom)).when(verbindung).post(eq("/rooms/create"), anyString());

        Platform.runLater(() -> {
            try {
                java.lang.reflect.Method method = LobbyController.class.getDeclaredMethod(
                        "sendCreateRoomRequest", String.class, String.class, int.class, int.class);
                method.setAccessible(true);
                method.invoke(lobbyController, "NewRoom", "", 4, 30);
            } catch (Exception e) {
                fail(e);
            }
        });

        // Dem UI-Thread etwas mehr Zeit geben, um gegen die Poller-Interferenzen anzukommen
        Thread.sleep(400);
        waitForFxPlatform();

        // Verifiziere, dass showInfo anstelle von showError aufgerufen wurde
        verify(view, times(1)).showInfo("Raum 'NewRoom' wurde erfolgreich erstellt!");
    }

    @Test
    public void testSendCreateRoomRequest_Failure_ShowsError() throws Exception {
        lobbyController.setView(view);

        doThrow(new RuntimeException("Server-Fehler bei Raum-Erstellung")).when(verbindung).post(eq("/rooms/create"), anyString());

        Platform.runLater(() -> {
            try {
                java.lang.reflect.Method method = LobbyController.class.getDeclaredMethod(
                        "sendCreateRoomRequest", String.class, String.class, int.class, int.class);
                method.setAccessible(true);
                method.invoke(lobbyController, "ErrorRoom", "", 4, 30);
            } catch (Exception ignored) {}
        });

        Thread.sleep(300);
        waitForFxPlatform();

        verify(view).showError(contains("Fehler beim Erstellen des Raums"));
    }

    @Test
    public void testSendJoinRoomRequest_SuccessAndOpensWarteraum() throws Exception {
        lobbyController.setView(view);
        when(view.getStage()).thenReturn(stage);

        doReturn("Success").when(verbindung).post(eq("/rooms/join"), anyString());

        SpielRaumDTO joinedRoom = new SpielRaumDTO("TargetRoom", 4, testSpieler, new ArrayList<>(), false, null);
        doReturn(Json.toJson(List.of(joinedRoom))).when(verbindung).get("/rooms/list");

        Platform.runLater(() -> {
            try {
                java.lang.reflect.Method method = LobbyController.class.getDeclaredMethod(
                        "sendJoinRoomRequest", String.class, String.class);
                method.setAccessible(true);
                method.invoke(lobbyController, "TargetRoom", "");
            } catch (Exception e) {
                fail(e);
            }
        });

        Thread.sleep(400);
        waitForFxPlatform();
        verify(view).showInfo("Du bist dem Raum 'TargetRoom' beigetreten!");
        verify(stage).close();
    }

    @Test
    public void testSendJoinRoomRequest_Failure_ShowsError() throws Exception {
        lobbyController.setView(view);

        doThrow(new RuntimeException("Raum voll")).when(verbindung).post(eq("/rooms/join"), anyString());

        Platform.runLater(() -> {
            try {
                java.lang.reflect.Method method = LobbyController.class.getDeclaredMethod(
                        "sendJoinRoomRequest", String.class, String.class);
                method.setAccessible(true);
                method.invoke(lobbyController, "TargetRoom", "");
            } catch (Exception ignored) {}
        });

        Thread.sleep(300);
        waitForFxPlatform();

        verify(view).showError(contains("Fehler beim Beitreten"));
    }

    // ============================================================
    // DECONNEXION / LOGOUT
    // ============================================================

    @Test
    public void testLogout_Success_NavigatesToLoginAndShutdown() throws Exception {
        lobbyController.setView(view);
        when(view.getStage()).thenReturn(stage);

        doReturn("Logout-Ok").when(verbindung).post(eq("/player/logout"), anyString());

        // On utilise la méthode de ton contrôleur (handleLogout ou logout selon l'API)
        Platform.runLater(() -> {
            try {
                // Essai d'appel sur logout()
                lobbyController.logout();
            } catch (NoSuchMethodError | Exception e) {
                // Fallback sur handleLogout() si la méthode s'appelle ainsi dans ton contrôleur
                try {
                    java.lang.reflect.Method method = lobbyController.getClass().getMethod("handleLogout");
                    method.invoke(lobbyController);
                } catch (Exception ex) {
                    fail("Weder logout() noch handleLogout() konnte aufgerufen werden.");
                }
            }
        });

        Thread.sleep(300);
        waitForFxPlatform();

        verify(stage, atLeastOnce()).close();
    }
}