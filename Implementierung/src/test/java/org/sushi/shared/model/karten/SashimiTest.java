package org.sushi.shared.model.karten;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SashimiTest {
    @Test
    void testConstructor() {
        Sashimi sashimi = new Sashimi();
        assertNotNull(sashimi);
    }
}
