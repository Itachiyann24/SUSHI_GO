package org.sushi.client.network;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientVerbindungTest {

    private ClientVerbindung verbindung;
    private HttpClient mockClient;
    private HttpResponse<String> mockResponse;

    @BeforeEach
    void setup() throws Exception {
        verbindung = new ClientVerbindung("http://testserver");

        // HttpClient mocken (Reflection notwendig)
        mockClient = mock(HttpClient.class);

        Field clientField = ClientVerbindung.class.getDeclaredField("client");
        clientField.setAccessible(true);
        clientField.set(verbindung, mockClient);

        mockResponse = mock(HttpResponse.class);
    }

    @Test
    void testPostErfolgreich() throws Exception {
        // Erfolgreiche Antwort simulieren
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"ok\":true}");
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);

        String result = verbindung.post("/chat/send", "{\"msg\":\"Hallo\"}");

        assertEquals("{\"ok\":true}", result);
    }

    @Test
    void testPostFehlerStatusCode() throws Exception {
        // Fehlerhafte Antwort simulieren
        when(mockResponse.statusCode()).thenReturn(500);
        when(mockResponse.body()).thenReturn("Serverfehler");
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);

        String result = verbindung.post("/chat/send", "{\"msg\":\"Hallo\"}");

        assertEquals("Serverfehler", result);
    }

    @Test
    void testPostExceptionWirdGeworfen() throws Exception {
        // Exception simulieren
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new RuntimeException("Netzwerkfehler"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> verbindung.post("/chat/send", "{\"msg\":\"Hallo\"}"));

        assertTrue(ex.getMessage().contains("Fehler beim POST-Request"));
    }

    @Test
    void testGetErfolgreich() throws Exception {
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"result\":\"ok\"}");
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);

        String result = verbindung.get("/chat/last");

        assertEquals("{\"result\":\"ok\"}", result);
    }

    @Test
    void testGetExceptionWirdGeworfen() throws Exception {
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new RuntimeException("GET Fehler"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> verbindung.get("/chat/last"));

        assertTrue(ex.getMessage().contains("Fehler beim GET-Request"));
    }

    @Test
    void testGetBaseUrl() {
        assertEquals("http://testserver", verbindung.getBaseUrl());
    }
}
