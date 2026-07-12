package org.sushi.shared.model.karten;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StaebchenTest {
    @Test
    void testConstructor() {
        Staebchen staebchen = new Staebchen();
        assertNotNull(staebchen);
    }
}
