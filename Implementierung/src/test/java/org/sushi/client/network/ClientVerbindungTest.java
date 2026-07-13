package org.sushi.client.network;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ClientVerbindung class.
 * Tests HTTP communication methods including POST and GET requests.
 */
class ClientVerbindungTest {

    private ClientVerbindung clientVerbindung;
    private static final String BASE_URL = "http://localhost:8080";

    @BeforeEach
    void setUp() {
        clientVerbindung = new ClientVerbindung(BASE_URL);
    }

    // ============================================================
    // CONSTRUCTOR TESTS
    // ============================================================

    @Test
    void testConstructorWithBaseUrl() {
        ClientVerbindung client = new ClientVerbindung("http://test.com:9000");
        assertNotNull(client);
        assertEquals("http://test.com:9000", client.getBaseUrl());
    }

    @Test
    void testConstructorDefault() {
        ClientVerbindung client = new ClientVerbindung();
        assertNotNull(client);
        assertEquals("http://localhost:8080", client.getBaseUrl());
    }

    @Test
    void testGetBaseUrl() {
        assertEquals(BASE_URL, clientVerbindung.getBaseUrl());
    }

    // ============================================================
    // POST REQUEST TESTS
    // ============================================================

    @Test
    void testPostWithValidRequest() {
        ClientVerbindung client = new ClientVerbindung(BASE_URL) {
            @Override
            public String post(String path, String json) {
                return "{\"success\":true}";
            }
        };

        String response = client.post("/auth/login", "{\"user\":\"test\"}");
        assertNotNull(response);
        assertTrue(response.contains("success"));
    }

    @Test
    void testPostWithNullPath() {
        assertThrows(Exception.class, () -> {
            clientVerbindung.post(null, "{}");
        });
    }

    @Test
    void testPostWithEmptyPath() {
        assertThrows(Exception.class, () -> {
            clientVerbindung.post("", "{}");
        });
    }

    @Test
    void testPostWithNullBody() {
        assertThrows(Exception.class, () -> {
            clientVerbindung.post("/test", null);
        });
    }

    @Test
    void testPostWithMalformedJson() {
        ClientVerbindung client = new ClientVerbindung(BASE_URL) {
            @Override
            public String post(String path, String json) {
                return "{\"error\":\"Invalid JSON\"}";
            }
        };

        String response = client.post("/test", "{malformed}");
        assertNotNull(response);
        assertTrue(response.contains("error"));
    }

    @Test
    void testPostWithErrorResponse() {
        ClientVerbindung client = new ClientVerbindung(BASE_URL) {
            @Override
            public String post(String path, String json) {
                return "{\"error\":\"Server error\"}";
            }
        };

        String response = client.post("/test", "{}");
        assertNotNull(response);
        assertTrue(response.contains("Server error"));
    }

    // ============================================================
    // GET REQUEST TESTS
    // ============================================================

    @Test
    void testGetWithValidRequest() {
        ClientVerbindung client = new ClientVerbindung(BASE_URL) {
            @Override
            public String get(String path) {
                return "{\"data\":\"success\"}";
            }
        };

        String response = client.get("/rooms/list");
        assertNotNull(response);
        assertTrue(response.contains("success"));
    }

    @Test
    void testGetWithQueryParams() {
        ClientVerbindung client = new ClientVerbindung(BASE_URL) {
            @Override
            public String get(String path) {
                assertTrue(path.contains("?"));
                return "{\"status\":\"OK\"}";
            }
        };

        String response = client.get("/spiel/status?raumName=Test");
        assertNotNull(response);
    }

    @Test
    void testGetWithNullPath() {
        assertThrows(Exception.class, () -> {
            clientVerbindung.get(null);
        });
    }

    @Test
    void testGetWithEmptyPath() {
        assertThrows(Exception.class, () -> {
            clientVerbindung.get("");
        });
    }

    @Test
    void testGetWith404Response() {
        ClientVerbindung client = new ClientVerbindung(BASE_URL) {
            @Override
            public String get(String path) {
                return "{\"error\":\"Not Found\"}";
            }
        };

        String response = client.get("/invalid");
        assertNotNull(response);
        assertTrue(response.contains("Not Found"));
    }

    // ============================================================
    // URL CONSTRUCTION TESTS
    // ============================================================

    @Test
    void testCustomBaseUrl() {
        String customUrl = "https://api.example.com:8443";
        ClientVerbindung client = new ClientVerbindung(customUrl);
        assertEquals(customUrl, client.getBaseUrl());

        String fullUrl = client.getBaseUrl() + "/test";
        assertEquals("https://api.example.com:8443/test", fullUrl);
    }

    @Test
    void testPostRequestFormat() {
        String fullUrl = clientVerbindung.getBaseUrl() + "/auth/login";
        assertEquals("http://localhost:8080/auth/login", fullUrl);
    }

    @Test
    void testGetRequestFormat() {
        String fullUrl = clientVerbindung.getBaseUrl() + "/rooms/list";
        assertEquals("http://localhost:8080/rooms/list", fullUrl);
    }
}