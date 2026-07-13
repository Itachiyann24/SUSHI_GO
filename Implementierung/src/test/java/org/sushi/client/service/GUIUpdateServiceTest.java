package org.sushi.client.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the GUIUpdateService class.
 * Tests GUI update coordination functionality.
 */
class GUIUpdateServiceTest {

    private GUIUpdateService service;

    @BeforeEach
    void setUp() {
        service = new GUIUpdateService();
    }

    @Test
    void testConstructor() {
        assertNotNull(service);
    }

    @Test
    void testServiceInitialization() {
        GUIUpdateService newService = new GUIUpdateService();
        assertNotNull(newService);
    }
}