package org.sushi.shared.model.karten;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PuddingTest {
    @Test
    void testConstructor() {
        Pudding pudding = new Pudding();
        assertNotNull(pudding);
    }
}
