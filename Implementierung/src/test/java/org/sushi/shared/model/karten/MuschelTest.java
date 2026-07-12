package org.sushi.shared.model.karten;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MuschelTest {
    @Test
    void testConstructor() {
        Muschel muschel = new Muschel();
        assertNotNull(muschel);
    }
}
